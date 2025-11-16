package kickstart.user;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Optional;

@Controller
public class UserViewData {
	private final UserRepository userRepository;

	public UserViewData(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping("/UserData")
	String ud(@LoggedIn Optional<UserAccount> account, Model model) {
		if (account.isEmpty()) {
			return "redirect:/login";
		}

		var user = userRepository.findByUserAccount(account.get())
			.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
		model.addAttribute("user", user);

		return "userdata";
	}

}
