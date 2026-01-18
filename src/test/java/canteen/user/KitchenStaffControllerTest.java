package canteen.user;

import canteen.menu.MenuManagement;
import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;
import canteen.orders.MenuOrderRepository;
import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.time.TimeManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.core.io.Resource;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AT0140 KITCHEN STAFF SHOW ORDERS
 * AT0120 SCAN CARD AND COMPLETE ORDER
 */
class KitchenStaffControllerTest {

	@Mock
	private MenuOrderRepository orderRepository;

	@Mock
	private MenuOrderManagement orderManagement;

	@Mock
	private UserManagement userManagement;

	@Mock
	private UserRepository userRepository;

	@Mock
	private OrderManagement<MenuOrder> salespointOrderManagement;

	@InjectMocks
	private KitchenStaffController controller;

	@Mock
	private MenuManagement menuManagement;

	@Mock
	private BusinessTime businessTime;

	@InjectMocks
	private TimeManagement timeManagement;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		controller = new KitchenStaffController(
			orderManagement,
			userManagement,
			menuManagement
		);

		when(businessTime.getTime()).thenReturn(LocalDateTime.now());
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(orderManagement.getRepository()).thenReturn(orderRepository);
	}

	/**
	 * AT0140 KITCHEN STAFF SHOW ORDERS
	 */
	@Test
	void showOrdersForCurrentWeekAddsCorrectModelAttributes(){
		when(businessTime.getTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 0, 0));
		LocalDate monday = LocalDate.of(2025, 12, 29);
		LocalDate friday = LocalDate.of(2026, 1, 2);

		MenuOrder order = mock(MenuOrder.class);
		Dish dish = mock(Dish.class);

		when(order.getServeDate()).thenReturn(monday);
		when(order.getDish()).thenReturn(dish);
		when(dish.getName()).thenReturn("dish");
		when(orderRepository.findAll()).thenReturn(Streamable.of(order));

		Model model = new ConcurrentModel();
		String view = controller.showOrdersForCurrentWeek(model);

		assertThat(view).isEqualTo("kitchenstaff");
		assertThat(model.getAttribute("orders"))
			.isEqualTo(List.of(new KitchenStaffController.OrderRow(monday, dish.getName(), 1L)));
		assertThat(model.getAttribute("monday")).isEqualTo(monday);
		assertThat(model.getAttribute("friday")).isEqualTo(friday);
	}

	/**
	 * AT0140 KITCHEN STAFF SHOW ORDERS
	 */
	@Test
	void kitchenStaffDashboardReturnsCorrectView() {
		Model model = new ConcurrentModel();
		String view = controller.kitchenStaffDashboard(model);

		assertThat(view).isEqualTo("kitchenstaff");
		assertThat(model.getAttribute("view")).isEqualTo("dashboard");
	}

	/**
	 * AT0140 KITCHEN STAFF SHOW ORDERS
	 */
	@Test
	void searchOrderByCardID_UserNotFound_ReturnsError() {
		String cardID = "NON_EXISTENT_ID";
		String date = LocalDate.now().toString();

		when(userRepository.findByCardID(cardID)).thenReturn(Optional.empty());

		Model model = new ConcurrentModel();
		String view = controller.searchOrderByCardIDOrPin(cardID, null, date, model);

		assertThat(view).isEqualTo("searchorder");
		// Updated error message to match new controller behavior
		assertThat(model.getAttribute("searchError")).isEqualTo("Ungültige CardID oder PIN");
		assertThat(model.getAttribute("searchCardID")).isEqualTo(cardID);
	}

	/**
	 * AT0140 KITCHEN STAFF SHOW ORDERS
	 */
	@Test
	void searchOrderByCardID_InvalidDateFormat_ReturnsError() {
		String cardID = "123456";
		String invalidDate = "NOT_A_DATE";

		Model model = new ConcurrentModel();
		String view = controller.searchOrderByCardIDOrPin(cardID, null, invalidDate, model);

		assertThat(view).isEqualTo("searchorder");
		// Updated assertion to match new error message
		assertThat(model.getAttribute("searchError")).asString().contains("Ungültiges Datum");
	}

	/**
	 * AT0140 KITCHEN STAFF SHOW ORDERS
	 */
	@Test
	void searchOrderByCardID_NullParams_ReturnsViewOnly() {
		Model model = new ConcurrentModel();
		String view = controller.searchOrderByCardIDOrPin(null, null, null, model);

		assertThat(view).isEqualTo("searchorder");
		assertThat(model.getAttribute("searchCardID")).isNull();
		assertThat(model.getAttribute("searchPin")).isNull();
		assertThat(model.getAttribute("searchDate")).isEqualTo(LocalDate.now().toString());
	}


	/**
	 * AT0120 SCAN CARD AND COMPLETE ORDER
	 */
	@Test
	void completeOrder_Success() {
		String orderId = "order-123";
		String cardId = "card-123";
		String date = LocalDate.now().toString();

		when(orderManagement.getOrderManagement()).thenReturn(salespointOrderManagement);

		MenuOrder mockOrder = mock(MenuOrder.class);
		when(mockOrder.isOpen()).thenReturn(true);

		when(salespointOrderManagement.get(any())).thenReturn(Optional.of(mockOrder));

		when(userRepository.findByCardID(cardId)).thenReturn(Optional.empty());

		Model model = new ConcurrentModel();
		String view = controller.completeOrder(orderId, cardId, null, date, model);

		verify(mockOrder).setPaymentMethod(Cash.CASH);

		verify(salespointOrderManagement).payOrder(mockOrder);

		verify(mockOrder).markAsReceived();

		verify(salespointOrderManagement).completeOrder(mockOrder);

		assertThat(model.getAttribute("successMessage")).isEqualTo("Bestellung erfolgreich ausgegeben!");

		assertThat(view).contains("searchorder");
	}

	/**
	 * AT0120 SCAN CARD AND COMPLETE ORDER
	 */
	@Test
	void completeOrder_OrderNotFound_ReturnsError() {
		String orderId = "invalid-id";
		String cardId = "card-123";
		String date = LocalDate.now().toString();

		when(orderManagement.getOrderManagement()).thenReturn(salespointOrderManagement);
		when(salespointOrderManagement.get(any())).thenReturn(Optional.empty());
		User mockUser = mock(User.class);
		UserAccount mockAccount = mock(UserAccount.class);
		when(mockUser.getUserAccount()).thenReturn(mockAccount);
		when(mockAccount.getId()).thenReturn(UserAccount.UserAccountIdentifier.of("test-user-id"));
		when(userRepository.findByCardID(cardId)).thenReturn(Optional.of(mockUser));

		MenuOrder dummyOrder = mock(MenuOrder.class);
		when(dummyOrder.getServeDate()).thenReturn(LocalDate.parse(date));

		when(orderManagement.getRepository()).thenReturn(orderRepository);
		when(orderRepository.findByUserAccountIdentifier(any())).thenReturn(Streamable.of(dummyOrder));

		Model model = new ConcurrentModel();
		String view = controller.completeOrder(orderId, cardId, null, date, model);

		assertThat(model.getAttribute("searchError")).asString().contains("Fehler beim Abschließen");

		verify(salespointOrderManagement, never()).payOrder(any());
		verify(salespointOrderManagement, never()).completeOrder(any());
	}
}