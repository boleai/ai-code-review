package com.aireviewer.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class SupabaseTokenValidator {
    
    @Value("${supabase.url}")
    private String supabaseUrl;
    
    @Value("${supabase.anon-key}")
    private String supabaseAnonKey;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 验证 Supabase JWT Token
     * 通过调用 Supabase REST API 验证 token
     */
    public SupabaseUser validateToken(String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            headers.set("apikey", supabaseAnonKey);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // 调用 Supabase 的 user 端点验证 token
            ResponseEntity<String> response = restTemplate.exchange(
                    supabaseUrl + "/auth/v1/user",
                    HttpMethod.GET,
                    entity,
                    String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode userNode = objectMapper.readTree(response.getBody());
                
                return SupabaseUser.builder()
                        .id(userNode.path("id").asText())
                        .email(userNode.path("email").asText())
                        .username(userNode.path("user_metadata").path("username").asText(""))
                        .build();
            }
            
            return null;
        } catch (Exception e) {
            log.error("Failed to validate Supabase token: {}", e.getMessage());
            return null;
        }
    }
}

