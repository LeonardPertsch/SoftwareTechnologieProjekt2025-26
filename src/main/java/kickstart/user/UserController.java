package kickstart.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import kickstart.admin.RegistrationLetter.RegistrationCodeRepository;
import org.springframework.util.Assert;
import org.springframework.ui.Model;
import jakarta.validation.Valid;
import kickstart.customer.RegistrationForm;
import org.springframework.stereotype.Controller;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

	private final UserManagement userManagement;
	private final RegistrationCodeRepository registrationCodeRepository;


	UserController(UserManagement userManagement, RegistrationCodeRepository registrationCodeRepository) {
		Assert.notNull(userManagement,"UserManagement must not be null!");

		this.userManagement = userManagement;
		this.registrationCodeRepository = registrationCodeRepository;
	}

	@PostMapping("/register")
	String registerNew(@ModelAttribute("registrationForm") @Valid RegistrationForm form, Errors result, HttpServletRequest request) {
		if(result.hasErrors()) {
			return "register";
		}

		if(!registrationCodeRepository.existsByCode(form.getCardID())) {
			result.rejectValue("cardID", "register.invalid.cardID");
			return "register";
		}

		userManagement.createUser(form);

		//Automatisches Einloggen nach Registrierung
		try{
			request.login(form.getEmail(), form.getPassword());
			return "redirect:/";
		}
		catch (ServletException exception) {
			result.reject("login.failed", "Automatic login has failed: " + exception.getMessage());
			return "register";
		}


	}

	@GetMapping("/register")
	String register(Model model, RegistrationForm registrationForm) {
		return "register";
	}

}
