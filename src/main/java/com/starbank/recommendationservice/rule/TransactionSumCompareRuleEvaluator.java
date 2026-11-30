package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.repository.UserMetrics;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component("TRANSACTION_SUM_COMPARE")
public class TransactionSumCompareRuleEvaluator implements RuleEvaluator {

    @Override
    public boolean evaluate(RuleQueryDto query, UUID userId, UserMetrics metrics) {
        String productType = query.getArguments().get(0);
        String transactionType = query.getArguments().get(1);
        String operator = query.getArguments().get(2);
        long threshold = Long.parseLong(query.getArguments().get(3));

        long sum = calculateSum(productType, transactionType, metrics);
        boolean result = compare(sum, operator, threshold);

        return query.isNegate() ? !result : result;
    }

    private long calculateSum(String productType, String transactionType, UserMetrics metrics) {
        if ("DEBIT".equals(productType)) {
            return "DEPOSIT".equals(transactionType)
                    ? metrics.sumDebitDeposit()
                    : metrics.sumDebitWithdrawal();
        } else if ("SAVING".equals(productType) && "DEPOSIT".equals(transactionType)) {
            return metrics.sumSavingDeposit();
        }
        return 0;
    }

    private boolean compare(long value, String operator, long threshold) {
        return switch (operator) {
            case ">" -> value > threshold;
            case "<" -> value < threshold;
            case "=" -> value == threshold;
            case ">=" -> value >= threshold;
            case "<=" -> value <= threshold;
            default -> false;
        };
    }
}