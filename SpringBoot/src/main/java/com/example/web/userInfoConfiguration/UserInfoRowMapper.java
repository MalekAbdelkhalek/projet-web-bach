package com.example.web.userInfoConfiguration;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class UserInfoRowMapper implements RowMapper<UserInfo> {
    @Override
    public UserInfo mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new UserInfo(
                (UUID)rs.getObject("id"),
                rs.getString("firstname"),
                rs.getString("lastname"),
                rs.getString("email"),
                rs.getDate("birthdate"),
                rs.getString("phone"),
                rs.getString("gender"),
                rs.getDate("registrationdate")
        );
    }
}
