package com.github.repo_assitant.services.ai;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import com.github.repo_assitant.dto.CitationDto;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CitationMapper {

    private final JsonMapper jsonMapper;

    public CitationMapper(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public CitationDto fromDocument(Document doc) {
        var metadata = doc.getMetadata();

        return new CitationDto(
                stringVal(metadata.get("filePath")),
                intVal(metadata.get("startLine")),
                intVal(metadata.get("endLine")),
                doc.getText());
    }

    public List<CitationDto> toCitations(List<Document> documents) {
        return documents.stream()
                .map(this::fromDocument)
                .toList();
    }

    public String toJson(List<CitationDto> citations) {
        try {
            return jsonMapper.writeValueAsString(citations);
        } catch (JacksonException e) {
            return "[]";
        }
    }

    public List<CitationDto> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return jsonMapper.readValue(json, new TypeReference<List<CitationDto>>() {});
        } catch (JacksonException e) {
            return List.of();
        }
    }

    private static String stringVal(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static Integer intVal(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}