package com.example.web.userInfoConfiguration;

import com.example.web.userConfiguration.UserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class UserInfoService {
    private final UserInfoDao userinfodao;

    @Autowired
    public UserInfoService(UserInfoDao userinfodao) {
        this.userinfodao = userinfodao;
    }

    public List<UserInfo> getAllUsers(){
        return userinfodao.selectUsersInfo();
    }

    public List<UserInfoToShow> getUsers(){
        return userinfodao.selectUsers();
    }

    public void addNewUserInfo(UserInfo userinfo) {
        log.info("Saving  {} to the database", userinfo.getEmail());
        int result = userinfodao.insertUserInfo(userinfo);
        if (result != 1) {
            throw new IllegalStateException("oops something went wrong");
        }
    }

    public UserInfo getUserInfo(String email) {
        return userinfodao.selectUserInfoByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(String.format("UserInfo with id %s not found", email)));
    }

    public void deleteUserInfo(String email) {
     userinfodao.deleteUserInfoByEmail(email);
    }
    public void updateUserInfo(UserInfo userinfo, String email) {
     userinfodao.updateUserInfoByEmail(userinfo,email);
    }

    public int testUser(String email, String phone){
        return userinfodao.testUser(email,phone);}

}
