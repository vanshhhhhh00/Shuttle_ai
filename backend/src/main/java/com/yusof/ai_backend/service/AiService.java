package com.yusof.ai_backend.service;

import org.springframework.stereotype.Service;
import com.yusof.ai_backend.repository.ChatRepository;
import com.yusof.ai_backend.model.ChatHistory;
import com.yusof.ai_backend.service.providers.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AiService {

    private final Map<String, AiProvider> providers;

    public AiService(List<AiProvider> providerList) {
        this.providers = providerList.stream()
                .collect(Collectors.toMap(
                        p -> p.getClass().getSimpleName().replace("Provider", "").toUpperCase(),
                        p -> p
                ));
    }

    public String process(String prompt, String userId, String providerName) {

        String safeProviderName = (providerName != null) ? providerName.toUpperCase() : "OPENAI";

        AiProvider provider = providers.getOrDefault(
                safeProviderName,
                providers.get("OPENAI")
        );

        return provider.generate(prompt);
    }
}