package canteen.orders;

import canteen.menu.MenuEntry;
import canteen.user.User;
import canteen.user.UserManagement;
import canteen.time.TimeManagement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AT0100 ORDER DISH
 * AT0101 CANCEL REQUEST
 * AT0102 ORDER REQUEST AFTER DEADLINE
 * AT0103 CANCEL REQUEST AFTER DEADLINE
 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
 * AT0111 CANCEL SUBSCRIPTION
 */
class OrderControllerTest {

	MenuOrderManagement orderManagement = mock(MenuOrderManagement.class);
	UserManagement userManagement = mock(UserManagement.class);

	private MockedStatic<TimeManagement> mockedTimeManagement;

	OrderController controller = new OrderController(orderManagement, userManagement);

	UserAccount mockUserAccount = mock(UserAccount.class);
	MenuEntry mockMenuEntry = mock(MenuEntry.class);
	UserAccount.UserAccountIdentifier mockAccountId = mock(UserAccount.UserAccountIdentifier.class);

	@BeforeEach
	void setup() {
		mockedTimeManagement = mockStatic(TimeManagement.class);

		when(mockUserAccount.getId()).thenReturn(mockAccountId);
		when(mockMenuEntry.getDate()).thenReturn(LocalDate.now().plusWeeks(1));

		mockedTimeManagement.when(() -> TimeManagement.inOrderDeadline(any(LocalDate.class))).thenReturn(true);
	}

	@AfterEach
	void tearDown() {
		mockedTimeManagement.close();
	}

	/**
	 * AT0100 ORDER DISH
	 */
	@Test
	void orderDishCreatesOrder() {
		var result = controller.orderDish(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).save(any());
	}

	/**
	 * AT0100 ORDER DISH
	 */
	@Test
	void orderDishDoesntCreateOrderAfterDeadline() {
		mockedTimeManagement.when(() -> TimeManagement.inOrderDeadline(any(LocalDate.class))).thenReturn(false);

		var result = controller.orderDish(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).save(any());
	}

	/**
	 * AT0101 CANCEL REQUEST
	 */
	@Test
	void cancelOrderRemovesOrder() {
		when(orderManagement.getOpenOrder(mockAccountId, mockMenuEntry)).thenReturn(mock(MenuOrder.class));

		var result = controller.cancelOrder(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).delete(any());
	}

	/**
	 * AT0101 CANCEL REQUEST
	 */
	@Test
	void cancelOrderDoesntRemoveOrderAfterDeadline() {
		when(orderManagement.getOpenOrder(mockAccountId, mockMenuEntry)).thenReturn(mock(MenuOrder.class));
		mockedTimeManagement.when(() -> TimeManagement.inOrderDeadline(any(LocalDate.class))).thenReturn(false);

		var result = controller.cancelOrder(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).delete(any());
	}

	/**
	 * AT0101 CANCEL REQUEST
	 */
	@Test
	void cancelOrderDoesntRemoveNonExistentOrder() {
		when(orderManagement.getOpenOrder(mockAccountId, mockMenuEntry)).thenReturn(null);

		var result = controller.cancelOrder(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).delete(any());
	}

	/**
	 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
	 * AT0111 CANCEL SUBSCRIPTION
	 */
	@Test
	void subscriptionMethodsCallManagement() {
		var subscribeResult = controller.subscribe(Optional.of(mockUserAccount));
		assertThat(subscribeResult).isEqualTo("redirect:/menu");
		verify(orderManagement).subscribe(mockUserAccount);

		var unsubscribeResult = controller.unsubscribe(Optional.of(mockUserAccount));
		assertThat(unsubscribeResult).isEqualTo("redirect:/menu");
		verify(orderManagement).unsubscribe(mockUserAccount);
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	void requestOrderCreatesRequestAfterDeadline() {
		User mockUser = mock(User.class);
		when(userManagement.findUser(mockUserAccount)).thenReturn(Optional.of(mockUser));
		mockedTimeManagement.when(() -> TimeManagement.inOrderDeadline(any(LocalDate.class))).thenReturn(false);

		var result = controller.requestOrder(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).createRequest(mockUser, mockMenuEntry);
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	void requestOrderDoesNotCreateRequestBeforeDeadline() {
		when(userManagement.findUser(mockUserAccount)).thenReturn(Optional.of(mock(User.class)));

		var result = controller.requestOrder(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).createRequest(any(), any());
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void requestCancelOrderCreatesRequestAfterDeadline() {
		User mockUser = mock(User.class);
		MenuOrder mockOrder = mock(MenuOrder.class);

		when(userManagement.findUser(mockUserAccount)).thenReturn(Optional.of(mockUser));
		when(orderManagement.getOpenOrder(mockAccountId, mockMenuEntry)).thenReturn(mockOrder);
		mockedTimeManagement.when(() -> TimeManagement.inOrderDeadline(any(LocalDate.class))).thenReturn(false);

		var result = controller.requestCancelOrder(mockMenuEntry, Optional.of(mockUserAccount));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).createCancelRequest(mockUser, mockOrder);
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void viewRequestsAddsPendingRequestsToModel() {
		Model model = new ConcurrentModel();

		List<OrderRequest> pendingOrdersList = List.of(mock(OrderRequest.class));
		List<CancelOrderRequest> pendingCancelsList = List.of(mock(CancelOrderRequest.class));

		Streamable<OrderRequest> pendingOrdersStreamable = Streamable.of(pendingOrdersList);
		Streamable<CancelOrderRequest> pendingCancelsStreamable = Streamable.of(pendingCancelsList);

		doReturn(pendingOrdersStreamable).when(orderManagement).findPendingRequests();
		doReturn(pendingCancelsStreamable).when(orderManagement).findPendingCancelRequests();

		var viewName = controller.viewRequests(model);

		assertThat(viewName).isEqualTo("admin");
		assertThat(model.getAttribute("view")).isEqualTo("requests");

		assertThat((Iterable<?>) model.getAttribute("orderRequests")).containsExactlyElementsOf((Iterable) pendingOrdersList);
		assertThat((Iterable<?>) model.getAttribute("cancelRequests")).containsExactlyElementsOf((Iterable) pendingCancelsList);
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void showUserRequestsAddsUserRequestsToModel() {
		Model model = new ConcurrentModel();
		User mockUser = mock(User.class);

		List<OrderRequest> userRequestsList = List.of(mock(OrderRequest.class));
		List<CancelOrderRequest> userCancelRequestsList = List.of(mock(CancelOrderRequest.class));

		when(userManagement.findUser(mockUserAccount)).thenReturn(Optional.of(mockUser));

		Streamable<OrderRequest> userRequestsStreamable = Streamable.of(userRequestsList);
		Streamable<CancelOrderRequest> userCancelRequestsStreamable = Streamable.of(userCancelRequestsList);

		doReturn(userRequestsStreamable).when(orderManagement).findRequestsByUser(mockUser);
		doReturn(userCancelRequestsStreamable).when(orderManagement).findCancelRequestsByUser(mockUser);

		var viewName = controller.showUserRequests(model, Optional.of(mockUserAccount));

		assertThat(viewName).isEqualTo("my-requests");

		assertThat((Iterable<?>) model.getAttribute("requests")).containsExactlyElementsOf((Iterable) userRequestsList);
		assertThat((Iterable<?>) model.getAttribute("cancelRequests")).containsExactlyElementsOf((Iterable) userCancelRequestsList);
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void showUserRequestsHandlesEmptyUserAccount() {
		Model model = new ConcurrentModel();

		var viewName = controller.showUserRequests(model, Optional.empty());

		assertThat(viewName).isEqualTo("redirect:/login");
		verifyNoInteractions(userManagement);
		verifyNoInteractions(orderManagement);
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void showUserRequestsThrowsIfUserNotFound() {
		Model model = new ConcurrentModel();

		when(userManagement.findUser(mockUserAccount)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> controller.showUserRequests(model, Optional.of(mockUserAccount)))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("User not found!");
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void adminActionsRedirectAndCallManagement() {
		Long requestId = 123L;

		var approveRequestResult = controller.approveRequest(requestId);
		assertThat(approveRequestResult).isEqualTo("redirect:/admin/requests");
		verify(orderManagement).approveRequest(requestId);

		var approveCancelResult = controller.approveCancelRequest(requestId);
		assertThat(approveCancelResult).isEqualTo("redirect:/admin/requests");
		verify(orderManagement).approveCancelRequest(requestId);

		var rejectRequestResult = controller.rejectRequest(requestId);
		assertThat(rejectRequestResult).isEqualTo("redirect:/admin/requests");
		verify(orderManagement).rejectedRequest(requestId);

		var rejectCancelResult = controller.rejectCancelRequest(requestId);
		assertThat(rejectCancelResult).isEqualTo("redirect:/admin/requests");
		verify(orderManagement).rejectCancelRequest(requestId);
	}
}