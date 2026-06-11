package com.example.web.userConfiguration;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.web.filter.JwtService;
import com.example.web.roleConfiguration.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class UserController {
    private final UserService userService;
    private final UserRepo repository;
    private final JwtService jwtService;
    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;




    /*@GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        return ResponseEntity.ok().body(userService.getUsers());
    }*/

    /*@GetMapping("/user/{username}")
    public ResponseEntity<User> getUser(@PathVariable("username") String username) {
        return ResponseEntity.ok().body(userService.getUser(username));
    }*/

    /*@PostMapping("/user/save")
    public ResponseEntity<User> saveUser(@RequestBody User user) {
        URI uri = URI.create(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/user/save")
                        .toUriString()
        );
        return ResponseEntity.created(uri).body(userService.saveUser(user));
    }*/

    /*@PostMapping("/role/save")
    public ResponseEntity<Role> saveRole(@RequestBody Role role) {
        URI uri = URI.create(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/role/save")
                        .toUriString()
        );
        return ResponseEntity.created(uri).body(userService.saveRole(role));
    }*/
   /* @GetMapping("/user")
    public ResponseEntity<User> getUser(HttpServletRequest httpServletRequest) {
        // Get the Authorization header from the request
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Check if the Authorization header is present and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String username=extractUsername(jwt);

        return ResponseEntity.ok().body(userService.getUser(username));
    }*/

    /*@PutMapping("/user/update")
    public ResponseEntity<?> addRoleToUser(@RequestBody RoleToUserForm form) {
        userService.addRoleToUser(form.getUsername(), form.getRoleName());
        return ResponseEntity.ok().build();
    }*/


   /* @GetMapping("/user/update")
    public ResponseEntity<String> getUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }*/
   @GetMapping("/check/{email}")
    public ResponseEntity<Boolean> CheckEnable(@PathVariable("email") String email) {
       return ResponseEntity.ok(repository.findEnableByUsername(email));
   }

    @PutMapping("/change-password/user")
    public int changeCurrentUserPassword(HttpServletRequest httpServletRequest,@RequestBody changePasswordForm changePasswordForm){
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String username=extractUsername(jwt);
        return userService.changeCurrentUserPassword(username,changePasswordForm);
    }
    @PutMapping("/change-password/user/{email}")
    public void changeUserPassword(@PathVariable("email") String username,@RequestBody changePasswordForm changePasswordForm){
        log.info(changePasswordForm.getNewPassword());
        userService.changeUserPassword(username,changePasswordForm);
    }

    @GetMapping("/token/refresh")
    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String authorizationHeader = request.getHeader(AUTHORIZATION);
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            try {
                String refreshToken = authorizationHeader.substring("Bearer ".length());
                Algorithm algorithm = Algorithm.HMAC256(jwtSecretKey.getBytes());
                JWTVerifier verifier = JWT.require(algorithm).build();
                DecodedJWT decodedJWT = verifier.verify(refreshToken);
                String username  = decodedJWT.getSubject();
                User user = userService.getUser(username);
                String accessToken = JWT.create()
                        .withSubject(user.getUsername())
                        .withExpiresAt(new Date(System.currentTimeMillis() + 500 * 1000))
                        .withIssuer(request.getRequestURI())
                        .withClaim("roles", user.getRoles().stream().map(Role::getName).collect(Collectors.toList()))
                        .sign(algorithm);
                Map<String,String> tokens = new HashMap<>();
                tokens.put("accessToken", accessToken);
                tokens.put("refreshToken", refreshToken);
                response.setContentType(APPLICATION_JSON_VALUE);
                new ObjectMapper().writeValue(response.getOutputStream(), tokens);
                log.info("accessToken: "+accessToken);
                log.info("refreshToken: "+refreshToken);
                var User = repository.findByUsername(user.getUsername());
                log.info("user: "+User);
                jwtService.revokeAllUserTokens(User);
                jwtService.saveUserToken(User, accessToken);
            } catch (Exception exception) {
                log.info("here");
                log.error("Error logging in: {}", exception.getMessage());
                response.setHeader("error", exception.getMessage());
                response.setStatus(FORBIDDEN.value());
                // response.sendError(FORBIDDEN.value());

                Map<String,String> errors = new HashMap<>();
                errors.put("error_message", exception.getMessage());
                response.setContentType(APPLICATION_JSON_VALUE);
                new ObjectMapper().writeValue(response.getOutputStream(), errors);
            }
        } else
            throw new RuntimeException("Refresh token is missing");
    }

    @Data
    private static class RoleToUserForm {
        private String username;
        private String roleName;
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
}

