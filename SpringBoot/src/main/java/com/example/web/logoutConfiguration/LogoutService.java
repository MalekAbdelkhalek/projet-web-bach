package com.example.web.logoutConfiguration;


import com.example.web.tokenConfiguration.Token;
import com.example.web.tokenConfiguration.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {
    public Token storedToken;

    private final TokenRepository tokenRepository;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        {
            final String authHeader = request.getHeader("Authorization");
            final String jwt;
            if (authHeader == null ||!authHeader.startsWith("Bearer ")) {
                return;
            }
            jwt = authHeader.substring(7);
            storedToken = tokenRepository.findByToken(jwt)
                    .orElse(null);
            log.info(jwt);
            if (storedToken != null) {
                storedToken.setExpired(true);
                storedToken.setRevoked(true);
                tokenRepository.save(storedToken);
                SecurityContextHolder.clearContext();
            }
        }
    }
}
