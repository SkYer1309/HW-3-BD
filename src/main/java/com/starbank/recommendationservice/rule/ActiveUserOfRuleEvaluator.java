package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.repository.UserMetrics;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component("ACTIVE_USER_OF")
public class ActiveUserOfRuleEvaluator implements RuleEvaluator {

    @Override
    public boolean evaluate(RuleQueryDto query, UUID userId, UserMetrics metrics) {
        String productType = query.getArguments().get(0);
        boolean result = switch (productType) {
            case "DEBIT" -> metrics.hasDebit();
            case "INVEST" -> metrics.hasInvest();
            case "CREDIT" -> metrics.hasCredit();
            case "SAVING" -> metrics.sumSavingDeposit() > 0;
            default -> false;
        };
        return query.isNegate() ? !result : result;
    }
}