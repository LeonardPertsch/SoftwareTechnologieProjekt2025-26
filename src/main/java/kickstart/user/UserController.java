package kickstart.user;

import org.springframework.util.Assert;
import org.springframework.ui.Model;
import jakarta.validation.Valid;
import kickstart.customer.RegistrationForm;
import org.springframework.stereotype.Controller;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

	private final UserManagement userManagement;

	UserController(UserManagement userManagement) {
		Assert.notNull(userManagement,"UserManagement must not be null!");

		this.userManagement = userManagement;
	}

	@PostMapping("/register")
	String registerNew(@Valid RegistrationForm form, Errors result) {
		if(result.hasErrors()) {
			return "register";
		}

		userManagement.createUser(form);

		return "redirect:/";
	}

	@GetMapping("/register")
	String register(Model model, RegistrationForm registrationForm) {
		return "register";
	}
}
