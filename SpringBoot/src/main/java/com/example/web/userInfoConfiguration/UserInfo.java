package com.example.web.userInfoConfiguration;


import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "userinfo")
public class UserInfo {
    @Id
    private UUID id;
    private String firstname;
    private String lastname;
    @Column(unique = true)
    private String email;
    private Date birthdate;
   @Column(unique = true)
    private String phone;
    private String gender;
    private Date registrationdate;
}

