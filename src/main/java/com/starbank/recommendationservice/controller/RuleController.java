package com.starbank.recommendationservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.starbank.recommendationservice.dto.RuleDto;
import com.starbank.recommendationservice.dto.RuleQueryDto;
import com.starbank.recommendationservice.entity.RuleEntity;
import com.starbank.recommendationservice.rule.repository.RuleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/rule")
public class RuleController {

    private final RuleRepository ruleRepository;
    private final ObjectMapper objectMapper;

    public RuleController(RuleRepository ruleRepository, ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping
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
    @Transactional(transactionManager = "rulesTransactionManager")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID id) {
        ruleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}