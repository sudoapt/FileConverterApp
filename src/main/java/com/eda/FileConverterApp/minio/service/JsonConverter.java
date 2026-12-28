package com.eda.FileConverterApp.minio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class JsonConverter {
    private final JsonMapper mapper;

    public String toJson(Object data) {
        return mapper.writeValueAsString(data);
    }
}
