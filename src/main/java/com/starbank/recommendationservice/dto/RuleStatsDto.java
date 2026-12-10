package com.starbank.recommendationservice.dto;

import java.util.UUID;
/**
 * DTO для передачи статистики срабатываний правила.
 * Содержит rule_id и count.
 */
public class RuleStatsDto {
    private UUID rule_id;
    private long count;

    public RuleStatsDto() {}

    public RuleStatsDto(UUID rule_id, long count) {
        this.rule_id = rule_id;
        this.count = count;
    }

    public UUID getRule_id() { return rule_id; }
    public void setRule_id(UUID rule_id) { this.rule_id = rule_id; }

    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}