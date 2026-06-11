package com.example.web.userInfoConfiguration;

import java.util.List;
import java.util.Optional;

public interface UserInfoDao {
    List<UserInfo> selectUsersInfo();

    List<UserInfoToShow> selectUsers();

    int insertUserInfo(UserInfo userinfo);
    void deleteUserInfoByEmail(String email);
    Optional<UserInfo> selectUserInfoByEmail(String email);

    void updateUserInfoByEmail(UserInfo userinfo, String email);
    int testUser(String email, String phone);
}
