package kickstart.user.admin;

import kickstart.user.admin.RegistrationLetter.RegistrationCodeRepository;
import kickstart.user.admin.RegistrationLetter.RegistrationCodeService;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {

	private final RegistrationCodeService registrationCodeService;
	private final RegistrationCodeRepository repository;

	public AdminController(RegistrationCodeService service, RegistrationCodeRepository repository) {
		this.registrationCodeService = service;
		this.repository = repository;
	}


	@GetMapping
	public String adminPage(Model model) {
		var codes = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
		model.addAttribute("codes", codes);
		return "admin";
	}


	@PostMapping("/registration-codes")
	public String createCodeAndRedirect() {
		registrationCodeService.generateRegistrationCode();
		return "redirect:/admin";
	}

}
