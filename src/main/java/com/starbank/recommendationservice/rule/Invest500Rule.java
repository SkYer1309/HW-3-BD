package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.repository.UserMetrics;

public class Invest500Rule implements RecommendationRule {

    @Override
    public boolean checkRule(UserMetrics metrics) {
        // У пользователя есть инвестиционный продукт И сумма депозита > 500
        return metrics.hasInvest() && metrics.sumDebitDeposit() > 500;
    }
}