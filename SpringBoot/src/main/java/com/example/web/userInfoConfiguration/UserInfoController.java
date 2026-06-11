package com.example.web.userInfoConfiguration;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.security.Key;
import java.util.List;
import java.util.function.Function;

@Slf4j
@RestController
@RequestMapping("api")
@RequiredArgsConstructor
public class UserInfoController {


    private final UserInfoService userinfoservice;
    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;

    /*@PostMapping("add")
    public void addUserInfo(@RequestBody UserInfo userInfo) {
        userinfoservice.addNewUserInfo(userInfo);
    }*/
    @GetMapping("users")
    public List<UserInfo> getAllUserInfo() {
        return userinfoservice.getAllUsers();
    }
    @GetMapping("user")
    public UserInfo getCurrentUser(HttpServletRequest httpServletRequest) {
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);

        return userinfoservice.getUserInfo(email);
    }
    @PutMapping("update/user")
    public void updateCurrentUser(@RequestBody UserInfo userinfo, HttpServletRequest httpServletRequest) {
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);

        userinfoservice.updateUserInfo(userinfo,email);
    }
    @DeleteMapping("delete/user")
    public void deleteCurrentUser(HttpServletRequest httpServletRequest) {
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);

        userinfoservice.deleteUserInfo(email);
    }


    @GetMapping("usersinfo")
    public List<UserInfoToShow> getAllUsersInfo() {
        return userinfoservice.getUsers();
    }

    @GetMapping("find/{email}")
    public UserInfo getUserInfo(@PathVariable("email") String email) {
        return userinfoservice.getUserInfo(email);
    }
    @DeleteMapping("delete/{email}")
    public void deleteUserInfo(@PathVariable("email") String email) {
        log.info("user deleted is:" + email);
        userinfoservice.deleteUserInfo(email);
    }

    @PutMapping("update/{email}")
    public void updateUserInfo(@RequestBody UserInfo userinfo, @PathVariable("email") String email) {
        userinfoservice.updateUserInfo(userinfo,email);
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
