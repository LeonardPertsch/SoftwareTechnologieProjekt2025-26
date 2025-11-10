package kickstart.admin;

import kickstart.admin.RegistrationLetter.RegistrationCodeService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private RegistrationCodeService registrationCodeService;

	public AdminController(RegistrationCodeService registrationCodeService) {
		this.registrationCodeService = registrationCodeService;
	}


	@GetMapping
	public String adminPage() {
		return "admin";
	}


	@PostMapping("/registration-codes")
	public String createCodeAndRedirect() {
		registrationCodeService.generateRegistrationCode();
		return "redirect:/admin";
	}

}
