package kickstart.orders;

import kickstart.common.Dish;
import kickstart.user.User;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.time.LocalDate;

public class OrderRequestTest {
	@Test
	void newRequestisPending() {
		User user = mock(User.class);
		Dish dish = mock(Dish.class);
		LocalDate localDate = LocalDate.now();
		OrderRequest orderRequest = new OrderRequest(user, dish, localDate);
		assertEquals(OrderRequest.RequestStatus.PENDING, orderRequest.getRequestStatus());

	}
}
