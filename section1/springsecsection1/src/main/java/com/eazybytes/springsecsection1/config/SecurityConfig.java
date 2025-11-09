package com.eazybytes.springsecsection1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {


    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(
                requests -> requests
                        .requestMatchers("/myAccount", "/myBalance", "/myLoans", "/myCards").authenticated()
                        .requestMatchers("/welcome").permitAll()


        );
        http.formLogin(withDefaults());
        http.httpBasic(withDefaults());
        return http.build();
    }



    /**
     * Définit un bean UserDetailsService avec deux utilisateurs en mémoire.
     * user1 : rôle "read"
     * user2 : rôles "read" et "write"
     * Les mots de passe sont stockés en clair (préfixe {noop}).
     */
    @Bean
    UserDetailsService userDetailsService (){
        var user1 = User.withUsername("user1").password("{noop}12345").authorities("read").build();
        var user2 = User.withUsername("user2").password("{noop}12345").authorities("read","write").build();
        return new InMemoryUserDetailsManager(user1, user2);
    }

}
