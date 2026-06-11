package com.example.web.userConfiguration;

import com.example.web.roleConfiguration.Role;

public interface UserService {
    void deleteUserByEmail(String Email);

    void deleteAfterDelay(String email);

    int enableUser(String email);
    User saveUser(User user);
    Role saveRole(Role role);
    void addRoleToUser(String username, String roleName);
    User getUser(String username);
    int changeCurrentUserPassword(String username, changePasswordForm changePasswordForm);
    void changeUserPassword(String username, changePasswordForm changePasswordForm);
}
