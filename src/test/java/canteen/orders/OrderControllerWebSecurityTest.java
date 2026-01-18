package canteen.orders;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerWebSecurityTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@WithMockUser(roles = "USER")
	void subscribeIsAccessibleForLoggedInUser() throws Exception {
		mockMvc.perform(post("/order/subscribe")
				.with(csrf()))
			.andExpect(status().isBadRequest());
	}

	@Test
	void anonymousUserIsRedirectedToLogin() throws Exception {
		// Ohne Login muss die Security VOR der Controller-Logik greifen.
		mockMvc.perform(post("/order/subscribe")
				.with(csrf()))
			.andExpect(status().is3xxRedirection())
			.andExpect(header().string("Location", containsString("/login")));
	}
}