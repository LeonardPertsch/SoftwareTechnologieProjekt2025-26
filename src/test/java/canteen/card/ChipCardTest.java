package canteen.card;

import canteen.card.ChipCard.ChipCardId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.UserAccount;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ChipCardTest {

	private final String TEST_IDENTIFIER = "9876543210";

	@Mock
	private UserAccount mockUserAccount;

	private ChipCard chipCard;

	@BeforeEach
	void setUp() {
		chipCard = new ChipCard(TEST_IDENTIFIER, mockUserAccount);
	}

	@Test
	void chipCard_ConstructorInitializesFieldsCorrectly() {
		assertNotNull(chipCard);
		assertEquals(TEST_IDENTIFIER, chipCard.getCardIdentifier());
		assertEquals(mockUserAccount, chipCard.getUserAccount());
		assertNotNull(chipCard.getId());
	}

	@Test
	void chipCard_IsAggregateRoot() {
		assertTrue(chipCard instanceof org.jmolecules.ddd.types.AggregateRoot);
	}

	@Test
	void chipCardId_ofMethodCreatesCorrectId() {
		UUID testUuid = UUID.randomUUID();
		ChipCardId customId = ChipCardId.of(testUuid);

		assertNotNull(customId);

		ChipCardId expectedId = ChipCardId.of(testUuid);

		assertEquals(expectedId, customId);
	}

	@Test
	void chipCardId_equalsAndHashCodeAreCorrect() {
		UUID sharedUuid = UUID.randomUUID();

		ChipCardId id1 = ChipCardId.of(sharedUuid);
		ChipCardId id2 = ChipCardId.of(sharedUuid);
		UUID differentUuid = UUID.randomUUID();
		ChipCardId id3 = ChipCardId.of(differentUuid);

		assertEquals(id1, id2);
		assertEquals(id1.hashCode(), id2.hashCode());
		assertNotEquals(id1, id3);
		assertNotEquals(id1, null);
		assertNotEquals(id1, TEST_IDENTIFIER);
	}
}
