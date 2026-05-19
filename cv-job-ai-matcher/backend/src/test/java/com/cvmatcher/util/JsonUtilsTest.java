package com.cvmatcher.util;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class JsonUtilsTest {
    @Test void serialize(){ assertEquals("[\"a\",\"b\"]", JsonUtils.toJsonList(List.of("a","b"))); }
    @Test void deserialize(){ assertEquals(List.of("a","b"), JsonUtils.fromJsonList("[\"a\",\"b\"]")); }
    @Test void blankEmpty(){ assertTrue(JsonUtils.fromJsonList(" ").isEmpty()); }
}
