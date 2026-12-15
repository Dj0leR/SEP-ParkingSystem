package sep.lab.bank.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").authenticated()
                .requestMatchers("/pay/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/css/**", "/img/**", "/static/**").permitAll()
                .anyRequest().permitAll()
            )
            .x509(x509 -> x509
                .subjectPrincipalRegex("CN=(.*?)(?:,|$)")
                .userDetailsService(x509UserDetailsService())
            )
            // Allow anonymous access for the HTTP port (card form)
            .anonymous(anon -> {});

        return http.build();
    }

    /**
     * Any valid client certificate (signed by our CA) is accepted.
     * The CN from the certificate becomes the username.
     */
    @Bean
    public UserDetailsService x509UserDetailsService() {
        return cn -> new User(cn, "", AuthorityUtils.createAuthorityList("ROLE_PSP"));
    }
}
