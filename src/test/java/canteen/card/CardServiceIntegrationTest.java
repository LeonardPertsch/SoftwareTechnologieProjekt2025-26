package canteen.card;

import canteen.user.User;
import canteen.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.Password;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CardServiceIntegrationTest {

	@Autowired private CardService cardService;
	@Autowired private UserRepository userRepository;
	@Autowired private UserAccountManagement userAccountManagement;

	@Test
	void startAndApproveRequest_UpdatesUserInDatabase() {
		// 1. Setup: User in DB anlegen
		UserAccount account = userAccountManagement.create("test@integ.de", Password.UnencryptedPassword.of("123"), org.salespointframework.useraccount.Role.of("USER"));
		User user = new User(account, "Test User", "OLD_CARD_123");
		userRepository.save(user);

		// 2. Act: Neue Karte beantragen
		String newCardId = "1122334455";
		NewCardRequest request = cardService.startNewCardRequest(account, newCardId);

		// 3. Act: Admin genehmigt
		cardService.approveAndProcessRequestByUUID(request.getId().toUUID(), account);

		// 4. Assert: Ist die neue ID wirklich in der DB?
		User updatedUser = userRepository.findByCardID(newCardId).orElseThrow();
		assertEquals(account, updatedUser.getUserAccount());
		assertEquals(newCardId, updatedUser.getCardID());
	}
}