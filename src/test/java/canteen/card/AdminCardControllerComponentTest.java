package canteen.card;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminCardControllerComponentTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private CardService cardService;

	@Test
	@WithMockUser(roles = "ADMIN")
	void showPendingRequests_StatusOkAndModelPopulated() throws Exception {
		// Arrange
		when(cardService.findPendingRequests()).thenReturn(List.of());

		// Act & Assert
		mockMvc.perform(get("/admin/card/requests"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin"))
			.andExpect(model().attributeExists("requests"));
	}

	@Test
	@WithMockUser(roles = "USER")
	void showPendingRequests_AccessDeniedForUser() throws Exception {
		// Act & Assert
		mockMvc.perform(get("/admin/card/requests"))
			.andExpect(status().isForbidden());
	}
}