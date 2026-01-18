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
package canteen.welcome;

import canteen.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

/**
 * Controller for handling the welcome/home page of the application.
 */
@Controller
public class WelcomeController {

	/**
	 * Displays the home page and checks if the logged-in user needs to complete their profile.
	 * A user needs profile completion if they only have the USER role without a specific role
	 * (STUDENT, EMPLOYEE, or EXTERNAL).
	 *
	 * @param model {@link Model} storing the current view's data
	 * @param userAccount {@link Optional} containing the {@link UserAccount} of the currently logged-in user
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/")
	String home(Model model, @LoggedIn Optional<UserAccount> userAccount) {
		if (userAccount.isPresent()) {
			var account = userAccount.get();

			boolean needsProfileCompletion = account.hasRole(UserManagement.USER_ROLE) &&
				!account.hasRole(UserManagement.STUDENT) &&
				!account.hasRole(UserManagement.EMPLOYEE) &&
				!account.hasRole(UserManagement.EXTERNAL);

			model.addAttribute("needsProfileCompletion", needsProfileCompletion);
		}
		return "home";
	}
}
