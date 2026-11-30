package com.starbank.recommendationservice.rule;

import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.repository.UserMetrics;
import java.util.UUID;

public interface RuleEvaluator {
    boolean evaluate(RuleQueryDto query, UUID userId, UserMetrics metrics);
}