package com.starbank.recommendationservice.repository;

import java.util.UUID;

public record UserInfo(UUID userId, String firstName, String lastName) {}