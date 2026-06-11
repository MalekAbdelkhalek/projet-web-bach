package com.example.web.registerConfiguration;


import com.example.web.roleConfiguration.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

  private String firstname;
  private String lastname;
  private String password;
  private String email;
  private Date birthdate;
  private String phone;
  private String gender;
  private Date registrationdate;
  private Collection<Role> roles = new ArrayList<>();

  private String requestURI="api/register";
}

