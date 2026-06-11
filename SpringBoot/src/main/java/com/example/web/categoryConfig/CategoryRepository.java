package com.example.web.categoryConfig;

import com.example.web.expensesConfig.Expense;
import com.example.web.userInfoConfiguration.UserInfo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.servlet.http.HttpServletRequest;
import java.security.Key;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Repository
@RequiredArgsConstructor

public class CategoryRepository implements CategoryDao{

    private final JdbcTemplate jdbcTemplate;
    private final HttpServletRequest httpServletRequest;
    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;
    @Override
    public int insertCat(Category category) {
            var sql = """
                INSERT INTO categories(id, category, subcategory,email)
                VALUES(?, ?, ?, ?);
                """;
            return jdbcTemplate.update(sql,
                    category.getId(), category.getCategory(), category.getSubcategory(), category.getEmail()
            );
    }

    @Override
    public int insertCatAndSubCat(CategoryRequest categoryRequest) {
        log.info("repository subcategory");
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email = extractUsername(jwt);

        var sql = """
            INSERT INTO categories(id, category, subcategory, email)
            VALUES(?, ?, ?, ?);
            """;

        return jdbcTemplate.update(sql,
                UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE,
                categoryRequest.getCategory(),
                categoryRequest.getSubcategory(),
                email
        );
    }
    public List<CategoryResponse> getSubcategoriesGroupedByCategory() {
        log.info("repository categories");
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email = extractUsername(jwt);
        String sql = "SELECT category, STRING_AGG(subcategory, ',') AS subcategories FROM categories WHERE email = ? GROUP BY category";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CategoryResponse.class),email);
    }

    @Override
    public int deleteCategory(String category) {
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        log.info(email);
        var sql = """
        Delete FROM categories WHERE category = ? AND email = ?;
         """;

        return jdbcTemplate.update(sql, category, email);
    }

    @Override
    public int deleteSubCategory(String subCategory) {
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        log.info(email);
        var sql = """
        Delete FROM categories WHERE subcategory = ? AND email = ?;
         """;

        return jdbcTemplate.update(sql, subCategory, email);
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
