
package com.example.web.userConfiguration;

import com.example.web.roleConfiguration.Role;
import com.example.web.roleConfiguration.RoleRepo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService {
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this.getUser(username);
        Collection<GrantedAuthority> authorities = new ArrayList();
        if(user!=null){
            user.getRoles().forEach((role) -> {
                authorities.add(new SimpleGrantedAuthority(role.getName()));
            });
        }
        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), authorities);
    }

    public void scheduleUserDeletion(String email) {
        this.scheduler.schedule(() -> {
            this.deleteAfterDelay(email);
        }, 15L, TimeUnit.MINUTES);
    }

    public int enableUser(String email) {
        return this.userRepo.enableUser(email);
    }

    public User saveUser(User user) {
        log.info("Saving user {} to the database", user.getUsername());
        user.setPassword(this.passwordEncoder.encode(user.getPassword()));
        return (User)this.userRepo.save((User)Objects.requireNonNull(user));
    }

    public void deleteUserByEmail(String email) {
        User user = this.userRepo.findByUsername(email);
        if (user != null) {
            log.info("deleting user {} to the database", email);
            this.userRepo.delete((User)Objects.requireNonNull(this.userRepo.findByUsername(email)));
        }

    }

    public void deleteAfterDelay(String email) {
        if (this.userRepo.findEnableByUsername(email) == Boolean.FALSE) {
            this.deleteUserByEmail(email);
        } else {
            log.info("allah ghalb, confirma l user");
        }

    }

    public Role saveRole(Role role) {
        log.info("Saving role {} to the database", role.getName());
        return (Role)this.roleRepo.save((Role)Objects.requireNonNull(role));
    }

    public void addRoleToUser(String username, String roleName) {
        log.info("Adding role {} to user {}", roleName, username);
        User user = this.getUser(username);
        Role role = this.roleRepo.findByName(roleName);
        user.getRoles().add(role);
    }

    public User getUser(String username) {
        log.info("Fetching user {}", username);
        return this.userRepo.findByUsername((String)Objects.requireNonNull(username));
    }

    public int changeCurrentUserPassword(String username, changePasswordForm changePasswordForm) {
        User user = this.getUser(username);
        if (this.passwordEncoder.matches(changePasswordForm.getCurrentPassword(), user.getPassword())) {
            user.setPassword(this.passwordEncoder.encode(changePasswordForm.getNewPassword()));
            this.userRepo.save(user);
            return 1;
        } else {
            log.info("Current password is incorrect");
            return 0;
        }
    }

    public void changeUserPassword(String username, changePasswordForm changePasswordForm) {
        User user = this.getUser(username);
        user.setPassword(this.passwordEncoder.encode(changePasswordForm.getNewPassword()));
        this.userRepo.save(user);
    }

    public UserServiceImpl(final UserRepo userRepo, final RoleRepo roleRepo, final PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
    }
}
