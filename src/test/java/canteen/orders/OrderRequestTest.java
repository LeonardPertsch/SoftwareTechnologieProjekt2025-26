package canteen.orders;

import canteen.menu.Dish;
import canteen.user.User;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.assertj.core.api.Assertions.within;

/**
 * AT0102 ORDER REQUEST AFTER DEADLINE
 */
class OrderRequestTest {

	private final User mockUser = mock(User.class);
	private final Dish mockDish = mock(Dish.class);
	private final LocalDate serveDate = LocalDate.now().plusDays(5);

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	void defaultConstructorSetsInitialValues() {
		OrderRequest request = new OrderRequest();

		assertThat(request.getId()).isEqualTo(0L);
		assertThat(request.getUser()).isNull();
		assertThat(request.getDish()).isNull();
		assertThat(request.getServeDate()).isNull();
		assertThat(request.getRequestStatus()).isNull();
		assertThat(request.getCreatedDate()).isNull();
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	void parameterizedConstructorSetsFieldsAndInitialStatusCorrectly() {
		OrderRequest request = new OrderRequest(mockUser, mockDish, serveDate);

		assertThat(request.getUser()).isEqualTo(mockUser);
		assertThat(request.getDish()).isEqualTo(mockDish);
		assertThat(request.getServeDate()).isEqualTo(serveDate);

		assertThat(request.getRequestStatus()).isEqualTo(OrderRequestStatus.PENDING);

		assertThat(request.getCreatedDate()).isNotNull().isCloseTo(LocalDateTime.now(), within(5, java.time.temporal.ChronoUnit.SECONDS));
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	void settersAndGettersCoverAllLines() {
		OrderRequest request = new OrderRequest();
		User newUser = mock(User.class);
		Dish newDish = mock(Dish.class);

		request.setStatus(OrderRequestStatus.APPROVED);
		request.setDish(newDish);

		assertThat(request.getRequestStatus()).isEqualTo(OrderRequestStatus.APPROVED);
		assertThat(request.getDish()).isEqualTo(newDish);

		assertThat(request.getUser()).isNull();
		assertThat(request.getServeDate()).isNull();
		assertThat(request.getId()).isEqualTo(0L);
		assertThat(request.getCreatedDate()).isNull();
	}
}