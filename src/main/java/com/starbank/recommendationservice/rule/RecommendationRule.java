package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.repository.UserMetrics;

public interface RecommendationRule {
    boolean checkRule(UserMetrics metrics);
}