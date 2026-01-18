package canteen.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.Password;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest; // <-- GEÄNDERT: Lädt den vollen Kontext

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


/**
 * AT0310 ACCEPT CHIP CARD REQUEST
 */
@SpringBootTest
class NewCardRequestRepositoryTest {

	@Autowired
	private NewCardRequestRepository newCardRequestRepository;

	@Autowired
	private UserAccountManagement userAccountManagement;

	private UserAccount userPending;
	private UserAccount userProcessed;
	private UserAccount userRejected;
	private NewCardRequest pendingRequest;
	private NewCardRequest processedRequest;
	private final String pendingCode = "PENDING123";
	private final String processedCode = "PROCESSED456";

	@BeforeEach
	void setUp() {
		// 1. Erstellen von Salespoint UserAccounts
		// Wenn die User bereits existieren, verhindert das userAccountManagement.create() eine Exception.
		// Wir verwenden findByUsername, um sicherzustellen, dass sie nur einmal erstellt werden
		Password.UnencryptedPassword pw = Password.UnencryptedPassword.of("password");

		userPending = userAccountManagement.findByUsername("pending@test.de")
			.orElseGet(() -> userAccountManagement.create("pending@test.de", pw, Role.of("USER")));

		userProcessed = userAccountManagement.findByUsername("processed@test.de")
			.orElseGet(() -> userAccountManagement.create("processed@test.de", pw, Role.of("USER")));

		userRejected = userAccountManagement.findByUsername("rejected@test.de")
			.orElseGet(() -> userAccountManagement.create("rejected@test.de", pw, Role.of("USER")));

		// Löschen alter Anfragen und erneutes Speichern für saubere Testausführung
		newCardRequestRepository.deleteAll();

		// 2. Erstellen und Speichern der NewCardRequest Entitäten

		// PENDING Request
		pendingRequest = new NewCardRequest(userPending, pendingCode);
		newCardRequestRepository.save(pendingRequest);

		// PROCESSED Request
		processedRequest = new NewCardRequest(userProcessed, processedCode);
		processedRequest.setStatus(CardRequestStatus.PROCESSED);
		newCardRequestRepository.save(processedRequest);

		// REJECTED Request
		NewCardRequest rejectedRequest = new NewCardRequest(userRejected, "REJECTED789");
		rejectedRequest.setStatus(CardRequestStatus.REJECTED);
		newCardRequestRepository.save(rejectedRequest);
	}

	// --- Test: findByStatus ---

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findByStatus_Pending_ReturnsCorrectList() {
		List<NewCardRequest> pendingList = newCardRequestRepository.findByStatus(CardRequestStatus.PENDING);

		assertNotNull(pendingList);
		assertEquals(1, pendingList.size(), "Es sollte genau ein PENDING Request gefunden werden.");
		assertEquals(pendingRequest.getId(), pendingList.get(0).getId());
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findByStatus_Processed_ReturnsCorrectList() {
		List<NewCardRequest> processedList = newCardRequestRepository.findByStatus(CardRequestStatus.PROCESSED);

		assertNotNull(processedList);
		assertEquals(1, processedList.size(), "Es sollte genau ein PROCESSED Request gefunden werden.");
		assertEquals(processedRequest.getId(), processedList.get(0).getId());
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findByStatus_NoMatch_ReturnsEmptyList() {
		List<NewCardRequest> approvedList = newCardRequestRepository.findByStatus(CardRequestStatus.APPROVED);

		assertNotNull(approvedList);
		assertTrue(approvedList.isEmpty(), "Es sollten keine APPROVED Requests gefunden werden.");
	}

	// --- Test: findByRequestingUserAndStatus ---

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findByRequestingUserAndStatus_PendingUser_ReturnsRequest() {
		Optional<NewCardRequest> foundRequest =
			newCardRequestRepository.findByRequestingUserAndStatus(userPending, CardRequestStatus.PENDING);

		assertTrue(foundRequest.isPresent(), "Request sollte für den PENDING User gefunden werden.");
		assertEquals(pendingRequest.getId(), foundRequest.get().getId());
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findByRequestingUserAndStatus_MismatchStatus_ReturnsEmpty() {
		Optional<NewCardRequest> foundRequest =
			newCardRequestRepository.findByRequestingUserAndStatus(userProcessed, CardRequestStatus.PENDING);

		assertTrue(foundRequest.isEmpty(), "Request sollte bei Status-Mismatch nicht gefunden werden.");
	}

	// --- Test: findById (Basis-Repository-Methode) ---

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findById_ExistingId_ReturnsRequest() {
		Optional<NewCardRequest> foundById = newCardRequestRepository.findById(pendingRequest.getId());

		assertTrue(foundById.isPresent(), "Die Basis-findById Methode sollte den Request finden.");
		assertEquals(pendingRequest.getId(), foundById.get().getId());
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void findById_NonExistingId_ReturnsEmpty() {
		NewCardRequest.NewCardRequestId nonExistingId = NewCardRequest.NewCardRequestId.of(UUID.randomUUID());

		Optional<NewCardRequest> foundById = newCardRequestRepository.findById(nonExistingId);

		assertTrue(foundById.isEmpty(), "Die Basis-findById Methode sollte bei fehlender ID nichts finden.");
	}
}