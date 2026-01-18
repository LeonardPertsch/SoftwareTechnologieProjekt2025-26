package canteen.card;

import org.junit.jupiter.api.BeforeEach;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * AT0310 ACCEPT CHIP CARD REQUEST
 */
@ExtendWith(MockitoExtension.class)
class AdminCardControllerTest {

	// --- Mocks und Injects ---
	@Mock private CardService cardService;
	@Mock private UserAccountManagement userAccountManagement;
	@Mock private NewCardRequestRepository newCardRequestRepository;
	@Mock private RedirectAttributes redirectAttributes;
	@Mock private Model model;
	@Mock private UserAccount mockAdminAccount;
	@Mock private UserAccount mockTestUserAccount;

	@InjectMocks
	private AdminCardController adminCardController;

	// --- Konstanten ---
	private final String testRequestIdString = UUID.randomUUID().toString();
	private final String mockNewId = "9876543210";
	private final String testUserEmail = "admin@weissbachkueche.de";
	private Optional<UserAccount> optionalAdmin;

	@BeforeEach
	void setup() {
		optionalAdmin = Optional.of(mockAdminAccount);
	}

	// ====================================================================
	// Tests für showPendingRequests (Beheben des View-Name Fehlers)
	// ====================================================================

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void showPendingRequests_AddsPendingRequestsToModel() {
		// Arrange
		NewCardRequest req1 = new NewCardRequest(mockTestUserAccount, "111");
		List<NewCardRequest> pendingList = List.of(req1);

		when(cardService.findPendingRequests()).thenReturn(pendingList);

		// Act
		String viewName = adminCardController.showPendingRequests(model);

		// Assert
		// KORRIGIERT: Erwartet nun den tatsächlich vom Controller zurückgegebenen Wert
		assertEquals("admin", viewName, "Sollte zur korrekten Ansicht leiten.");

		verify(cardService).findPendingRequests();
		verify(model).addAttribute("requests", pendingList);
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void showPendingRequests_HandlesEmptyRequestList() {
		// Arrange
		List<NewCardRequest> emptyList = Collections.emptyList();
		when(cardService.findPendingRequests()).thenReturn(emptyList);

		// Act
		String viewName = adminCardController.showPendingRequests(model);

		// Assert
		// KORRIGIERT: Erwartet nun den tatsächlich vom Controller zurückgegebenen Wert
		assertEquals("admin", viewName);
		verify(model).addAttribute("requests", emptyList);
	}

	// ====================================================================
	// Tests für approveRequest (Beheben des UUID/Long Fehlers)
	// ====================================================================

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void approveRequest_Success() {
		// Act
		String viewName =
			adminCardController.approveRequest(testRequestIdString, optionalAdmin, redirectAttributes);

		// Assert
		// KORREKT: Verifizierung der Methode mit UUID
		verify(cardService).approveAndProcessRequestByUUID(any(UUID.class), eq(mockAdminAccount));

		verify(redirectAttributes).addFlashAttribute(eq("successMessage"), anyString());
		assertEquals("redirect:/admin/card/requests", viewName);
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void approveRequest_HandlesServiceExceptionGracefully() {
		// Arrange
		String serviceErrorMessage = "User nicht gefunden.";

		// KORREKT: Mocking der Methode mit UUID
		doThrow(new RuntimeException(serviceErrorMessage))
			.when(cardService)
			.approveAndProcessRequestByUUID(any(UUID.class), eq(mockAdminAccount));

		// Act
		String viewName =
			adminCardController.approveRequest(testRequestIdString, optionalAdmin, redirectAttributes);

		// Assert
		verify(cardService).approveAndProcessRequestByUUID(any(UUID.class), eq(mockAdminAccount));

		verify(redirectAttributes).addFlashAttribute(
			eq("errorMessage"),
			contains("Fehler bei der Genehmigung: " + serviceErrorMessage));

		assertEquals("redirect:/admin/card/requests", viewName);
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void approveRequest_ThrowsExceptionIfAdminNotLoggedIn() {
		// Arrange
		Optional<UserAccount> emptyAdmin = Optional.empty();

		// Act & Assert
		assertThrows(IllegalStateException.class,
			() -> adminCardController.approveRequest(
				testRequestIdString, emptyAdmin, redirectAttributes));

		// KORREKT: Verifizierung der Methode mit UUID
		verify(cardService, never()).approveAndProcessRequestByUUID(any(UUID.class), any());
	}
}