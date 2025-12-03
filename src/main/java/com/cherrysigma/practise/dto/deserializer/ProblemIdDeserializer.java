package com.cherrysigma.practise.dto.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * 自定义反序列化器，允许 problemId 为空、"free" 或数字类型。
 */
public class ProblemIdDeserializer extends JsonDeserializer<Long> {

    @Override
    public Long deserialize(JsonParser parser, DeserializationContext ctxt) throws IOException {
        JsonToken token = parser.currentToken();

        if (token == JsonToken.VALUE_NULL) {
            return null;
        }

        if (token == JsonToken.VALUE_NUMBER_INT) {
            return parser.getLongValue();
        }

        if (token == JsonToken.VALUE_STRING) {
            String text = parser.getText().trim();
            if (text.isEmpty() || "free".equalsIgnoreCase(text)) {
                return null;
            }
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException ex) {
                throw ctxt.weirdStringException(text, Long.class, "problemId只能是数字或'free'");
            }
        }

        throw new IllegalArgumentException("problemId类型不受支持: " + token);
    }
}

