package com.starbank.recommendationservice.dto;

import java.util.List;
/**
 * DTO для представления условия правила.
 * Содержит query (тип условия), arguments и negate.
 */
public class RuleQueryDto {
    private String query;
    private List<String> arguments;
    private boolean negate;

    public RuleQueryDto() {}

    public RuleQueryDto(String query, List<String> arguments, boolean negate) {
        this.query = query;
        this.arguments = arguments;
        this.negate = negate;
    }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public List<String> getArguments() { return arguments; }
    public void setArguments(List<String> arguments) { this.arguments = arguments; }

    public boolean isNegate() { return negate; }
    public void setNegate(boolean negate) { this.negate = negate; }
}