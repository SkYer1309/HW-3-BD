package com.starbank.recommendationservice.controller;

import com.starbank.recommendationservice.dto.UserRecommendationResponse;
import com.starbank.recommendationservice.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
/**
 * REST-контроллер для получения рекомендаций.
 * Обрабатывает HTTP-запросы к /recommendation/{userId}.
 */
@RestController
public class RecommendationController {
    private final RecommendationService service;
    /**
     * Возвращает персонализированные рекомендации для пользователя.
     *
     * @param userId идентификатор пользователя в пути запроса
     * @return ResponseEntity с объектом UserRecommendationResponse
     */
    public RecommendationController(RecommendationService service) {
        this.service = service;
    }
    @GetMapping("/recommendation/{user_id}")
    public ResponseEntity<UserRecommendationResponse> getRecommendations(@PathVariable("user_id") UUID userId) {
        UserRecommendationResponse response = service.getRecommendations(userId);
        return ResponseEntity.ok(response);
    }
}