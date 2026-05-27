package ua.viit.shield.assessment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonHelper {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonHelper() {}

    public static String toJson(Object o) {
        try {
            return MAPPER.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
