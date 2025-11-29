package kickstart.user.admin.RegistrationLetter;

import kickstart.orders.OrderRequest;
import kickstart.orders.OrderRequestRepository;
import kickstart.user.User;
import kickstart.user.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;

import java.util.List;

/**
 * Controls the program flow of admin-exclusive parts of the system.
 */
@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {

	private final RegistrationCodeService registrationCodeService;
	private final RegistrationCodeRepository repository;
	private final UserRepository userRepository;
	private final OrderRequestRepository orderRequestRepository;

	/**
	 * Creates a new AdminController with a given {@link RegistrationCodeService} and {@link RegistrationCodeRepository}.
	 *
	 * @param service {@link RegistrationCodeService} that provides functionality for managing {@link kickstart.user.admin.RegistrationLetter.RegistrationCode} objects. Must not be {@literal  null}
	 * @param repository {@link RegistrationCodeRepository} that stores {@link kickstart.user.admin.RegistrationLetter.RegistrationCode} objects. Must not be {@literal  null}
	 * @param userRepository {@link UserRepository} that stores {@link User} objects. Must not be {@literal  null}
	 * @param orderRequestRepository {@link OrderRequestRepository} that stores {@link OrderRequest} objects. Must not be {@literal  null}
	 */
	public AdminController(RegistrationCodeService service,
						   RegistrationCodeRepository repository,
						   UserRepository userRepository,
						   OrderRequestRepository orderRequestRepository) {
		if(service == null) throw new NullPointerException("Failed to create AdminController. service must not be null");
		if(repository == null) throw new NullPointerException("Failed to create AdminController. repository must not be null");
		if(userRepository == null) throw new NullPointerException("Failed to create AdminController. userRepository must not be null");
		if(orderRequestRepository == null) throw new NullPointerException("Failed to create AdminController. orderRequestRepository must not be null");

		this.registrationCodeService = service;
		this.repository = repository;
		this.userRepository = userRepository;
		this.orderRequestRepository = orderRequestRepository;
	}

	/**
	 * Shows the admin dashboard with navigation cards.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping
	public String adminDashboard(Model model) {
		model.addAttribute("view", "dashboard");
		return "admin";
	}

	/**
	 * Shows the user management page with all users and registration codes.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/users")
	public String showUsers(Model model) {
		model.addAttribute("view", "users");

		var codes = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
		model.addAttribute("codes", codes);

		var customers = userRepository.findAll();
		model.addAttribute("customers", customers);

		return "admin";
	}

	/**
	 * Adds new registration code to the {@link RegistrationCodeRepository} when the admin creates a new one.
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/registration-codes")
	public String createCodeAndRedirect() {
		registrationCodeService.generateRegistrationCode();
		return "redirect:/admin/users";
	}

}