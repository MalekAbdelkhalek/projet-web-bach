package com.example.web.expensesConfig;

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
import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Repository
@RequiredArgsConstructor

public class ExpenseRepository implements ExpenseDao{
    private final JdbcTemplate jdbcTemplate;
    private final HttpServletRequest httpServletRequest;
    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;

    @Override
    public int insertExpense(Expense expense) {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        expense.setEmail(email);
        expense.setId(UUID.randomUUID());
        var sql = """
                INSERT INTO expenses(id, addingdate, amount, category, subcategory, email)
                VALUES(?, ?, ?, ?, ?, ?);
                """;
        return jdbcTemplate.update(sql,
                expense.getId(), expense.getAddingdate(), expense.getAmount(), expense.getCategory(),
                expense.getSubcategory(), expense.getEmail()
        );
    }
    public int insertExpenseToul(Expense expense) {
        var sql = """
                INSERT INTO expenses(id, addingdate, amount, category, subcategory, email)
                VALUES(?, ?, ?, ?, ?, ?);
                """;
        return jdbcTemplate.update(sql,
                expense.getId(), expense.getAddingdate(), expense.getAmount(), expense.getCategory(),
                expense.getSubcategory(), expense.getEmail()
        );
    }

    @Override
    public int deleteExpense(UUID id) {
        final String authHeader = httpServletRequest.getHeader("Authorization");

        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        log.info(email);
        var sql = """
        Delete FROM expenses WHERE id = ?;
         """;

        return jdbcTemplate.update(sql, id);
    }
    @Override
    public List<CategoryAndAmount> getHighestCategories() {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        var sql = """
    SELECT category, SUM(amount) as totalAmount
    FROM expenses
    WHERE email = ?
    GROUP BY category
    ORDER BY totalAmount DESC
    LIMIT 3;
    """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryAndAmount.class), email);
    }

    @Override
    public List<CategoryAndAmount> getCategories() {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email = extractUsername(jwt);

        // Get the current year
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        var sql = """
        SELECT category, SUM(amount) as totalAmount
        FROM expenses
        WHERE email = ? AND EXTRACT(YEAR FROM addingdate) = ?
        GROUP BY category;
    """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryAndAmount.class), email, currentYear);
    }


    @Override
    public List<CategoryName> getCategoriesNames() {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        var sql = """
   SELECT DISTINCT category
    FROM expenses
    WHERE email = ?
    """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryName.class), email);    }

    @Override
    public List<SubCatOfHighestCat> getSubCatOfHighestCat(String category) {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        var sql = """
    SELECT subcategory, SUM(amount) as totalAmount
    FROM expenses
    WHERE email = ? AND category = ?
    GROUP BY subcategory
    ORDER BY totalAmount DESC
    LIMIT 3;
    """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<> (SubCatOfHighestCat.class), email,category);
    }
    @Override
    public List<Expense> getExpensesByCategory(String category) {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        var sql = """
SELECT id,addingdate, amount, category, subcategory
FROM expenses
WHERE email = ? AND category = ?
""";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<> (Expense.class), email,category);
    }


    @Override
    public List<Expense> extractLastExpenses() {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        var sql = """
            SELECT id,addingdate, amount, category, subcategory
            FROM expenses
            WHERE email = ?
            ORDER BY addingdate DESC
            LIMIT 3;
            """;
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Expense.class), email);

    }
    @Override
    public List<Expense> extractAllExpenses() {
        final String authHeader = httpServletRequest.getHeader("Authorization");
        // Extract the JWT token from the Authorization header
        String jwt = authHeader.substring(7);
        String email=extractUsername(jwt);
        var sql = """
            SELECT id,addingdate, amount, category, subcategory
            FROM expenses
            WHERE email = ?;
            """;
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Expense.class), email);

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
