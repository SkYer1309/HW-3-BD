package com.starbank.recommendationservice.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;
import java.util.UUID;

@Repository
public class RecommendationRepository {
    /**
     * Репозиторий для работы с базой данных H2.
     * Содержит методы для получения метрик пользователей и поиска по имени/username.
     */
    private final JdbcTemplate jdbcTemplate;

    public RecommendationRepository(@Qualifier("jdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UserMetrics getUserMetrics(UUID userId) {
        String sql = """
                SELECT
                    COUNT(CASE WHEN p.type = 'DEBIT' THEN 1 END) > 0 AS has_debit,
                    COUNT(CASE WHEN p.type = 'INVEST' THEN 1 END) > 0 AS has_invest,
                    COUNT(CASE WHEN p.type = 'CREDIT' THEN 1 END) > 0 AS has_credit,
                    COALESCE(SUM(CASE WHEN p.type = 'SAVING' AND t.type = 'DEPOSIT' THEN t.amount ELSE 0 END), 0) AS sum_saving_deposit,
                    COALESCE(SUM(CASE WHEN p.type = 'DEBIT' AND t.type = 'DEPOSIT' THEN t.amount ELSE 0 END), 0) AS sum_debit_deposit,
                    COALESCE(SUM(CASE WHEN p.type = 'DEBIT' AND t.type = 'WITHDRAW' THEN t.amount ELSE 0 END), 0) AS sum_debit_withdrawal
                FROM transactions t
                JOIN products p ON t.product_id = p.id
                WHERE t.user_id = ?
                """;

        return jdbcTemplate.queryForObject(sql, (ResultSet rs, int rowNum) -> new UserMetrics(
                rs.getBoolean("has_debit"),
                rs.getBoolean("has_invest"),
                rs.getBoolean("has_credit"),
                rs.getLong("sum_saving_deposit"),
                rs.getLong("sum_debit_deposit"),
                rs.getLong("sum_debit_withdrawal")
        ), userId);
    }

    /**
     * Поиск пользователей по имени или фамилии (частичное совпадение)
     */
    public List<UserInfo> findUsersByName(String name) {
        String sql = "SELECT id, first_name, last_name FROM users WHERE first_name LIKE ? OR last_name LIKE ?";
        String pattern = "%" + name + "%";
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> new UserInfo(
                UUID.fromString(rs.getString("id")),
                rs.getString("first_name"),
                rs.getString("last_name")
        ), pattern, pattern);
    }

    /**
     * Поиск пользователя по username (точное совпадение)
     */
    public List<UserInfo> findUsersByUsername(String username) {
        String sql = "SELECT id, first_name, last_name FROM users WHERE username = ?";
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> new UserInfo(
                UUID.fromString(rs.getString("id")),
                rs.getString("first_name"),
                rs.getString("last_name")
        ), username);
    }
    /**
     * Поиск по username ИЛИ имени/фамилии (частичное совпадение)
     */
    public List<UserInfo> findUsersByNameOrUsername(String query) {
        String sql = "SELECT id, first_name, last_name FROM users " +
                "WHERE username = ? OR first_name LIKE ? OR last_name LIKE ?";
        String pattern = "%" + query + "%";
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> new UserInfo(
                UUID.fromString(rs.getString("id")),
                rs.getString("first_name"),
                rs.getString("last_name")
        ), query, pattern, pattern);
    }
}