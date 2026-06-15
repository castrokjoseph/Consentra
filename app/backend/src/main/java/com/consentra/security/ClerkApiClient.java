package com.consentra.security;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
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
public class ClerkApiClient {

    private static final String CLERK_API_BASE = "https://api.clerk.com/v1";

    @Value("${clerk.secret-key:}")
    private String secretKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Fetches a user's profile from the Clerk Backend API. Clerk session tokens
     * don't include email/name by default, so we resolve them here on first login.
     */
    public ClerkUserDetails fetchUser(String clerkUserId) {
        if (secretKey == null || secretKey.isBlank()) {
            log.warn("Clerk secret key not configured; cannot fetch user details");
            return null;
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(secretKey);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    CLERK_API_BASE + "/users/" + clerkUserId,
                    HttpMethod.GET,
                    entity,
                    JsonNode.class
            );

            JsonNode body = response.getBody();
            if (body == null) {
                return null;
            }

            ClerkUserDetails details = new ClerkUserDetails();
            details.setFirstName(textOrNull(body.get("first_name")));
            details.setLastName(textOrNull(body.get("last_name")));
            details.setImageUrl(textOrNull(body.get("image_url")));
            details.setEmail(extractPrimaryEmail(body));
            return details;
        } catch (Exception e) {
            log.error("Failed to fetch Clerk user {}: {}", clerkUserId, e.getMessage());
            return null;
        }
    }

    private String extractPrimaryEmail(JsonNode body) {
        String primaryId = textOrNull(body.get("primary_email_address_id"));
        JsonNode emails = body.get("email_addresses");
        if (emails == null || !emails.isArray() || emails.isEmpty()) {
            return null;
        }
        for (JsonNode email : emails) {
            String id = textOrNull(email.get("id"));
            if (primaryId != null && primaryId.equals(id)) {
                return textOrNull(email.get("email_address"));
            }
        }
        return textOrNull(emails.get(0).get("email_address"));
    }

    private String textOrNull(JsonNode node) {
        return node != null && !node.isNull() ? node.asText() : null;
    }

    @Data
    public static class ClerkUserDetails {
        private String email;
        private String firstName;
        private String lastName;
        private String imageUrl;
    }
}
