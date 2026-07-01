package com.ordersaga.commerce.auth;

import com.ordersaga.commerce.security.JwtProperties;
import com.ordersaga.commerce.security.JwtTokenProvider;
import com.ordersaga.contracts.UnauthorizedException;
import com.ordersaga.contracts.UserRole;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Map<String, DemoUser> USERS = Map.of(
            "customer", new DemoUser("customer123", List.of(UserRole.CUSTOMER)),
            "admin", new DemoUser("admin123", List.of(UserRole.ADMIN)));

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    public AuthService(JwtTokenProvider jwtTokenProvider, JwtProperties jwtProperties) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
    }

    public LoginResponse login(LoginRequest request) {
        DemoUser user = USERS.get(request.username());
        if (user == null || !user.password().equals(request.password())) {
            throw new UnauthorizedException("Invalid username or password");
        }
        String token = jwtTokenProvider.createToken(request.username(), user.roles());
        return new LoginResponse(token, "Bearer", jwtProperties.expirationMs());
    }

    private record DemoUser(String password, List<UserRole> roles) {
    }
}
