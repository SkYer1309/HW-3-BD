package com.starbank.recommendationservice.dto;

import java.util.UUID;
/**
 * DTO для передачи данных рекомендации.
 * Содержит id, name и text продукта.
 */
public class RecommendationDto {
    private UUID id;
    private String name;
    private String text;

    public RecommendationDto(UUID id, String name, String text) {
        this.id = id;
        this.name = name;
        this.text = text;
    }
    public UUID getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getText() {
        return text;
    }
}