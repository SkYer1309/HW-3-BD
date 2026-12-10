package com.starbank.recommendationservice.controller;

import org.springframework.boot.info.BuildProperties;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
/**
 * REST-контроллер для управления приложением.
 * Предоставляет endpoints для сброса кеша и получения информации о сервисе.
 */
@RestController
@RequestMapping("/management")
public class ManagementController {

    private final CacheManager cacheManager;
    private final BuildProperties buildProperties;

    public ManagementController(CacheManager cacheManager, BuildProperties buildProperties) {
        this.cacheManager = cacheManager;
        this.buildProperties = buildProperties;
    }
    /**
     * Сбрасывает все кеши приложения.
     * Вызывается внешней системой мониторинга.
     *
     * @return ResponseEntity с кодом 200 OK
     */
    @PostMapping("/clear-caches")
    public ResponseEntity<Void> clearCaches() {
        cacheManager.getCacheNames().forEach(cacheName -> {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        });
        return ResponseEntity.ok().build();
    }
    /**
     * Возвращает информацию о сервисе (имя и версия из pom.xml).
     *
     * @return ResponseEntity с Map, содержащим name и version
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getInfo() {
        return ResponseEntity.ok(Map.of(
                "name", buildProperties.getArtifact(),
                "version", buildProperties.getVersion()
        ));
    }
}