package com.ordersaga.commerce.auth;

public record LoginResponse(String token, String tokenType, long expiresInMs) {
}
