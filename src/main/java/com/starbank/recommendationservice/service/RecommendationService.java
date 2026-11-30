package com.starbank.recommendationservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.starbank.recommendationservice.dto.RecommendationDto;
import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.dto.UserRecommendationResponse;
import com.starbank.recommendationservice.entity.RuleEntity;
import com.starbank.recommendationservice.repository.RecommendationRepository;
import com.starbank.recommendationservice.repository.UserMetrics;
import com.starbank.recommendationservice.rule.RecommendationRuleSet;
import com.starbank.recommendationservice.rule.RuleEvaluator;
import com.starbank.recommendationservice.rule.repository.RuleRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final RuleRepository ruleRepository;
    private final Map<String, RuleEvaluator> ruleEvaluators;
    private final ObjectMapper objectMapper;

    public RecommendationService(
            RecommendationRepository recommendationRepository,
            RuleRepository ruleRepository,
            List<RuleEvaluator> evaluators,
            ObjectMapper objectMapper) {
        this.recommendationRepository = recommendationRepository;
        this.ruleRepository = ruleRepository;
        this.objectMapper = objectMapper;
        this.ruleEvaluators = evaluators.stream()
                .collect(Collectors.toMap(
                        e -> e.getClass().getAnnotation(org.springframework.stereotype.Component.class).value(),
                        e -> e
                ));
    }

    @Cacheable(value = "recommendations", key = "#userId")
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
                }
            } catch (Exception e) {
                System.err.println("Error evaluating rule: " + ruleEntity.getId());
            }
        }

        return new UserRecommendationResponse(userId, recommendations);
    }
}