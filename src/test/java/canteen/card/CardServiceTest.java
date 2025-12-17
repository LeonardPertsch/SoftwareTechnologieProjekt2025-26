package canteen.card;

import canteen.user.User;
import canteen.user.UserManagement;
import canteen.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.UserAccount;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

	@Mock
	private NewCardRequestRepository requestRepository;

	@Mock
	private UserManagement userManagement;

	@Mock
	private UserRepository userRepository;

	@Mock
	private UserAccount mockUserAccount;

	@Mock
	private UserAccount mockAdminAccount;

	@InjectMocks
	private CardService cardService;

	private User testUserWithCard;
	private final String ACTIVE_CARD_ID = "1111111111";
	private final String NEW_CARD_ID = "2222222222";

	@BeforeEach
	void setUp() {
		testUserWithCard = new User(mockUserAccount, "Max Mustermann", ACTIVE_CARD_ID);
	}

	@Test
	void startNewCardRequest_SuccessfullyCreatesRequest() {
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(requestRepository.findByRequestingUserAndStatus(mockUserAccount, CardRequestStatus.PENDING))
			.thenReturn(Optional.empty());
		when(userRepository.findByCardID(NEW_CARD_ID)).thenReturn(Optional.empty());

		NewCardRequest newRequest = new NewCardRequest(mockUserAccount, NEW_CARD_ID);
		when(requestRepository.save(any(NewCardRequest.class))).thenReturn(newRequest);

		NewCardRequest createdRequest = cardService.startNewCardRequest(mockUserAccount, NEW_CARD_ID);

		assertNotNull(createdRequest);
		assertEquals(NEW_CARD_ID, createdRequest.getNewCodeIdentifier());
		assertEquals(CardRequestStatus.PENDING, createdRequest.getStatus());
		verify(requestRepository, times(1)).save(any(NewCardRequest.class));
	}

	@Test
	void startNewCardRequest_ThrowsExceptionIfPendingRequestExists() {
		NewCardRequest existingRequest = new NewCardRequest(mockUserAccount, NEW_CARD_ID);
		when(requestRepository.findByRequestingUserAndStatus(mockUserAccount, CardRequestStatus.PENDING))
			.thenReturn(Optional.of(existingRequest));

		assertThrows(IllegalStateException.class,
			() -> cardService.startNewCardRequest(mockUserAccount, NEW_CARD_ID));

		verify(userRepository, never()).findByCardID(any());
		verify(requestRepository, never()).save(any());
	}

	@Test
	void startNewCardRequest_ThrowsExceptionIfNewCodeIsAlreadyActive() {
		User existingUserWithCode = new User(mock(UserAccount.class), "Existing", NEW_CARD_ID);

		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(requestRepository.findByRequestingUserAndStatus(mockUserAccount, CardRequestStatus.PENDING))
			.thenReturn(Optional.empty());
		when(userRepository.findByCardID(NEW_CARD_ID))
			.thenReturn(Optional.of(existingUserWithCode));

		assertThrows(IllegalArgumentException.class,
			() -> cardService.startNewCardRequest(mockUserAccount, NEW_CARD_ID));

		verify(requestRepository, never()).save(any());
	}

	@Test
	void approveAndProcessRequest_SuccessfullyProcessesRequest() {
		Long requestId = 1L;

		NewCardRequest requestToProcess =
			spy(new NewCardRequest(mockUserAccount, NEW_CARD_ID));

		when(requestRepository.findByLongId(requestId))
			.thenReturn(Optional.of(requestToProcess));
		when(userManagement.findUser(mockUserAccount))
			.thenReturn(Optional.of(testUserWithCard));
		when(userManagement.getUserRepository()).thenReturn(userRepository);

		assertEquals(ACTIVE_CARD_ID, testUserWithCard.getCardID());

		cardService.approveAndProcessRequest(requestId, mockAdminAccount);

		assertEquals(NEW_CARD_ID, testUserWithCard.getCardID());
		verify(userRepository, times(1)).save(testUserWithCard);

		verify(requestToProcess, times(1))
			.setStatus(CardRequestStatus.PROCESSED);
		verify(requestRepository, times(1)).save(requestToProcess);
	}

	@Test
	void approveAndProcessRequest_ThrowsExceptionIfRequestNotFound() {
		when(requestRepository.findByLongId(anyLong()))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class,
			() -> cardService.approveAndProcessRequest(99L, mockAdminAccount));
	}

	@Test
	void findActiveCardId_ReturnsActiveCardIdFromDomainUser() {
		when(userManagement.findUser(mockUserAccount))
			.thenReturn(Optional.of(testUserWithCard));

		Optional<String> result =
			cardService.findActiveCardId(mockUserAccount);

		assertTrue(result.isPresent());
		assertEquals(ACTIVE_CARD_ID, result.get());
		verify(userManagement, times(1))
			.findUser(mockUserAccount);
	}

	@Test
	void findActiveCardId_ReturnsEmptyIfUserHasNoCard() {
		User userWithoutCard = new User(mockUserAccount, "Max OhneKarte");

		when(userManagement.findUser(mockUserAccount))
			.thenReturn(Optional.of(userWithoutCard));

		Optional<String> result =
			cardService.findActiveCardId(mockUserAccount);

		assertTrue(result.isEmpty());
		verify(userManagement, times(1))
			.findUser(mockUserAccount);
	}

	@Test
	void generateNewCardId_ReturnsTenDigitString() {
		String newId = cardService.generateNewCardId();

		assertNotNull(newId);
		assertEquals(10, newId.length());
		assertTrue(newId.matches("\\d{10}"));
	}
}
