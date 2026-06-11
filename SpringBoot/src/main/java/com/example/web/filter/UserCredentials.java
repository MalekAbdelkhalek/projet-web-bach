package com.example.web.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class UserCredentials {
        private String username;
        private String password;
    public UserCredentials() {
        // Default constructor is required for Jackson deserialization
    }
}
