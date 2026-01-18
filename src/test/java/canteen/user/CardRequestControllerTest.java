package canteen.user;

import canteen.card.CardService;
import canteen.card.NewCardRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CardRequestControllerTest {

	@Mock

	private CardService cardService;
	@Mock

	private UserRepository userRepository;

	@InjectMocks
	private CardRequestController cardRequestController;

	@Test
	void showMyRequestsRedirectsToLoginIfAccountEmpty(){
		assertThat(cardRequestController.showMyRequests(Optional.empty(), null))
			.isEqualTo("redirect:/login");
	}

	@Test
	void showMyRequestsThrowsIfUserNotFound(){
		UserAccount userAccount = mock(UserAccount.class);
		Optional<UserAccount> optionalUserAccount = Optional.of(userAccount);

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.empty());

		assertThatThrownBy(() -> cardRequestController.showMyRequests(optionalUserAccount, null))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("Benutzer nicht gefunden.");
	}

	@Test
	void showMyRequestsAddsCardIdToModelWhenActiveCardPresent(){
		UserAccount userAccount = mock(UserAccount.class);
		Optional<UserAccount> optionalUserAccount = Optional.of(userAccount);
		User user = mock(User.class);
		Model model = mock(Model.class);

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));
		when(cardService.findPendingRequests()).thenReturn(List.of());

		String cardId = "0123456789";
		when(cardService.findActiveCardId(userAccount)).thenReturn(Optional.of(cardId));

		String res = cardRequestController.showMyRequests(optionalUserAccount, model);

		verify(model).addAttribute("hasActiveCard", true);
		verify(model).addAttribute("currentCardId", cardId);

		assertThat(res).isEqualTo("cardRequest");
	}

	@Test
	void showMyRequestsDoesntAddCardIdToModelWhenNoActiveCardPresent(){
		UserAccount userAccount = mock(UserAccount.class);
		Optional<UserAccount> optionalUserAccount = Optional.of(userAccount);
		User user = mock(User.class);
		Model model = mock(Model.class);

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));
		when(cardService.findPendingRequests()).thenReturn(List.of());

		when(cardService.findActiveCardId(userAccount)).thenReturn(Optional.empty());

		String res = cardRequestController.showMyRequests(optionalUserAccount, model);

		verify(model).addAttribute("hasActiveCard", false);
		verify(model, never()).addAttribute(eq("currentCardId"), any());

		assertThat(res).isEqualTo("cardRequest");
	}

	@Test
	void showMyRequestsAddsTrueToModelWhenRequestExists(){
		UserAccount userAccount = mock(UserAccount.class);
		Optional<UserAccount> optionalUserAccount = Optional.of(userAccount);
		User user = mock(User.class);
		Model model = mock(Model.class);

		NewCardRequest newCardRequest = new NewCardRequest(userAccount, "1234567890");

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));

		when(cardService.findPendingRequests()).thenReturn(List.of(newCardRequest));

		String res = cardRequestController.showMyRequests(optionalUserAccount, model);

		verify(model).addAttribute("hasPendingRequest", true);

		assertThat(res).isEqualTo("cardRequest");
	}

	@Test
	void showMyRequestsAddsFalseToModelWhenNoRequestExists(){
		UserAccount userAccount = mock(UserAccount.class);
		Optional<UserAccount> optionalUserAccount = Optional.of(userAccount);
		User user = mock(User.class);
		Model model = mock(Model.class);

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));

		when(cardService.findPendingRequests()).thenReturn(List.of());

		String res = cardRequestController.showMyRequests(optionalUserAccount, model);

		verify(model).addAttribute("hasPendingRequest", false);

		assertThat(res).isEqualTo("cardRequest");
	}
}
