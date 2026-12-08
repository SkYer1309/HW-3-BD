package com.starbank.recommendationservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.starbank.recommendationservice.dto.RuleDto;
import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.dto.RuleStatsDto;
import com.starbank.recommendationservice.entity.RuleEntity;
import com.starbank.recommendationservice.rule.repository.RuleRepository;
import com.starbank.recommendationservice.rule.repository.RuleStatsRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/rule")
public class RuleController {

    private final RuleRepository ruleRepository;
    private final RuleStatsRepository ruleStatsRepository;
    private final ObjectMapper objectMapper;

    public RuleController(RuleRepository ruleRepository, RuleStatsRepository ruleStatsRepository, ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.ruleStatsRepository = ruleStatsRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    @CacheEvict(value = "recommendations", allEntries = true)
    @Transactional(transactionManager = "rulesTransactionManager")
    public ResponseEntity<RuleDto> createRule(@RequestBody RuleDto ruleDto) throws JsonProcessingException {
        RuleEntity entity = new RuleEntity();
        entity.setProductName(ruleDto.getProductName());
        entity.setProductId(ruleDto.getProductId());
        entity.setProductText(ruleDto.getProductText());
        entity.setRuleJson(objectMapper.writeValueAsString(ruleDto.getRule()));

        RuleEntity saved = ruleRepository.save(entity);

        RuleDto response = new RuleDto(
                saved.getId(),
                saved.getProductName(),
                saved.getProductId(),
                saved.getProductText(),
                ruleDto.getRule()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRules() throws JsonProcessingException {
        List<RuleDto> rules = ruleRepository.findAll().stream()
                .map(entity -> {
                    try {
                        List<RuleQueryDto> queries = objectMapper.readValue(
                                entity.getRuleJson(),
                                new TypeReference<List<RuleQueryDto>>() {}
                        );
                        return new RuleDto(
                                entity.getId(),
                                entity.getProductName(),
                                entity.getProductId(),
                                entity.getProductText(),
                                queries
                        );
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of("data", rules));
    }

    @DeleteMapping("/{id}")
    @CacheEvict(value = "recommendations", allEntries = true)
    @Transactional(transactionManager = "rulesTransactionManager")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID id) {
        // Удаляем статистику перед удалением правила
        ruleStatsRepository.findByRuleId(id).ifPresent(ruleStatsRepository::delete);
        ruleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRuleStats() {
        List<Object[]> results = ruleStatsRepository.findAllWithStats();
        List<RuleStatsDto> stats = results.stream()
                .map(row -> new RuleStatsDto((UUID) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of("stats", stats));
    }
}