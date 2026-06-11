//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.web.registerConfiguration;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.web.email.EmailSender;
import com.example.web.filter.JwtService;
import com.example.web.userConfiguration.User;
import com.example.web.userConfiguration.UserRepo;
import com.example.web.userConfiguration.UserService;
import com.example.web.userConfiguration.UserServiceImpl;
import com.example.web.userInfoConfiguration.UserInfo;
import com.example.web.userInfoConfiguration.UserInfoService;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterService {
    private static final Logger log = LoggerFactory.getLogger(RegisterService.class);
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final UserServiceImpl userServiceImp;
    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final UserInfoService userInfoService;
    private final EmailSender emailSender;
    private static long currentTime = System.currentTimeMillis();
    public static long futureTime=currentTime + 1000L;
    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;

    public AuthenticationResponse register(RegisterRequest request) throws SQLException {
        String email = request.getEmail();
        String phone = request.getPhone();
        log.info(currentTime+"   "+futureTime);
        if (this.userRepo.findByUsername(email) == null) {
            User user = new User();
            user.setUsername(request.getEmail());
            user.setPassword(request.getPassword());
            user.setRoles(request.getRoles());
            this.userService.saveUser(user);
        }

        Boolean enabled = this.userRepo.findEnableByUsername(email);
        if (this.userInfoService.testUser(email, phone) == 0) {
            if (enabled == Boolean.FALSE) {
                String link = "http://localhost:8080/api/confirm?email=" + email;
                this.emailSender.send(request.getEmail(), this.buildEmail(request.getFirstname(), link));
                AuthenticationResponse authenticationResponse = new AuthenticationResponse();
                authenticationResponse.setAccessToken((String)null);
                authenticationResponse.setRefreshToken((String)null);
                authenticationResponse.setMsgDisplayed("waiting for confirmation");
                log.info("send email");
                this.userServiceImp.scheduleUserDeletion(email);
                return authenticationResponse;
            } else {
                UserInfo userInfo = new UserInfo();
                userInfo.setId(UUID.randomUUID());
                userInfo.setFirstname(request.getFirstname());
                userInfo.setLastname(request.getLastname());
                userInfo.setEmail(request.getEmail());
                userInfo.setBirthdate(request.getBirthdate());
                userInfo.setPhone(request.getPhone());
                userInfo.setGender(request.getGender());
                userInfo.setRegistrationdate(new Timestamp(System.currentTimeMillis()));
                Algorithm algorithm = Algorithm.HMAC256(this.jwtSecretKey.getBytes());
                User user = this.userRepo.findByUsername(email);
                String accessToken = JWT.create().withSubject(user.getUsername()).withExpiresAt(new Date(System.currentTimeMillis() + 500000L)).withIssuer(request.getRequestURI()).withClaim("roles", (List)user.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList())).sign(algorithm);
                String refreshToken = JWT.create().withSubject(user.getUsername()).withIssuer(request.getRequestURI()).withExpiresAt(new Date(System.currentTimeMillis() + 10000000L)).sign(algorithm);
                Map<String, String> tokens = new HashMap();
                tokens.put("accessToken", accessToken);
                tokens.put("refreshToken", refreshToken);
                this.userInfoService.addNewUserInfo(userInfo);
                log.info("mena nsaviw l userInfo");
                this.jwtService.saveUserToken(user, accessToken);
                AuthenticationResponse authenticationResponse = new AuthenticationResponse();
                authenticationResponse.setAccessToken(accessToken);
                authenticationResponse.setRefreshToken(refreshToken);
                authenticationResponse.setMsgDisplayed("signed up successfully");
                return authenticationResponse;
            }
        } else {
            AuthenticationResponse authenticationResponse = new AuthenticationResponse();
            authenticationResponse.setAccessToken((String)null);
            authenticationResponse.setRefreshToken((String)null);
            authenticationResponse.setMsgDisplayed("failed to sign up");
            return authenticationResponse;
        }
    }

    private String buildEmail(String name, String link) {
        return "<div style=\"font-family:Helvetica,Arial,sans-serif;font-size:16px;margin:0;color:#0b0c0c\">\n\n<span style=\"display:none;font-size:1px;color:#fff;max-height:0\"></span>\n\n  <table role=\"presentation\" width=\"100%\" style=\"border-collapse:collapse;min-width:100%;width:100%!important\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\">\n    <tbody><tr>\n      <td width=\"100%\" height=\"53\" bgcolor=\"#0b0c0c\">\n        \n        <table role=\"presentation\" width=\"100%\" style=\"border-collapse:collapse;max-width:580px\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" align=\"center\">\n          <tbody><tr>\n            <td width=\"70\" bgcolor=\"#0b0c0c\" valign=\"middle\">\n                <table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\"border-collapse:collapse\">\n                  <tbody><tr>\n                    <td style=\"padding-left:10px\">\n                  \n                    </td>\n                    <td style=\"font-size:28px;line-height:1.315789474;Margin-top:4px;padding-left:10px\">\n                      <span style=\"font-family:Helvetica,Arial,sans-serif;font-weight:700;color:#ffffff;text-decoration:none;vertical-align:top;display:inline-block\">Confirm your email</span>\n                    </td>\n                  </tr>\n                </tbody></table>\n              </a>\n            </td>\n          </tr>\n        </tbody></table>\n        \n      </td>\n    </tr>\n  </tbody></table>\n  <table role=\"presentation\" class=\"m_-6186904992287805515content\" align=\"center\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\"border-collapse:collapse;max-width:580px;width:100%!important\" width=\"100%\">\n    <tbody><tr>\n      <td width=\"10\" height=\"10\" valign=\"middle\"></td>\n      <td>\n        \n                <table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\"border-collapse:collapse\">\n                  <tbody><tr>\n                    <td bgcolor=\"#1D70B8\" width=\"100%\" height=\"10\"></td>\n                  </tr>\n                </tbody></table>\n        \n      </td>\n      <td width=\"10\" valign=\"middle\" height=\"10\"></td>\n    </tr>\n  </tbody></table>\n\n\n\n  <table role=\"presentation\" class=\"m_-6186904992287805515content\" align=\"center\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\"border-collapse:collapse;max-width:580px;width:100%!important\" width=\"100%\">\n    <tbody><tr>\n      <td height=\"30\"><br></td>\n    </tr>\n    <tr>\n      <td width=\"10\" valign=\"middle\"><br></td>\n      <td style=\"font-family:Helvetica,Arial,sans-serif;font-size:19px;line-height:1.315789474;max-width:560px\">\n        \n            <p style=\"Margin:0 0 20px 0;font-size:19px;line-height:25px;color:#0b0c0c\">Hi " + name + ",</p><p style=\"Margin:0 0 20px 0;font-size:19px;line-height:25px;color:#0b0c0c\"> Thank you for registering. Please click on the below link to activate your account: </p><blockquote style=\"Margin:0 0 20px 0;border-left:10px solid #b1b4b6;padding:15px 0 0.1px 15px;font-size:19px;line-height:25px\"><p style=\"Margin:0 0 20px 0;font-size:19px;line-height:25px;color:#0b0c0c\"> <a href=\"" + link + "\">Activate Now</a> </p></blockquote>\n Link will expire in 15 minutes. <p>See you soon</p>        \n      </td>\n      <td width=\"10\" valign=\"middle\"><br></td>\n    </tr>\n    <tr>\n      <td height=\"30\"><br></td>\n    </tr>\n  </tbody></table><div class=\"yj6qo\"></div><div class=\"adL\">\n\n</div></div>";
    }

    @Transactional
    public String confirmEmail(String email) {
        this.userService.enableUser(email);
        return "<style>\n" +
                "  body {\n" +
                "    height: 100%;\n" +
                "    margin: 0;\n" +
                "    font-family: Arial, sans-serif;\n" +
                "    display: flex;\n" +
                "    justify-content: center;\n" +
                "    align-items: center;\n" +
                "    background-color: rgb(192, 252, 192);\n" +
                "  }\n" +
                "\n" +
                "  .confirmation-box {\n" +
                "    background: #fff;\n" +
                "    padding: 100px;\n" +
                "    width: 350px;\n" +
                "    border-radius: 8px;\n" +
                "    box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);\n" +
                "    text-align: center;\n" +
                "  }\n" +
                "\n" +
                "  .confirmation-box h2 {\n" +
                "    color: #4CAF50;\n" +
                "    margin: 0.5em 0;\n" +
                "  }\n" +
                "\n" +
                "  .confirmation-box p {\n" +
                "    margin: 0.5em 0;\n" +
                "    color: #555;\n" +
                "  }\n" +
                "\n" +
                "  .confirmation-box button {\n" +
                "    background-color: #4CAF50;\n" +
                "    color: white;\n" +
                "    border: none;\n" +
                "    padding: 15px 100px;\n" +
                "    text-align: center;\n" +
                "    text-decoration: none;\n" +
                "    display: inline-block;\n" +
                "    font-size: 16px;\n" +
                "    margin: 4px 2px;\n" +
                "    cursor: pointer;\n" +
                "    border-radius: 4px;\n" +
                "  }\n" +
                "</style>\n" +
                "\n" +
                "<body>\n" +
                "  <div class=\"confirmation-box\">\n" +
                "    <h2><strong>Link Confirmed!</strong></h2>\n" +
                "    <br><br>\n" +
                "    <p>Your Gmail has been confirmed!</p>\n" +
                "    <br><br>\n" +
                "    <button onclick=\"closeWindow()\">OK</button>\n" +
                "  </div>\n" +
                "\n" +
                "  <script>\n" +
                "    function closeWindow() {\n" +
                "      window.close();\n" +
                "    }\n" +
                "  </script>\n" +
                "</body>\n";  }

    @Transactional
    public String expiredEmail(String email) {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "\n" +
                "<head>\n" +
                "  <style>\n" +
                "    .error-circle {\n" +
                "      width: 70px;\n" +
                "      height: 70px;\n" +
                "      background: #D32F2F;\n" +
                "      border-radius: 50%;\n" +
                "      border: 4px solid white;\n" +
                "      color: white;\n" +
                "      margin-bottom: 20px;\n" +
                "      font-size: 45px;\n" +
                "      font-weight: bold;\n" +
                "      line-height: 70px;\n" +
                "      text-align: center;\n" +
                "      margin: auto;\n" +
                "    }\n" +
                "\n" +
                "    body {\n" +
                "      font-family: Arial, sans-serif;\n" +
                "      margin: 0;\n" +
                "    }\n" +
                "\n" +
                "    .modal-background {\n" +
                "      position: fixed;\n" +
                "      top: 0;\n" +
                "      left: 0;\n" +
                "      right: 0;\n" +
                "      bottom: 0;\n" +
                "      background-color: rgba(0, 0, 0, 0.5);\n" +
                "      display: flex;\n" +
                "      align-items: center;\n" +
                "      justify-content: center;\n" +
                "    }\n" +
                "\n" +
                "    .modal {\n" +
                "      background: white;\n" +
                "      padding: 30px;\n" +
                "      border-radius: 10px;\n" +
                "      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);\n" +
                "      text-align: center;\n" +
                "      width: 300px;\n" +
                "      position: relative;\n" +
                "      font-size: 14px;\n" +
                "    }\n" +
                "\n" +
                "    .modal-header .close-icon {\n" +
                "      color: #D32F2F;\n" +
                "      font-size: 20px;\n" +
                "      position: absolute;\n" +
                "      top: 10px;\n" +
                "      right: 10px;\n" +
                "      cursor: pointer;\n" +
                "    }\n" +
                "\n" +
                "    .modal-title {\n" +
                "      color: #D32F2F;\n" +
                "      font-size: 18px;\n" +
                "      margin-bottom: 20px;\n" +
                "    }\n" +
                "\n" +
                "    .modal-content {\n" +
                "      margin-bottom: 20px;\n" +
                "    }\n" +
                "\n" +
                "    .modal button {\n" +
                "      background-color: #D32F2F;\n" +
                "      color: white;\n" +
                "      border: none;\n" +
                "      padding: 10px 20px;\n" +
                "      border-radius: 5px;\n" +
                "      cursor: pointer;\n" +
                "      font-size: 16px;\n" +
                "      outline: none;\n" +
                "      width: 100%;\n" +
                "      box-sizing: border-box;\n" +
                "    }\n" +
                "\n" +
                "    .modal button:hover {\n" +
                "      background-color: #B71C1C;\n" +
                "    }\n" +
                "\n" +
                "    .modal-header,\n" +
                "    .modal-title,\n" +
                "    .modal-content {\n" +
                "      padding-bottom: 10px;\n" +
                "    }\n" +
                "  </style>\n" +
                "</head>\n" +
                "\n" +
                "<body>\n" +
                "\n" +
                "  <div class=\"modal-background\">\n" +
                "    <div class=\"modal\">\n" +
                "      <!-- Use the close-icon class for the red X icon -->\n" +
                "      <div class='error-circle'>\n" +
                "        <div>X</div>\n" +
                "      </div>\n" +
                "      <div class=\"modal-title\">\n" +
                "        <strong>Link Expired</strong>\n" +
                "      </div>\n" +
                "      <div class=\"modal-content\">\n" +
                "        Your link has expired!\n" +
                "      </div>\n" +
                "      <button onclick=\"closeModal()\">OK</button>\n" +
                "    </div>\n" +
                "  </div>\n" +
                "\n" +
                "  <script>\n" +
                "    // JavaScript function to close the modal and the window\n" +
                "    function closeModal() {\n" +
                "      document.querySelector('.modal-background').style.display = 'none';\n" +
                "      window.close(); // Close the current window\n" +
                "    }\n" +
                "  </script>\n" +
                "\n" +
                "</body>\n" +
                "\n" +
                "</html>\n";
    }

    public RegisterService(final PasswordEncoder passwordEncoder, final UserService userService, final UserServiceImpl userServiceImp, final UserRepo userRepo, final JwtService jwtService, final UserInfoService userInfoService, final EmailSender emailSender) {
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.userServiceImp = userServiceImp;
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.userInfoService = userInfoService;
        this.emailSender = emailSender;
    }
}
