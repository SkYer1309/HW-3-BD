package com.starbank.recommendationservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.starbank.recommendationservice.dto.RecommendationDto;
import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.dto.UserRecommendationResponse;
import com.starbank.recommendationservice.entity.RuleEntity;
import com.starbank.recommendationservice.entity.RuleStats;
import com.starbank.recommendationservice.repository.RecommendationRepository;
import com.starbank.recommendationservice.repository.UserMetrics;
import com.starbank.recommendationservice.rule.RecommendationRuleSet;
import com.starbank.recommendationservice.rule.RuleEvaluator;
import com.starbank.recommendationservice.rule.repository.RuleRepository;
import com.starbank.recommendationservice.rule.repository.RuleStatsRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
/**
 * Сервис для получения персонализированных рекомендаций.
 * Анализирует транзакции пользователя и применяет статические и динамические правила.
 */
@Service
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final RuleRepository ruleRepository;
    private final RuleStatsRepository ruleStatsRepository;
    private final Map<String, RuleEvaluator> ruleEvaluators;
    private final ObjectMapper objectMapper;

    public RecommendationService(
            RecommendationRepository recommendationRepository,
            RuleRepository ruleRepository,
            RuleStatsRepository ruleStatsRepository,
            List<RuleEvaluator> evaluators,
            ObjectMapper objectMapper) {
        this.recommendationRepository = recommendationRepository;
        this.ruleRepository = ruleRepository;
        this.ruleStatsRepository = ruleStatsRepository;
        this.objectMapper = objectMapper;
        this.ruleEvaluators = evaluators.stream()
                .collect(Collectors.toMap(
                        e -> e.getClass().getAnnotation(org.springframework.stereotype.Component.class).value(),
                        e -> e
                ));
    }
    /**
     * Получает персонализированные рекомендации для пользователя.
     *
     * Алгоритм:
     * 1. Загружает метрики пользователя из H2
     * 2. Загружает динамические правила из PostgreSQL
     * 3. Оценивает каждое правило через RuleEvaluator
     * 4. Инкрементирует счётчик сработавших правил
     * 5. Добавляет статические правила (TopSaving, Invest500)
     * 6. Возвращает объединённый список рекомендаций
     *
     * @param userId идентификатор пользователя (UUID)
     * @return объект UserRecommendationResponse с списком рекомендаций
     * @throws IllegalArgumentException если пользователь не найден
     */
    @Cacheable(value = "recommendations", key = "#userId")
    @Transactional
    public UserRecommendationResponse getRecommendations(UUID userId) {
        UserMetrics metrics = recommendationRepository.getUserMetrics(userId);
        List<RecommendationDto> recommendations = new ArrayList<>();

        // Проверяем фиксированные правила
        for (RecommendationRuleSet ruleSet : RecommendationRuleSet.values()) {
            if (ruleSet.getRule().checkRule(metrics)) {
                recommendations.add(new RecommendationDto(
                        ruleSet.getProductId(),
                        ruleSet.getProductName(),
                        ruleSet.getProductText()
                ));
            }
        }

        // Проверяем динамические правила
        List<RuleEntity> dynamicRules = ruleRepository.findAll();
        for (RuleEntity ruleEntity : dynamicRules) {
            try {
                List<RuleQueryDto> queries = objectMapper.readValue(
                        ruleEntity.getRuleJson(),
                        new TypeReference<List<RuleQueryDto>>() {}
                );

                boolean allConditionsMet = queries.stream()
                        .allMatch(query -> {
                            RuleEvaluator evaluator = ruleEvaluators.get(query.getQuery());
                            return evaluator != null && evaluator.evaluate(query, userId, metrics);
                        });

                if (allConditionsMet) {
                    recommendations.add(new RecommendationDto(
                            ruleEntity.getProductId(),
                            ruleEntity.getProductName(),
                            ruleEntity.getProductText()
                    ));

                    // Инкрементируем счётчик срабатывания правила
                    incrementRuleStats(ruleEntity.getId());
                }
            } catch (Exception e) {
                System.err.println("Error evaluating rule: " + ruleEntity.getId());
            }
        }

        return new UserRecommendationResponse(userId, recommendations);
    }

    private void incrementRuleStats(UUID ruleId) {
        Optional<RuleStats> existing = ruleStatsRepository.findByRuleId(ruleId);
        if (existing.isPresent()) {
            ruleStatsRepository.incrementCount(ruleId);
        } else {
            RuleEntity rule = ruleRepository.findById(ruleId).orElse(null);
            if (rule != null) {
                RuleStats newStats = new RuleStats(rule);
                newStats.setCount(1);
                ruleStatsRepository.save(newStats);
            }
        }
    }
}