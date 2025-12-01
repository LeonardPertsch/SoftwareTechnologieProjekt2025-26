package kickstart.orders;

import kickstart.common.Dish;
import kickstart.user.User;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.assertj.core.api.Assertions.within;

class OrderRequestTest {

	private final User mockUser = mock(User.class);
	private final Dish mockDish = mock(Dish.class);
	private final LocalDate SERVE_DATE = LocalDate.now().plusDays(5);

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

	@Test
	void parameterizedConstructorSetsFieldsAndInitialStatusCorrectly() {
		OrderRequest request = new OrderRequest(mockUser, mockDish, SERVE_DATE);

		assertThat(request.getUser()).isEqualTo(mockUser);
		assertThat(request.getDish()).isEqualTo(mockDish);
		assertThat(request.getServeDate()).isEqualTo(SERVE_DATE);

		assertThat(request.getRequestStatus()).isEqualTo(OrderRequest.RequestStatus.PENDING);

		assertThat(request.getCreatedDate()).isNotNull().isCloseTo(LocalDateTime.now(), within(5, java.time.temporal.ChronoUnit.SECONDS));
	}

	@Test
	void settersAndGettersCoverAllLines() {
		OrderRequest request = new OrderRequest();
		User newUser = mock(User.class);
		Dish newDish = mock(Dish.class);

		request.setStatus(OrderRequest.RequestStatus.APPROVED);
		request.setDish(newDish);

		assertThat(request.getRequestStatus()).isEqualTo(OrderRequest.RequestStatus.APPROVED);
		assertThat(request.getDish()).isEqualTo(newDish);

		assertThat(request.getUser()).isNull();
		assertThat(request.getServeDate()).isNull();
		assertThat(request.getId()).isEqualTo(0L);
		assertThat(request.getCreatedDate()).isNull();
	}
}