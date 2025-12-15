package canteen.card;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardControllerTest {

	@Mock
	private CardService cardService;

	@Mock
	private UserAccount mockUserAccount;

	@Mock
	private Model model;

	@Mock
	private RedirectAttributes redirectAttributes;

	@InjectMocks
	private CardController cardController;

	private final String MOCK_CARD_ID = "1234567890";
	private final String GENERATED_NEW_ID = "9999999999";

	@Test
	void cardRequestForm_UserHasActiveCardAndNoPendingRequest() {
		when(cardService.findActiveCardId(mockUserAccount))
			.thenReturn(Optional.of(MOCK_CARD_ID));
		when(cardService.findPendingRequests())
			.thenReturn(Collections.emptyList());

		String viewName =
			cardController.cardRequestForm(Optional.of(mockUserAccount), model);

		// KORRIGIERT: Erwartet nun "cardRequest" statt "card/request"
		assertEquals("cardRequest", viewName);
		verify(model, times(1))
			.addAttribute("currentCardId", MOCK_CARD_ID);
		verify(model, times(1))
			.addAttribute("hasPendingRequest", false);
	}

	@Test
	void cardRequestForm_UserHasNoActiveCard() {
		when(cardService.findActiveCardId(mockUserAccount))
			.thenReturn(Optional.empty());
		when(cardService.findPendingRequests())
			.thenReturn(Collections.emptyList());

		String viewName =
			cardController.cardRequestForm(Optional.of(mockUserAccount), model);

		// KORRIGIERT: Erwartet nun "cardRequest" statt "card/request"
		assertEquals("cardRequest", viewName);
		verify(model, times(1))
			.addAttribute(eq("cardError"), anyString());
		verify(model, never())
			.addAttribute(eq("currentCardId"), anyString());
	}

	@Test
	void cardRequestForm_UserHasPendingRequest() {
		when(cardService.findActiveCardId(mockUserAccount))
			.thenReturn(Optional.of(MOCK_CARD_ID));

		NewCardRequest pendingRequest =
			new NewCardRequest(mockUserAccount, GENERATED_NEW_ID);
		List<NewCardRequest> requests = List.of(pendingRequest);

		when(cardService.findPendingRequests())
			.thenReturn(requests);

		String viewName =
			cardController.cardRequestForm(Optional.of(mockUserAccount), model);

		// KORRIGIERT: Erwartet nun "cardRequest" statt "card/request"
		assertEquals("cardRequest", viewName);
		verify(model, times(1))
			.addAttribute("currentCardId", MOCK_CARD_ID);
		verify(model, times(1))
			.addAttribute("hasPendingRequest", true);
	}

	@Test
	void cardRequestForm_ThrowsExceptionIfUserNotLoggedIn() {
		assertThrows(IllegalStateException.class,
			() -> cardController.cardRequestForm(Optional.empty(), model));
		verifyNoInteractions(cardService);
	}

	@Test
	void processCardRequest_SuccessfullyStartsRequest() {
		when(cardService.generateNewCardId())
			.thenReturn(GENERATED_NEW_ID);
		when(cardService.startNewCardRequest(
			eq(mockUserAccount), eq(GENERATED_NEW_ID)))
			.thenReturn(mock(NewCardRequest.class));

		String viewName =
			cardController.processCardRequest(
				Optional.of(mockUserAccount), redirectAttributes);

		assertEquals("redirect:/card/request", viewName);
		verify(cardService, times(1)).generateNewCardId();
		verify(cardService, times(1))
			.startNewCardRequest(mockUserAccount, GENERATED_NEW_ID);
		verify(redirectAttributes, times(1))
			.addFlashAttribute(
				eq("successMessage"), contains(GENERATED_NEW_ID));
	}

	@Test
	void processCardRequest_HandlesIllegalStateExceptionFromService() {
		String exceptionMessage =
			"Sie haben bereits eine offene Kartenanfrage.";

		when(cardService.generateNewCardId())
			.thenReturn(GENERATED_NEW_ID);
		doThrow(new IllegalStateException(exceptionMessage))
			.when(cardService)
			.startNewCardRequest(mockUserAccount, GENERATED_NEW_ID);

		String viewName =
			cardController.processCardRequest(
				Optional.of(mockUserAccount), redirectAttributes);

		assertEquals("redirect:/card/request", viewName);
		verify(redirectAttributes, times(1))
			.addFlashAttribute(
				eq("errorMessage"), eq(exceptionMessage));
	}

	@Test
	void processCardRequest_ThrowsExceptionIfUserNotLoggedIn() {
		assertThrows(IllegalStateException.class,
			() -> cardController.processCardRequest(
				Optional.empty(), redirectAttributes));
		verifyNoInteractions(cardService);
	}
}