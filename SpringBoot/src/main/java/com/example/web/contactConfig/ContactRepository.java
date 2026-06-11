package com.example.web.contactConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.servlet.http.HttpServletRequest;
import java.security.Key;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Repository
@RequiredArgsConstructor

public class ContactRepository implements ContactDao {
    private final JdbcTemplate jdbcTemplate;
    private final HttpServletRequest httpServletRequest;
    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;

    @Override
    public int insertContact(Contact contact) {
        contact.setId(UUID.randomUUID());
        var sql = """
                INSERT INTO contact(id, subject, message, email ,name)
                VALUES(?, ?, ?, ?, ?);
                """;
        return jdbcTemplate.update(sql,
                contact.getId(), contact.getSubject(), contact.getMessage(), contact.getEmail(),contact.getName()
        );
    }

}
