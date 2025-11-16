//package kickstart.admin;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//@Configuration
//public class SecurityConfig {
//
//	@Bean
//	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//
//		http
//			.authorizeHttpRequests(auth -> auth
//				// nur für ADMIN (wenn man was secure haben will immernoch @PreAuthorize("hasRole('ADMIN')") adden)
//				.requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
//
//				// Öffentliche Seiten
//				.requestMatchers(
//					"/",
//					"/login",
//					"/logout",
//					"/register",
//					"/css/**",
//					"/menu/**",
//					"/fonts/**",
//					"/webjars/**"
//				).permitAll()
//
//				// Rest für eingeloggte Nutzer
//				.anyRequest().authenticated()
//			)
//			.formLogin(form -> form
//				.loginPage("/login")
//				.defaultSuccessUrl("/", true)
//				.permitAll()
//			)
//			.logout(logout -> logout
//				.logoutUrl("/logout")
//				.invalidateHttpSession(true)
//				.logoutSuccessUrl("/")
//				.permitAll()
//			)
//			.httpBasic(Customizer.withDefaults());
//
//		return http.build();
//	}
//}
