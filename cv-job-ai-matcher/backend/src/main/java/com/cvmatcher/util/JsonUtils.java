package com.cvmatcher.util;

import com.cvmatcher.exception.BadRequestException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;

public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonUtils() {
    }

    public static String toJsonList(List<String> values) {
        List<String> safeValues = values == null ? Collections.emptyList() : values;
        try {
            return OBJECT_MAPPER.writeValueAsString(safeValues);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Unable to serialize list to JSON");
        }
    }

    public static List<String> fromJsonList(String json) {
        if (TextCleaner.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Unable to parse JSON list");
        }
    }
}
