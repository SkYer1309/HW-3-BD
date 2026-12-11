package com.starbank.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;
import java.util.UUID;
/**
 * DTO для передачи данных правила рекомендации.
 * Содержит id, productName, productId, productText и список условий rule.
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RuleDto {
    private UUID id;
    private String productName;
    private UUID productId;
    private String productText;
    private List<RuleQueryDto> rule;

    public RuleDto() {}

    public RuleDto(UUID id, String productName, UUID productId, String productText, List<RuleQueryDto> rule) {
        this.id = id;
        this.productName = productName;
        this.productId = productId;
        this.productText = productText;
        this.rule = rule;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public String getProductText() { return productText; }
    public void setProductText(String productText) { this.productText = productText; }

    public List<RuleQueryDto> getRule() { return rule; }
    public void setRule(List<RuleQueryDto> rule) { this.rule = rule; }
}