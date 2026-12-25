package com.hydrogen.core.infrastructure.log;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class LogPayloadSanitizer {

    private static final String MASK = "******";
    private static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password", "passwd", "pwd", "token", "tokenvalue", "accesstoken", "refreshtoken",
            "authorization", "secret", "clientsecret", "privatekey", "signature", "credential"
    );
    private static final Pattern FORM_SENSITIVE_PATTERN = Pattern.compile(
            "(?i)((?:[A-Za-z0-9_-]*(?:password|token|secret|privatekey|signature)|authorization|passwd|pwd|"
                    + "credential)=)([^&\\s]*)"
    );

    private final ObjectMapper objectMapper;

    public LogPayloadSanitizer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String sanitize(String payload, int maxLength) {
        if (!StringUtils.hasText(payload)) {
            return "-";
        }
        String sanitized = sanitizeJson(payload);
        if (sanitized == null) {
            sanitized = FORM_SENSITIVE_PATTERN.matcher(payload).replaceAll("$1" + MASK);
        }
        if (sanitized.length() <= maxLength) {
            return sanitized;
        }
        return sanitized.substring(0, maxLength) + "...[truncated]";
    }

    private String sanitizeJson(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            if (root == null) {
                return null;
            }
            mask(root);
            return objectMapper.writeValueAsString(root);
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    private void mask(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.properties().iterator();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (isSensitive(field.getKey())) {
                    objectNode.put(field.getKey(), MASK);
                } else {
                    mask(field.getValue());
                }
            }
            return;
        }
        if (node instanceof ArrayNode arrayNode) {
            arrayNode.forEach(this::mask);
        }
    }

    private boolean isSensitive(String fieldName) {
        String normalized = fieldName.replace("_", "")
                .replace("-", "")
                .toLowerCase(Locale.ROOT);
        return SENSITIVE_FIELDS.contains(normalized)
                || normalized.endsWith("password")
                || normalized.endsWith("token")
                || normalized.endsWith("secret")
                || normalized.endsWith("privatekey")
                || normalized.endsWith("signature");
    }
}
