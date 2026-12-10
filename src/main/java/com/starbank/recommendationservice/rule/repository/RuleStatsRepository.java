package com.starbank.recommendationservice.rule.repository;

import com.starbank.recommendationservice.entity.RuleStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleStatsRepository extends JpaRepository<RuleStats, UUID> {

    Optional<RuleStats> findByRuleId(UUID ruleId);

    @Modifying
    @Transactional
    @Query("UPDATE RuleStats s SET s.count = s.count + 1 WHERE s.rule.id = :ruleId")
    int incrementCount(@Param("ruleId") UUID ruleId);

    @Query("SELECT r.id, COALESCE(s.count, 0) FROM RuleEntity r LEFT JOIN RuleStats s ON s.rule.id = r.id")
    List<Object[]> findAllWithStats();
}