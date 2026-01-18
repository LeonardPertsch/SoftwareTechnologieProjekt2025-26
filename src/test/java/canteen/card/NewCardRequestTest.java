package canteen.card;

import canteen.card.NewCardRequest.NewCardRequestId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.UserAccount;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AT0310 ACCEPT CHIP CARD REQUEST
 */
@ExtendWith(MockitoExtension.class)
class NewCardRequestTest {

	private final String testCardIdentifier = "1234567890";

	@Mock
	private UserAccount mockUserAccount;

	private NewCardRequest request;

	@BeforeEach
	void setUp() {
		// Erstellung einer NewCardRequest Instanz vor jedem Test
		request = new NewCardRequest(mockUserAccount, testCardIdentifier);
	}

	// --- Tests für die NewCardRequest Klasse ---

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void newCardRequest_ConstructorInitializesFieldsCorrectly() {
		assertNotNull(request, "Die Anfrage sollte nicht null sein.");
		assertNotNull(request.getId(), "Die ID sollte generiert werden.");

		// Prüfen der Initialwerte
		assertEquals(mockUserAccount, request.getRequestingUser(),
			"Der anfragende Benutzer sollte korrekt gesetzt sein.");
		assertEquals(testCardIdentifier, request.getNewCodeIdentifier(),
			"Der neue Code-Identifier sollte korrekt gesetzt sein.");
		assertEquals(CardRequestStatus.PENDING, request.getStatus(),
			"Der Initialstatus sollte PENDING sein.");

		// HINWEIS: Die Prüfung von requestedAt ist entfernt, da der Getter fehlt.
		// Fügen Sie den Getter hinzu, um diese Prüfung zu aktivieren!
	}

	/**
	 * kein AT
	 */
	@Test
	void newCardRequest_IsAggregateRoot() {
		assertTrue(request instanceof org.jmolecules.ddd.types.AggregateRoot,
			"NewCardRequest sollte das AggregateRoot Interface implementieren.");
	}

	/**
	 * AT0310 ACCEPT CHIP CARD REQUEST
	 */
	@Test
	void newCardRequest_StatusCanBeUpdated() {
		// Status von PENDING auf PROCESSED ändern
		request.setStatus(CardRequestStatus.PROCESSED);
		assertEquals(CardRequestStatus.PROCESSED, request.getStatus(),
			"Der Status sollte auf PROCESSED aktualisiert werden.");

		// Status auf REJECTED ändern
		request.setStatus(CardRequestStatus.REJECTED);
		assertEquals(CardRequestStatus.REJECTED, request.getStatus(),
			"Der Status sollte auf REJECTED aktualisiert werden.");
	}

	// --- Tests für die NewCardRequestId Klasse ---

	/**
	 * kein AT
	 */
	@Test
	void newCardRequestId_ofMethodCreatesCorrectId() {
		UUID testUuid = UUID.randomUUID();
		NewCardRequestId customId = NewCardRequestId.of(testUuid);

		assertNotNull(customId);
		assertEquals(testUuid, customId.toUUID(), "toUUID sollte die gekapselte UUID zurückgeben.");

		// Verwenden der Factory-Methode zum Erstellen des Vergleichsobjekts
		NewCardRequestId expectedId = NewCardRequestId.of(testUuid);

		assertEquals(expectedId, customId,
			"NewCardRequestId.of sollte eine korrekte ID mit der gegebenen UUID erstellen.");
	}

	/**
	 * kein AT
	 */
	@Test
	void newCardRequestId_equalsAndHashCodeAreCorrect() {
		UUID sharedUuid = UUID.randomUUID();

		NewCardRequestId id1 = NewCardRequestId.of(sharedUuid);
		NewCardRequestId id2 = NewCardRequestId.of(sharedUuid);
		UUID differentUuid = UUID.randomUUID();
		NewCardRequestId id3 = NewCardRequestId.of(differentUuid);

		// 1. Gleichheit bei identischer UUID
		assertEquals(id1, id2, "Zwei Ids mit gleicher UUID sollten gleich sein.");
		assertEquals(id1.hashCode(), id2.hashCode(), "Hashcodes von gleichen Objekten müssen gleich sein.");

		// 2. Ungleichheit bei unterschiedlicher UUID
		assertNotEquals(id1, id3, "Zwei Ids mit unterschiedlicher UUID sollten ungleich sein.");

		// 3. Randfälle
		assertNotEquals(id1, null);
		assertNotEquals(id1, testCardIdentifier);
	}
}