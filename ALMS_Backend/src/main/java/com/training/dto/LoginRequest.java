package com.training.dto;

public record LoginRequest(String email, String password, boolean rememberMe) {}
