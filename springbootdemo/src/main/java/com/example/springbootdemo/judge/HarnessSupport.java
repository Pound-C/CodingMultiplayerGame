package com.example.springbootdemo.judge;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;

final class HarnessSupport {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private HarnessSupport() {}

    static List<ParamDef> parseParams(String paramsJson) {
        JsonNode arr = readTree(paramsJson);
        List<ParamDef> params = new ArrayList<>();
        for (JsonNode node : arr) {
            params.add(new ParamDef(node.get("name").asText(), node.get("type").asText()));
        }
        return params;
    }

    static JsonNode readTree(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Invalid JSON in problem/test-case data: " + json, e);
        }
    }
}
