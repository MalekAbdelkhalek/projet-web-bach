package com.example.web.userInfoConfiguration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Slf4j
@Repository
public class UserInfoRepository implements UserInfoDao {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public UserInfoRepository(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserInfo> selectUsersInfo() {
        var sql = """
                SELECT * FROM userinfo
                """;
        return jdbcTemplate.query(sql, new UserInfoRowMapper());
    }

    @Override
    public List<UserInfoToShow> selectUsers() {
        var sql = """
                SELECT DISTINCT CONCAT(ui.firstname, ' ', ui.lastname) AS fullName, email, phone
                FROM userinfo ui
                JOIN users u ON ui.email = u.username
                JOIN users_roles ur ON u.id = ur.user_id
                JOIN roles r ON ur.roles_id = r.id
                WHERE r.name = 'ROLE_EMPLOYEE';    
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            UserInfoToShow employeeInfo = new UserInfoToShow();
            employeeInfo.setFullName(rs.getString("fullName"));
            employeeInfo.setEmail(rs.getString("email"));
            employeeInfo.setPhone(rs.getString("phone"));
            return employeeInfo;
        });
    }

    @Override
    public int insertUserInfo(UserInfo userinfo) {
        userinfo.setId(UUID.randomUUID());
        userinfo.setRegistrationdate(new Timestamp(System.currentTimeMillis()));
        var sql = """
                INSERT INTO userinfo(id, firstname, lastname, email, birthdate, phone, gender, registrationdate)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?);
                """;
        return jdbcTemplate.update(sql,
                userinfo.getId(), userinfo.getFirstname(), userinfo.getLastname(), userinfo.getEmail(), userinfo.getBirthdate(),
                userinfo.getPhone(), userinfo.getGender(), userinfo.getRegistrationdate()
        );
    }

    @Override
    public Optional<UserInfo> selectUserInfoByEmail(String email) {
        var sql = """
                SELECT * FROM userinfo
                WHERE email = ?
                """;
        return jdbcTemplate.query(sql, new UserInfoRowMapper(), email)
                .stream()
                .findFirst();
    }

    @Override
    public void deleteUserInfoByEmail(String email) {
        String deleteTokensSql = "DELETE FROM token WHERE user_id = (SELECT id FROM users WHERE username = ?)";
        jdbcTemplate.update(deleteTokensSql, email);

        // Step 2: Delete user's roles from the users_roles table
        String deleteUserRolesSql = "DELETE FROM users_roles WHERE user_id = (SELECT id FROM users WHERE username = ?)";
        jdbcTemplate.update(deleteUserRolesSql, email);

        // Step 3: Delete the user from the userinfo and users tables
        String deleteUserInfoSql = "DELETE FROM userinfo WHERE email = ?";
        jdbcTemplate.update(deleteUserInfoSql, email);

        String deleteUserSql = "DELETE FROM users WHERE username = ?";
        jdbcTemplate.update(deleteUserSql, email);
    }

    @Override
    public void updateUserInfoByEmail(UserInfo userinfo, String email) {
        var sql = """
            UPDATE userinfo
            SET firstname = ?, lastname = ?, birthdate = ?, gender = ?
            WHERE email = ?
            """;
        jdbcTemplate.update(sql,
                userinfo.getFirstname(), userinfo.getLastname(), userinfo.getBirthdate(),
                userinfo.getGender(),email
        );


    }
    @Override
    public int testUser(String email, String phone) {
        var sql = """
            SELECT COUNT(*) FROM userinfo
            WHERE email = ? OR phone = ?
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class, email, phone);
    }


}


