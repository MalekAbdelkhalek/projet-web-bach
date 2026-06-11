//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.web.registerConfiguration;

import com.example.web.userConfiguration.UserRepo;
import com.example.web.userConfiguration.UserService;
import java.sql.SQLException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping({"/api"})
@Slf4j
public class RegisterController {
    private final RegisterService registerService;
    private final UserService userService;
    private final UserRepo userRepo;

    @PostMapping({"/register"})
    public ResponseEntity<AuthenticationResponse> registerUser(@RequestBody RegisterRequest request) throws SQLException {
        return ResponseEntity.ok(this.registerService.register(request));
    }

    @GetMapping(path = {"confirm"})
    public String confirm(@RequestParam("email") String email) {
        log.info(System.currentTimeMillis()+"   "+RegisterService.futureTime);
        if (this.userRepo.findEnableByUsername(email) == Boolean.FALSE) {
            if (System.currentTimeMillis() >= RegisterService.futureTime) {
                log.info("fetou 30secs");
                this.userService.deleteUserByEmail(email);
                return this.registerService.expiredEmail(email);
            } else {
                log.info("testtttttt w fetouch 30 secs");
                return this.registerService.confirmEmail(email);
            }
        } else {
            log.info("deja enabled");
            return this.registerService.expiredEmail(email);
        }
    }
}
