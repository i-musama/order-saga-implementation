package com.ordersaga.commerce.logging;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class SensitiveDataSanitizer {

    private static final Set<String> SENSITIVE_KEYS = Set.of("password", "token", "authorization", "secret");

    private SensitiveDataSanitizer() {
    }

    public static Object sanitize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> sanitized = new LinkedHashMap<>();
            map.forEach((key, entryValue) -> sanitized.put(String.valueOf(key), sanitizeEntry(key, entryValue)));
            return sanitized;
        }
        if (value instanceof Collection<?> collection) {
            return collection.stream().map(SensitiveDataSanitizer::sanitize).toList();
        }
        if (value.getClass().isRecord()) {
            return sanitizeRecord(value);
        }
        return value;
    }

    private static Object sanitizeEntry(Object key, Object value) {
        if (key != null && SENSITIVE_KEYS.contains(key.toString().toLowerCase())) {
            return "***";
        }
        return sanitize(value);
    }

    private static Object sanitizeRecord(Object record) {
        Map<String, Object> sanitized = new LinkedHashMap<>();
        for (var component : record.getClass().getRecordComponents()) {
            try {
                Object componentValue = component.getAccessor().invoke(record);
                sanitized.put(component.getName(), sanitizeEntry(component.getName(), componentValue));
            } catch (ReflectiveOperationException ex) {
                sanitized.put(component.getName(), "<?>");
            }
        }
        return sanitized;
    }
}
