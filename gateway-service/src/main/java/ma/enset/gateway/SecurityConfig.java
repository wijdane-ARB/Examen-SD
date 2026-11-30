package ma.enset.gateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
@Configuration
public class SecurityConfig {
 @Bean SecurityWebFilterChain security(ServerHttpSecurity http) {
  return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
   .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
   .authorizeExchange(a -> a.pathMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll().anyExchange().authenticated())
   .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults())).build();
 }
}
