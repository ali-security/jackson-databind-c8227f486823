package com.fasterxml.jackson.databind.deser.dos;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

public class DeepArrayWrappingForDeser3582Test extends BaseMapTest
{
    // 23-Aug-2022, tatu: Before fix, failed with 5000
    private final static int TOO_DEEP_NESTING = 9999;
    private final static int NOT_TOO_DEEP_NESTING = 9;

    private final ObjectMapper MAPPER = jsonMapperBuilder()
            .enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS)
            .build();

    public void testArrayWrapping() throws Exception
    {
        final String doc = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "{}");
        try {
            MAPPER.readValue(doc, Point.class);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested JSON Array");
            verifyException(e, "only single");
        }
    }

    public void testArrayWrappingPass() throws Exception
    {
        final String doc = _nestedDoc(NOT_TOO_DEEP_NESTING, "[ ", "] ", "{}");
        try {
            MAPPER.readValue(doc, Point.class);
        } catch (MismatchedInputException e) {
            fail("Should not throw exception");
        }
    }

    // Builder-based POJOs share the same unwrapping logic and must be guarded as well
    public void testArrayWrappingWithBuilder() throws Exception
    {
        final String doc = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "{}");
        try {
            MAPPER.readValue(doc, BuiltPoint.class);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested JSON Array");
            verifyException(e, "only single");
        }
    }

    public void testArrayWrappingWithBuilderPass() throws Exception
    {
        final String doc = _nestedDoc(NOT_TOO_DEEP_NESTING, "[ ", "] ", "{\"x\":1,\"y\":2}");
        BuiltPoint p = MAPPER.readValue(doc, BuiltPoint.class);
        assertEquals(1, p.x);
        assertEquals(2, p.y);
    }

    @JsonDeserialize(builder = BuiltPoint.Builder.class)
    static class BuiltPoint {
        final int x, y;

        BuiltPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        static class Builder {
            private int x, y;

            public Builder withX(int x) {
                this.x = x;
                return this;
            }

            public Builder withY(int y) {
                this.y = y;
                return this;
            }

            public BuiltPoint build() {
                return new BuiltPoint(x, y);
            }
        }
    }

    private String _nestedDoc(int nesting, String open, String close, String content) {
        StringBuilder sb = new StringBuilder(nesting * (open.length() + close.length()));
        for (int i = 0; i < nesting; ++i) {
            sb.append(open);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        sb.append("\n").append(content).append("\n");
        for (int i = 0; i < nesting; ++i) {
            sb.append(close);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

}
