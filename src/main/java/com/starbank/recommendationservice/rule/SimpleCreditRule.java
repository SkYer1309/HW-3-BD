package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.repository.UserMetrics;

public class SimpleCreditRule implements RecommendationRule {

    @Override
    public boolean checkRule(UserMetrics metrics) {
        // У пользователя НЕТ кредитного продукта
        return !metrics.hasCredit();
    }
}