package com.meilisearch.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.meilisearch.sdk.exceptions.MeilisearchException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;

class ClientTenantTokenTest {

    private static final String API_KEY_UID = "11111111-1111-4111-8111-111111111111";
    private static final String API_KEY = "a-test-signing-key";

    @Test
    void generateTenantTokenPreservesDefaultTimeZone() throws Exception {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"));
            Client client = new Client(new Config("http://localhost:7700", API_KEY));
            Map<String, Object> rules = new HashMap<>();
            rules.put("*", new HashMap<String, Object>());
            Date expiresAt = new Date(System.currentTimeMillis() + 60_000);
            TenantTokenOptions options = new TenantTokenOptions();
            options.setExpiresAt(expiresAt);

            String token = client.generateTenantToken(API_KEY_UID, rules, options);

            assertEquals("Pacific/Auckland", TimeZone.getDefault().getID());
            DecodedJWT decoded = JWT.decode(token);
            assertEquals(expiresAt.getTime() / 1000, decoded.getExpiresAt().getTime() / 1000);
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void failedGenerateTenantTokenPreservesDefaultTimeZone() {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"));
            Client client = new Client(new Config("http://localhost:7700", API_KEY));
            Map<String, Object> rules = new HashMap<>();
            rules.put("*", new HashMap<String, Object>());
            TenantTokenOptions options = new TenantTokenOptions();
            options.setExpiresAt(new Date(System.currentTimeMillis() - 60_000));

            assertThrows(
                    MeilisearchException.class,
                    () -> client.generateTenantToken(API_KEY_UID, rules, options));

            assertEquals("Pacific/Auckland", TimeZone.getDefault().getID());
        } finally {
            TimeZone.setDefault(original);
        }
    }
}
