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

/**
 * AT0300 REQUEST CHIP CARD
 * AT0310 ACCEPT CHIP CARD REQUEST
 */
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
	private final String activeCardId = "1111111111";
	private final String newCardId = "2222222222";

	@BeforeEach
	void setUp() {
		testUserWithCard = new User(mockUserAccount, "Max Mustermann", activeCardId);
	}

	/**
	 * AT0300 REQUEST CHIP CARD
	 */
	@Test
	void startNewCardRequest_SuccessfullyCreatesRequest() {
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(requestRepository.findByRequestingUserAndStatus(mockUserAccount, CardRequestStatus.PENDING))
			.thenReturn(Optional.empty());
		when(userRepository.findByCardID(newCardId)).thenReturn(Optional.empty());

		NewCardRequest newRequest = new NewCardRequest(mockUserAccount, newCardId);
		when(requestRepository.save(any(NewCardRequest.class))).thenReturn(newRequest);

		NewCardRequest createdRequest = cardService.startNewCardRequest(mockUserAccount, newCardId);

		assertNotNull(createdRequest);
		assertEquals(newCardId, createdRequest.getNewCodeIdentifier());
		assertEquals(CardRequestStatus.PENDING, createdRequest.getStatus());
		verify(requestRepository, times(1)).save(any(NewCardRequest.class));
	}

	/**
	 * AT0300 REQUEST CHIP CARD
	 */
	@Test
	void startNewCardRequest_ThrowsExceptionIfPendingRequestExists() {
		NewCardRequest existingRequest = new NewCardRequest(mockUserAccount, newCardId);
		when(requestRepository.findByRequestingUserAndStatus(mockUserAccount, CardRequestStatus.PENDING))
			.thenReturn(Optional.of(existingRequest));

		assertThrows(IllegalStateException.class,
			() -> cardService.startNewCardRequest(mockUserAccount, newCardId));

		verify(userRepository, never()).findByCardID(any());
		verify(requestRepository, never()).save(any());
	}

	/**
	 * AT0300 REQUEST CHIP CARD
	 */
	@Test
	void startNewCardRequest_ThrowsExceptionIfNewCodeIsAlreadyActive() {
		User existingUserWithCode = new User(mock(UserAccount.class), "Existing", newCardId);

		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(requestRepository.findByRequestingUserAndStatus(mockUserAccount, CardRequestStatus.PENDING))
			.thenReturn(Optional.empty());
		when(userRepository.findByCardID(newCardId))
			.thenReturn(Optional.of(existingUserWithCode));

		assertThrows(IllegalArgumentException.class,
			() -> cardService.startNewCardRequest(mockUserAccount, newCardId));

		verify(requestRepository, never()).save(any());
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void approveAndProcessRequest_SuccessfullyProcessesRequest() {
		Long requestId = 1L;

		NewCardRequest requestToProcess =
			spy(new NewCardRequest(mockUserAccount, newCardId));

		when(requestRepository.findByLongId(requestId))
			.thenReturn(Optional.of(requestToProcess));
		when(userManagement.findUser(mockUserAccount))
			.thenReturn(Optional.of(testUserWithCard));
		when(userManagement.getUserRepository()).thenReturn(userRepository);

		assertEquals(activeCardId, testUserWithCard.getCardID());

		cardService.approveAndProcessRequest(requestId, mockAdminAccount);

		assertEquals(newCardId, testUserWithCard.getCardID());
		verify(userRepository, times(1)).save(testUserWithCard);

		verify(requestToProcess, times(1))
			.setStatus(CardRequestStatus.PROCESSED);
		verify(requestRepository, times(1)).save(requestToProcess);
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void approveAndProcessRequest_ThrowsExceptionIfRequestNotFound() {
		when(requestRepository.findByLongId(anyLong()))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class,
			() -> cardService.approveAndProcessRequest(99L, mockAdminAccount));
	}

	/**
	 * AT0300 REQUEST CHIP CARD
	 */
	@Test
	void findActiveCardId_ReturnsActiveCardIdFromDomainUser() {
		when(userManagement.findUser(mockUserAccount))
			.thenReturn(Optional.of(testUserWithCard));

		Optional<String> result =
			cardService.findActiveCardId(mockUserAccount);

		assertTrue(result.isPresent());
		assertEquals(activeCardId, result.get());
		verify(userManagement, times(1))
			.findUser(mockUserAccount);
	}

	/**
	 * AT0300 REQUEST CHIP CARD
	 */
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

	/**
	 * AT0300 REQUEST CHIP CARD
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void generateNewCardId_ReturnsTenDigitString() {
		String newId = cardService.generateNewCardId();

		assertNotNull(newId);
		assertEquals(10, newId.length());
		assertTrue(newId.matches("\\d{10}"));
	}
}