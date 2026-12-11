package com.starbank.recommendationservice.dto;

import java.util.List;
import java.util.UUID;
/**
 * DTO для ответа с рекомендациями пользователя.
 * Содержит user_id и список рекомендаций.
 */
public class UserRecommendationResponse {
    private UUID user_id;
    private List<RecommendationDto> recommendations;

    public UserRecommendationResponse(UUID user_id, List<RecommendationDto> recommendations) {
        this.user_id = user_id;
        this.recommendations = recommendations;
    }
    public UUID getUser_id() {
        return user_id;
    }
    public List<RecommendationDto> getRecommendations() {
        return recommendations;
    }
}