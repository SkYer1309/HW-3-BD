package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.repository.UserMetrics;

public class TopSavingRule implements RecommendationRule {

    @Override
    public boolean checkRule(UserMetrics metrics) {
        // У пользователя есть сберегательный продукт И сумма накоплений > 10000
        return metrics.hasDebit() && metrics.sumSavingDeposit() > 10000;
    }
}