package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.repository.UserMetrics;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component("TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW")
public class TransactionSumCompareDepositWithdrawRuleEvaluator implements RuleEvaluator {

    @Override
    public boolean evaluate(RuleQueryDto query, UUID userId, UserMetrics metrics) {
        String productType = query.getArguments().get(0);
        String operator = query.getArguments().get(1);

        long depositSum = 0;
        long withdrawSum = 0;

        if ("DEBIT".equals(productType)) {
            depositSum = metrics.sumDebitDeposit();
            withdrawSum = metrics.sumDebitWithdrawal();
        }

        boolean result = compare(depositSum, withdrawSum, operator);

        return query.isNegate() ? !result : result;
    }

    private boolean compare(long deposit, long withdraw, String operator) {
        return switch (operator) {
            case ">" -> deposit > withdraw;
            case "<" -> deposit < withdraw;
            case "=" -> deposit == withdraw;
            case ">=" -> deposit >= withdraw;
            case "<=" -> deposit <= withdraw;
            default -> false;
        };
    }
}