package com.consentra.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClerkJwtValidator {

    @Value("${clerk.jwks-url}")
    private String jwksUrl;

    @Value("${clerk.issuer}")
    private String issuer;

    private final Map<String, PublicKey> publicKeyCache = new ConcurrentHashMap<>();
    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void init() {
        refreshPublicKeys();
    }

    public ClerkUserPrincipal validateToken(String token) {
        try {
            String kid = extractKid(token);
            PublicKey publicKey = getPublicKey(kid);
            
            if (publicKey == null) {
                refreshPublicKeys();
                publicKey = getPublicKey(kid);
            }
            
            if (publicKey == null) {
                log.error("Unable to find public key for kid: {}", kid);
                return null;
            }

            Claims claims = Jwts.parser()
                    .verifyWith(publicKey)
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return ClerkUserPrincipal.builder()
                    .clerkUserId(claims.getSubject())
                    .email(claims.get("email", String.class))
                    .firstName(claims.get("first_name", String.class))
                    .lastName(claims.get("last_name", String.class))
                    .imageUrl(claims.get("image_url", String.class))
                    .build();

        } catch (Exception e) {
            log.error("JWT validation failed: {}", e.getMessage());
            return null;
        }
    }

    private String extractKid(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid JWT token");
        }
        String header = new String(Base64.getUrlDecoder().decode(parts[0]));
        return header.replaceAll(".*\"kid\":\"([^\"]+)\".*", "$1");
    }

    private PublicKey getPublicKey(String kid) {
        return publicKeyCache.get(kid);
    }

    @SuppressWarnings("unchecked")
    private void refreshPublicKeys() {
        try {
            Map<String, Object> jwks = restTemplate.getForObject(jwksUrl, Map.class);
            if (jwks == null || !jwks.containsKey("keys")) {
                log.error("Failed to fetch JWKS from Clerk");
                return;
            }

            List<Map<String, Object>> keys = (List<Map<String, Object>>) jwks.get("keys");
            for (Map<String, Object> key : keys) {
                String kid = (String) key.get("kid");
                String n = (String) key.get("n");
                String e = (String) key.get("e");
                
                PublicKey publicKey = createPublicKey(n, e);
                publicKeyCache.put(kid, publicKey);
            }
            
            log.info("Refreshed {} public keys from Clerk JWKS", keys.size());
        } catch (Exception e) {
            log.error("Failed to refresh public keys: {}", e.getMessage());
        }
    }

    private PublicKey createPublicKey(String modulusBase64, String exponentBase64) throws Exception {
        byte[] modulusBytes = Base64.getUrlDecoder().decode(modulusBase64);
        byte[] exponentBytes = Base64.getUrlDecoder().decode(exponentBase64);
        
        BigInteger modulus = new BigInteger(1, modulusBytes);
        BigInteger exponent = new BigInteger(1, exponentBytes);
        
        RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, exponent);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        return factory.generatePublic(spec);
    }

    @Data
    @lombok.Builder
    public static class ClerkUserPrincipal {
        private String clerkUserId;
        private String email;
        private String firstName;
        private String lastName;
        private String imageUrl;
    }
}
