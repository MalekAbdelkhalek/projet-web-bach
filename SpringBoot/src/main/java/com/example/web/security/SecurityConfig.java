package com.example.web.security;

import com.example.web.filter.AuthenticationFilter;
import com.example.web.filter.AuthorizationFiler;
import com.example.web.filter.JwtService;
import com.example.web.tokenConfiguration.TokenRepository;
import com.example.web.userConfiguration.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.http.HttpMethod.*;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    private final JwtService jwtService;
    private  final UserRepo repository;

    private final String jwtSecretKey;

    private final UserDetailsService userDetailsService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final TokenRepository tokenRepository;
    public SecurityConfig(
            JwtService jwtService, UserRepo repository,
            @Value("${application.security.jwt.secret-key}") String jwtSecretKey,
            UserDetailsService userDetailsService,
            BCryptPasswordEncoder bCryptPasswordEncoder,
            TokenRepository tokenRepository
            ) {
        this.jwtSecretKey = jwtSecretKey;
        this.userDetailsService = userDetailsService;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.jwtService = jwtService;
        this.repository = repository;
        this.tokenRepository=tokenRepository;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
                .passwordEncoder(bCryptPasswordEncoder);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        AuthenticationFilter customAuthenticationFilter = new AuthenticationFilter(
                jwtService, repository, jwtSecretKey, authenticationManagerBean()
        );
        customAuthenticationFilter.setFilterProcessesUrl("/api/login");
        http.csrf().disable().cors();
        http.sessionManagement().sessionCreationPolicy(STATELESS);
        http.authorizeRequests().antMatchers("/api/login/**", "/api/token/refresh/**","/api/demo","/api/register","/api/confirm","/api/check/{email}").permitAll();
        http.authorizeRequests().antMatchers(GET, "/api/users/**")
                .hasAnyAuthority("ROLE_USER");
        http.authorizeRequests().antMatchers(GET, "/api/user/**","get/subCatWithAmount/{category}")
                .hasAnyAuthority("ROLE_USER");
        http.authorizeRequests().antMatchers(POST, "/api/user/save/**","/api/add/expense","/api/add/contactMessage")
                .hasAnyAuthority("ROLE_USER");
        http.authorizeRequests().antMatchers(PUT, "/api/user/update/**")
                .hasAnyAuthority("ROLE_USER");
        http.authorizeRequests().anyRequest().authenticated();
        http.addFilter(customAuthenticationFilter);
        http.addFilterBefore(new AuthorizationFiler(jwtSecretKey, tokenRepository), UsernamePasswordAuthenticationFilter.class);
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }
}
