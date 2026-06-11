package com.example.web.filter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.web.userConfiguration.UserRepo;
import com.example.web.userConfiguration.UserServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


@Slf4j
@RequiredArgsConstructor
public class AuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    private final JwtService jwtService;
    private  final UserRepo repository;

    @Value("${application.security.jwt.secret-key}")
    private  String jwtSecretKey;
    public final  AuthenticationManager authenticationManager;
    private UserServiceImpl f;
    public String accessToken;

    public String refreshToken;

    /*public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }*/
    public AuthenticationFilter(JwtService jwtService, UserRepo repository, String jwtSecretKey, AuthenticationManager authenticationManager) {
        this.jwtService = jwtService;
        this.repository = repository;
        this.jwtSecretKey = jwtSecretKey;
        this.authenticationManager = authenticationManager;
    }
    public Jws<Claims> extractAllClaims(String token) {

        Key key = Keys.hmacShaKeyFor(jwtSecretKey.getBytes());

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);

    }
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Jws<Claims> claims = extractAllClaims(token);
        return claimsResolver.apply(claims.getBody());
    }
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        try {
            String body = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            ObjectMapper objectMapper = new ObjectMapper();
            UserCredentials credentials = objectMapper.readValue(body, UserCredentials.class);
            log.info("Username is {} Password is {}", credentials.getUsername(), credentials.getPassword());

            Authentication authentication = new UsernamePasswordAuthenticationToken(credentials.getUsername(), credentials.getPassword());
            log.info("here");
            return authenticationManager.authenticate(authentication);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read request body.", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        User user = (User) authResult.getPrincipal();
        Algorithm algorithm = Algorithm.HMAC256(jwtSecretKey.getBytes());
        accessToken = JWT.create()
                .withSubject(user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + 500* 1000))
                .withIssuer(request.getRequestURI())
                .withClaim("roles", user.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList())
                ).sign(algorithm);
        refreshToken = JWT.create()
                .withSubject(user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + 10000 * 1000))
                .withIssuer(request.getRequestURI())
                .sign(algorithm);
        //response.setHeader("accessToken", accessToken);
        //response.setHeader("refreshToken", refreshToken);
        var User = repository.findByUsername(user.getUsername());
        jwtService.revokeAllUserTokens(User);
        jwtService.saveUserToken(User, accessToken);
        Map<String,String> toBeResponded = new HashMap<>();
        toBeResponded.put("accessToken", accessToken);
        toBeResponded.put("refreshToken", refreshToken);
        toBeResponded.put("msg", "well logged in");

        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), toBeResponded);

        log.info(accessToken+"    "+extractAllClaims(accessToken)+"    "+extractUsername(accessToken));
    }
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        // Handle authentication failure here
        //response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // Set the response status code
        log.info("failed to login");
        Map<String,String> toBeResponded = new HashMap<>();
        toBeResponded.put("msg", "failed to login");

        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), toBeResponded);
        // Write an error message
        /*Map<String,String> toBeResponded = new HashMap<>();
        toBeResponded.put("accessToken", null);
        toBeResponded.put("refreshToken", null);
        toBeResponded.put("msg", "failed to log in");
        log.info(toBeResponded.toString());

        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), toBeResponded);*/
    }
}
