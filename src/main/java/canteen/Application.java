/*
 * Copyright 2014-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package canteen;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * The main application class.
 */
@EnableSalespoint
public class Application {

	/**
	 * The main application method
	 * 
	 * @param args application arguments
	 */

	private static final String LOGIN_ROUTE = "/login";

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Configuration
	static class ApplicationWebConfiguration implements WebMvcConfigurer {

		/**
		 * Registers view controllers for direct view mapping without controller logic.
		 * Maps the login route to the login view.
		 *
		 * @param registry the {@link ViewControllerRegistry} to add view controllers to
		 */
		@Override
		public void addViewControllers(ViewControllerRegistry registry) {
			registry.addViewController(LOGIN_ROUTE).setViewName("login");
		}
	}

	@Configuration
	static class WebSecurityConfiguration {


		/**
		 * Configures the security filter chain for the application.
		 * Sets up HTTP security including frame options, CSRF protection, authorization rules,
		 * form login configuration, and logout handling.
		 *
		 * @param http the {@link HttpSecurity} to configure
		 * @return the configured {@link SecurityFilterChain}
		 * @throws Exception if an error occurs during configuration
		 */
		@Bean
		SecurityFilterChain applicationSecurity(HttpSecurity http) throws Exception {

			return http
				.headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
				.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(auth -> auth
					// only for admin (still use @PreAuthorize("hasRole('ADMIN')") for security)
					.requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
					.requestMatchers("/kitchenstaff/", "/kitchenstaff/**").hasRole("KITCHEN_STAFF")
					// public pages
					.requestMatchers(
						"/",
						"/login",
						"/logout",
						"/register",
						"/css/**",
						"/menu/**",
						"/menu",
						"/images/**",
						"/fonts/**",
						"/webjars/**"
					).permitAll()

					// rest for authenticated users
					.anyRequest().authenticated()

				)
				.formLogin(login -> login
					.loginPage(LOGIN_ROUTE)
					.loginProcessingUrl(LOGIN_ROUTE)
					.usernameParameter("email")
					.passwordParameter("password")
				)
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/"))
				.build();
		}

		/**
		 * Defines the role hierarchy for the application.
		 * Establishes that STUDENT, EMPLOYEE, and EXTERNAL roles all inherit from USER role.
		 *
		 * @return the configured {@link RoleHierarchy}
		 */
		@Bean
		public RoleHierarchy roleHierarchy() {
			RoleHierarchyImpl hierarchy = new RoleHierarchyImpl();
			hierarchy.setHierarchy(
			"""
			ROLE_STUDENT > ROLE_USER
			ROLE_EMPLOYEE > ROLE_USER
			ROLE_EXTERNAL > ROLE_USER
			"""
			);
			return hierarchy;
		}

	}
}
