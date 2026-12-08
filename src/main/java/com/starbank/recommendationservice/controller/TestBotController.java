package com.starbank.recommendationservice.controller;

import com.starbank.recommendationservice.dto.RecommendationDto;
import com.starbank.recommendationservice.dto.UserRecommendationResponse;
import com.starbank.recommendationservice.repository.RecommendationRepository;
import com.starbank.recommendationservice.repository.UserInfo;
import com.starbank.recommendationservice.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestBotController {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationService recommendationService;
    private final JdbcTemplate jdbcTemplate;

    public TestBotController(RecommendationRepository recommendationRepository,
                             RecommendationService recommendationService,
                             JdbcTemplate jdbcTemplate) {
        this.recommendationRepository = recommendationRepository;
        this.recommendationService = recommendationService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/recommend/{username}")
    public ResponseEntity<Map<String, Object>> testRecommend(@PathVariable String username) {
        List<UserInfo> users = recommendationRepository.findUsersByName(username);

        if (users.size() != 1) {
            return ResponseEntity.ok(Map.of(
                    "message", "Пользователь не найден",
                    "found", users.size()
            ));
        }

        UserInfo user = users.get(0);
        UserRecommendationResponse response = recommendationService.getRecommendations(user.userId());

        String formatted = formatResponse(user, response);

        return ResponseEntity.ok(Map.of(
                "firstName", user.firstName(),
                "lastName", user.lastName(),
                "message", formatted
        ));
    }

    @GetMapping("/debug/users/{name}")
    public ResponseEntity<Map<String, Object>> debugUsers(@PathVariable String name) {
        String sql = "SELECT id, first_name, last_name FROM users WHERE first_name LIKE ? OR last_name LIKE ?";
        String pattern = "%" + name + "%";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, pattern, pattern);

        return ResponseEntity.ok(Map.of(
                "pattern", pattern,
                "count", results.size(),
                "users", results
        ));
    }

    @GetMapping("/recommend-by-username/{username}")
    public ResponseEntity<Map<String, Object>> testRecommendByUsername(@PathVariable String username) {
        List<UserInfo> users = recommendationRepository.findUsersByNameOrUsername(username);

        if (users.size() != 1) {
            return ResponseEntity.ok(Map.of(
                    "message", "Пользователь не найден",
                    "found", users.size()
            ));
        }

        UserInfo user = users.get(0);
        UserRecommendationResponse response = recommendationService.getRecommendations(user.userId());

        String formatted = formatResponse(user, response);

        return ResponseEntity.ok(Map.of(
                "firstName", user.firstName(),
                "lastName", user.lastName(),
                "message", formatted
        ));
    }

    private String formatResponse(UserInfo user, UserRecommendationResponse response) {
        StringBuilder sb = new StringBuilder();
        sb.append("Здравствуйте ").append(user.firstName()).append(" ").append(user.lastName()).append("\n");
        sb.append("Новые продукты для вас:\n");

        List<RecommendationDto> recommendations = response.getRecommendations();
        if (recommendations.isEmpty()) {
            sb.append("  • Пока нет новых рекомендаций\n");
        } else {
            for (RecommendationDto rec : recommendations) {
                sb.append("  • ").append(rec.getName()).append("\n");
            }
        }
        return sb.toString();
    }
}