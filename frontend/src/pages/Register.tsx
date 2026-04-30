import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api from '../services/api';
import { motion } from 'framer-motion';
import { UserPlus } from 'lucide-react';

const Register: React.FC = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/auth/register', { email, password });
      setSuccess('Registration successful! Please login.');
      setTimeout(() => navigate('/login'), 2000);
    } catch (err: any) {
      if (err.response) {
        setError(err.response.data?.message || err.response.data?.error || 'Registration failed. Email might be in use.');
      } else {
        setError('Network error. Unable to connect to the server.');
      }
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center p-4">
      <motion.div 
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.4 }}
        className="bg-[#1f2833]/80 backdrop-blur-md p-8 rounded-2xl shadow-2xl w-full max-w-md border border-[#45a29e]/30"
      >
        <div className="flex flex-col items-center mb-8">
          <div className="w-16 h-16 bg-[#45a29e]/20 rounded-full flex items-center justify-center mb-4">
            <UserPlus className="w-8 h-8 text-[#66fcf1]" />
          </div>
          <h2 className="text-3xl font-bold text-white text-center">Create Account</h2>
          <p className="text-[#c5c6c7] mt-2">Join Shuttle AI today</p>
        </div>

        {error && (
          <div className="bg-red-500/20 border border-red-500/50 text-red-200 p-3 rounded-lg mb-6 text-sm text-center">
            {error}
          </div>
        )}
        
        {success && (
          <div className="bg-green-500/20 border border-green-500/50 text-green-200 p-3 rounded-lg mb-6 text-sm text-center">
            {success}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-[#c5c6c7] mb-2">Email Address</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full bg-[#0b0c10]/50 border border-[#45a29e]/30 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#66fcf1] transition-all"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-[#c5c6c7] mb-2">Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full bg-[#0b0c10]/50 border border-[#45a29e]/30 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#66fcf1] transition-all"
              required
            />
          </div>
          <button
            type="submit"
            className="w-full bg-[#66fcf1] hover:bg-[#45a29e] text-[#0b0c10] font-bold py-3 px-4 rounded-xl transition-all transform hover:scale-[1.02] active:scale-[0.98]"
          >
            Sign Up
          </button>
        </form>

        <p className="mt-6 text-center text-[#c5c6c7]">
          Already have an account?{' '}
          <Link to="/login" className="text-[#66fcf1] hover:underline font-semibold">
            Log in
          </Link>
        </p>
      </motion.div>
    </div>
  );
};

export default Register;
