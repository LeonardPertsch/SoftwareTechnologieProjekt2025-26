package canteen.card;

import canteen.user.User;
import canteen.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Wichtig: Damit die Testdaten nach dem Test gelöscht werden
class CardSystemFlowTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountManagement userAccountManagement;

	@Autowired
	private UserRepository userRepository;

	private static final String TEST_USER_EMAIL = "kalle@test.de";

	@BeforeEach
	void setUp() {
		// Sicherstellen, dass der User in der DB existiert,
		// da der Controller ihn dort vermutlich sucht
		if (userAccountManagement.findByUsername(TEST_USER_EMAIL).isEmpty()) {
			UserAccount account = userAccountManagement.create(
				TEST_USER_EMAIL,
				Password.UnencryptedPassword.of("123"),
				Role.of("USER")
			);
			// Falls deine App ein eigenes User-Objekt nutzt:
			User user = new User(account, "Kalle Test", "OLD_ID");
			userRepository.save(user);
		}
	}

	@Test
	@WithMockUser(username = TEST_USER_EMAIL) // Username muss exakt übereinstimmen
	void fullRequestWorkflow() throws Exception {
		// Schritt 1: User stellt Antrag
		mockMvc.perform(post("/card/request"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/card/request"));
	}
}