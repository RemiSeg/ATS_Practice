package com.cvmatcher.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class TextCleanerTest {
    @Test void cleanNormalizesWhitespace(){ assertEquals("a b c", TextCleaner.clean(" a\n b\t c ")); }
    @Test void previewTruncates(){ assertEquals("abc...", TextCleaner.preview("abcdef", 3)); }
    @Test void nullEmpty(){ assertEquals("", TextCleaner.clean(null)); }
}
