import React, { useState, useEffect, useRef } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { motion } from 'framer-motion';
import { Send, PlusCircle, MessageSquare, LogOut, Trash2, Cpu } from 'lucide-react';

interface ChatSession {
  id: number;
  userId: number;
  title: string;
  createdAt: string;
}

interface ChatMessage {
  id: number;
  role: 'USER' | 'AI';
  content: string;
  timestamp: string;
}

const Chat: React.FC = () => {
  const { logout, token } = useAuth();
  const [sessions, setSessions] = useState<ChatSession[]>([]);
  const [activeSession, setActiveSession] = useState<number | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [input, setInput] = useState('');
  const [provider, setProvider] = useState('openai'); // 'openai' or 'gemini'
  const [isLoading, setIsLoading] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  const fetchSessions = async () => {
    try {
      const res = await api.get('/ai/sessions');
      setSessions(res.data);
      if (res.data.length > 0 && !activeSession) {
        setActiveSession(res.data[0].id);
      }
    } catch (err) {
      console.error('Failed to fetch sessions', err);
    }
  };

  useEffect(() => {
    fetchSessions();
  }, []);

  useEffect(() => {
    if (activeSession) {
      fetchMessages(activeSession);
    }
  }, [activeSession]);

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const fetchMessages = async (sessionId: number) => {
    try {
      const res = await api.get(`/ai/session/${sessionId}`);
      setMessages(res.data);
    } catch (err) {
      console.error('Failed to fetch messages', err);
    }
  };

  const createSession = async () => {
    try {
      const res = await api.post('/ai/session');
      setSessions([...sessions, res.data]);
      setActiveSession(res.data.id);
    } catch (err) {
      console.error('Failed to create session', err);
    }
  };

  const deleteSession = async (id: number) => {
    try {
      await api.delete(`/ai/session/${id}`);
      setSessions(sessions.filter((s) => s.id !== id));
      if (activeSession === id) {
        setActiveSession(sessions.length > 1 ? sessions[0].id : null);
        setMessages([]);
      }
    } catch (err) {
      console.error('Failed to delete session', err);
    }
  };

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const sendMessage = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!input.trim() || !activeSession) return;

    const userMsg = input;
    setInput('');
    setIsLoading(true);

    // Optimistic UI update
    const tempUserMsg: ChatMessage = {
      id: Date.now(),
      role: 'USER',
      content: userMsg,
      timestamp: new Date().toISOString(),
    };
    setMessages((prev) => [...prev, tempUserMsg]);

    try {
      // Standard chat request
      const res = await api.post('/ai/chat', {
        sessionId: activeSession,
        prompt: userMsg,
        provider: provider,
      });

      const tempAiMsg: ChatMessage = {
        id: Date.now() + 1,
        role: 'AI',
        content: res.data,
        timestamp: new Date().toISOString(),
      };
      setMessages((prev) => [...prev, tempAiMsg]);

    } catch (err) {
      console.error('Failed to send message', err);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex h-screen bg-transparent text-white overflow-hidden relative z-10 p-4 gap-4">
      {/* Sidebar */}
      <motion.div 
        initial={{ x: -300 }}
        animate={{ x: 0 }}
        className="w-80 bg-[#1f2833]/80 backdrop-blur-md rounded-2xl border border-[#45a29e]/30 flex flex-col overflow-hidden shadow-2xl"
      >
        <div className="p-6 border-b border-[#45a29e]/30 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-[#45a29e]/20 rounded-full flex items-center justify-center">
              <Cpu className="text-[#66fcf1]" />
            </div>
            <h1 className="font-bold text-xl tracking-wider">Shuttle AI</h1>
          </div>
        </div>

        <div className="p-4 flex-1 overflow-y-auto space-y-2">
          <button
            onClick={createSession}
            className="w-full flex items-center gap-2 bg-[#0b0c10]/50 hover:bg-[#45a29e]/20 text-[#66fcf1] p-3 rounded-xl border border-[#45a29e]/30 transition-all mb-4 font-semibold"
          >
            <PlusCircle size={20} />
            New Session
          </button>

          {sessions.map((session) => (
            <div
              key={session.id}
              className={`flex items-center justify-between p-3 rounded-xl cursor-pointer transition-all ${
                activeSession === session.id
                  ? 'bg-[#45a29e]/40 border border-[#66fcf1]/50'
                  : 'hover:bg-[#45a29e]/10 border border-transparent'
              }`}
              onClick={() => setActiveSession(session.id)}
            >
              <div className="flex items-center gap-3 overflow-hidden">
                <MessageSquare size={18} className="text-[#c5c6c7]" />
                <span className="truncate text-sm font-medium">{session.title || 'New Chat'}</span>
              </div>
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  deleteSession(session.id);
                }}
                className="text-red-400/50 hover:text-red-400 transition-colors"
              >
                <Trash2 size={16} />
              </button>
            </div>
          ))}
        </div>

        <div className="p-4 border-t border-[#45a29e]/30">
          <div className="mb-4">
            <label className="text-xs text-[#c5c6c7] uppercase tracking-wider mb-2 block font-semibold">AI Provider</label>
            <select
              value={provider}
              onChange={(e) => setProvider(e.target.value)}
              className="w-full bg-[#0b0c10] border border-[#45a29e]/30 rounded-lg p-2 text-sm focus:outline-none focus:ring-1 focus:ring-[#66fcf1]"
            >
              <option value="openai">OpenAI (GPT)</option>
              <option value="gemini">Google Gemini</option>
            </select>
          </div>
          <button
            onClick={logout}
            className="flex items-center gap-2 text-[#c5c6c7] hover:text-white transition-colors w-full p-2 rounded-lg hover:bg-white/5"
          >
            <LogOut size={18} />
            <span>Sign Out</span>
          </button>
        </div>
      </motion.div>

      {/* Main Chat Area */}
      <motion.div 
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        className="flex-1 bg-[#1f2833]/80 backdrop-blur-md rounded-2xl border border-[#45a29e]/30 flex flex-col overflow-hidden shadow-2xl relative"
      >
        {!activeSession ? (
          <div className="flex-1 flex flex-col items-center justify-center text-[#c5c6c7]">
            <Cpu size={64} className="opacity-20 mb-4" />
            <p className="text-xl font-medium">Select or create a session to start</p>
          </div>
        ) : (
          <>
            <div className="flex-1 overflow-y-auto p-6 space-y-6 scroll-smooth">
              {messages.length === 0 ? (
                <div className="h-full flex flex-col items-center justify-center opacity-50">
                  <MessageSquare size={48} className="mb-4 text-[#45a29e]" />
                  <p>Send a message to start the conversation.</p>
                </div>
              ) : (
                messages.map((msg, index) => (
                  <motion.div
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    key={index}
                    className={`flex ${msg.role === 'USER' ? 'justify-end' : 'justify-start'}`}
                  >
                    <div
                      className={`max-w-[75%] rounded-2xl p-4 shadow-lg ${
                        msg.role === 'USER'
                          ? 'bg-[#45a29e]/80 text-white rounded-tr-sm'
                          : 'bg-[#0b0c10]/80 text-[#c5c6c7] rounded-tl-sm border border-[#45a29e]/30'
                      }`}
                    >
                      <p className="whitespace-pre-wrap leading-relaxed">{msg.content}</p>
                    </div>
                  </motion.div>
                ))
              )}
              {isLoading && (
                <div className="flex justify-start">
                  <div className="bg-[#0b0c10]/80 border border-[#45a29e]/30 rounded-2xl rounded-tl-sm p-4 flex gap-2 items-center">
                    <div className="w-2 h-2 bg-[#66fcf1] rounded-full animate-bounce" />
                    <div className="w-2 h-2 bg-[#66fcf1] rounded-full animate-bounce" style={{ animationDelay: '0.2s' }} />
                    <div className="w-2 h-2 bg-[#66fcf1] rounded-full animate-bounce" style={{ animationDelay: '0.4s' }} />
                  </div>
                </div>
              )}
              <div ref={messagesEndRef} />
            </div>

            <div className="p-4 bg-[#0b0c10]/50 border-t border-[#45a29e]/30">
              <form onSubmit={sendMessage} className="flex gap-4">
                <input
                  type="text"
                  value={input}
                  onChange={(e) => setInput(e.target.value)}
                  placeholder="Type your message..."
                  className="flex-1 bg-[#1f2833] border border-[#45a29e]/30 rounded-xl px-5 py-4 text-white focus:outline-none focus:ring-2 focus:ring-[#66fcf1] transition-all"
                  disabled={isLoading}
                />
                <button
                  type="submit"
                  disabled={isLoading || !input.trim()}
                  className="bg-[#66fcf1] hover:bg-[#45a29e] text-[#0b0c10] rounded-xl px-6 flex items-center justify-center transition-all disabled:opacity-50 disabled:cursor-not-allowed transform hover:scale-[1.05] active:scale-[0.95]"
                >
                  <Send size={20} className={isLoading ? 'opacity-0' : 'opacity-100'} />
                </button>
              </form>
            </div>
          </>
        )}
      </motion.div>
    </div>
  );
};

export default Chat;
