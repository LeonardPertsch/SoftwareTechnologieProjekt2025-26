package canteen.card;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCardControllerTest {

	@Mock
	private CardService cardService;

	@Mock
	private UserAccountManagement userAccountManagement;

	@Mock
	private NewCardRequestRepository newCardRequestRepository;

	@Mock
	private RedirectAttributes redirectAttributes;

	@Mock
	private Model model;

	@Mock
	private UserAccount mockAdminAccount;

	@Mock
	private UserAccount mockTestUserAccount;

	@InjectMocks
	private AdminCardController adminCardController;

	private final Long TEST_REQUEST_ID = 42L;
	private final String MOCK_NEW_ID = "9876543210";
	private final String TEST_USER_EMAIL = "admin@weissbachkueche.de";

	@Test
	void showPendingRequests_AddsPendingRequestsToModel() {
		NewCardRequest req1 = new NewCardRequest(mockTestUserAccount, "111");
		List<NewCardRequest> pendingList = List.of(req1);

		when(cardService.findPendingRequests()).thenReturn(pendingList);

		String viewName = adminCardController.showPendingRequests(model);

		assertEquals("admin/card/requests", viewName);
		verify(model, times(1)).addAttribute("requests", pendingList);
		verify(cardService, times(1)).findPendingRequests();
	}

	@Test
	void showPendingRequests_HandlesEmptyRequestList() {
		when(cardService.findPendingRequests()).thenReturn(Collections.emptyList());

		String viewName = adminCardController.showPendingRequests(model);

		assertEquals("admin/card/requests", viewName);
		verify(model, times(1)).addAttribute("requests", Collections.emptyList());
	}

	@Test
	void approveRequest_Success() {
		Optional<UserAccount> adminAccount = Optional.of(mockAdminAccount);

		String viewName =
			adminCardController.approveRequest(
				TEST_REQUEST_ID, adminAccount, redirectAttributes);

		verify(cardService, times(1))
			.approveAndProcessRequest(TEST_REQUEST_ID, mockAdminAccount);
		verify(redirectAttributes, times(1))
			.addFlashAttribute(eq("successMessage"), anyString());
		assertEquals("redirect:/admin/card/requests", viewName);
	}

	@Test
	void approveRequest_HandlesServiceExceptionGracefully() {
		Optional<UserAccount> adminAccount = Optional.of(mockAdminAccount);
		String errorMessage =
			"Anfrage konnte nicht verarbeitet werden: User nicht gefunden.";

		doThrow(new RuntimeException(errorMessage))
			.when(cardService)
			.approveAndProcessRequest(TEST_REQUEST_ID, mockAdminAccount);

		String viewName =
			adminCardController.approveRequest(
				TEST_REQUEST_ID, adminAccount, redirectAttributes);

		verify(redirectAttributes, times(1))
			.addFlashAttribute(
				eq("errorMessage"),
				contains("Fehler bei der Genehmigung: " + errorMessage));
		assertEquals("redirect:/admin/card/requests", viewName);
	}

	@Test
	void approveRequest_ThrowsExceptionIfAdminNotLoggedIn() {
		Optional<UserAccount> adminAccount = Optional.empty();

		IllegalStateException exception =
			assertThrows(IllegalStateException.class,
				() -> adminCardController.approveRequest(
					TEST_REQUEST_ID, adminAccount, redirectAttributes));

		assertEquals("Administrator nicht eingeloggt.", exception.getMessage());
		verify(cardService, never())
			.approveAndProcessRequest(anyLong(), any());
	}

	@Test
	void createTestRequest_SuccessfullyCreatesRequest() {
		when(userAccountManagement.findByUsername(TEST_USER_EMAIL))
			.thenReturn(Optional.of(mockTestUserAccount));
		when(cardService.generateNewCardId()).thenReturn(MOCK_NEW_ID);
		when(newCardRequestRepository.save(any(NewCardRequest.class)))
			.thenReturn(mock(NewCardRequest.class));

		String viewName =
			adminCardController.createTestRequest(redirectAttributes);

		verify(cardService, times(1)).generateNewCardId();
		verify(newCardRequestRepository, times(1))
			.save(any(NewCardRequest.class));
		verify(redirectAttributes, times(1))
			.addFlashAttribute(
				eq("successMessage"), contains("erfolgreich erstellt"));
		assertEquals("redirect:/admin/card/requests", viewName);
	}

	@Test
	void createTestRequest_HandlesUserNotFound() {
		when(userAccountManagement.findByUsername(TEST_USER_EMAIL))
			.thenReturn(Optional.empty());

		assertThrows(IllegalStateException.class,
			() -> adminCardController.createTestRequest(redirectAttributes));

		verify(cardService, never()).generateNewCardId();
	}
}
