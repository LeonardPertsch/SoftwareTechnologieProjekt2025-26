package canteen.orders;

import canteen.menu.Dish;
import canteen.user.User;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.salespointframework.core.Currencies.EURO;

@SpringBootTest
@Transactional
@AutoConfigureTestEntityManager
class OrderRequestRepositoryTest {

	@Autowired
	OrderRequestRepository orderRequestRepository;

	@Autowired
	TestEntityManager entityManager;

	@Autowired
	UserAccountManagement userAccountManagement;

	User testUser;
	Dish testDish;
	LocalDate testDate;

	@BeforeEach
	void setUp() {
		// Eindeutiger Username für jeden Testlauf
		String uniqueName = "testuser_" + UUID.randomUUID().toString().substring(0, 8);

		UserAccount userAccount = userAccountManagement.create(
			uniqueName,
			Password.UnencryptedPassword.of("123"),
			org.salespointframework.useraccount.Role.of("USER")
		);

		testUser = new User(userAccount, "Test User", "12345");
		entityManager.persist(testUser);

		testDish = new Dish("Test Dish", "Description", Money.of(10, EURO), new ArrayList<>(), Dish.DishClassification.NOT_VEGETARIAN);
		entityManager.persist(testDish);

		testDate = LocalDate.now().plusDays(5);
		entityManager.flush();
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	@DisplayName("Sollte Request anhand von User und Datum finden")
	void shouldFindRequestByUserAndServeDate() {
		OrderRequest request = new OrderRequest(testUser, testDish, testDate);
		orderRequestRepository.save(request);

		Optional<OrderRequest> result = orderRequestRepository.findByUserAndServeDate(testUser, testDate);

		assertThat(result).isPresent();
		assertThat(result.get().getUser().getUserAccount().getUsername())
			.isEqualTo(testUser.getUserAccount().getUsername());
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	@DisplayName("Sollte leeres Resultat liefern, wenn Datum nicht passt")
	void shouldNotFindRequestIfDateIsDifferent() {
		OrderRequest request = new OrderRequest(testUser, testDish, testDate);
		orderRequestRepository.save(request);

		Optional<OrderRequest> result = orderRequestRepository.findByUserAndServeDate(testUser, testDate.plusDays(1));

		assertThat(result).isEmpty();
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	@DisplayName("Sollte nur Requests mit Status PENDING finden")
	void shouldFindOnlyPendingRequests() {
		OrderRequest req1 = new OrderRequest(testUser, testDish, testDate);
		req1.setStatus(OrderRequestStatus.PENDING);

		OrderRequest req2 = new OrderRequest(testUser, testDish, testDate.plusDays(1));
		req2.setStatus(OrderRequestStatus.APPROVED);

		orderRequestRepository.save(req1);
		orderRequestRepository.save(req2);

		Iterable<OrderRequest> pendingRequests = orderRequestRepository.findAllByRequestStatus(OrderRequestStatus.PENDING);

		assertThat(pendingRequests).anyMatch(r -> r.equals(req1));
		assertThat(pendingRequests).noneMatch(r -> r.equals(req2));
	}
}