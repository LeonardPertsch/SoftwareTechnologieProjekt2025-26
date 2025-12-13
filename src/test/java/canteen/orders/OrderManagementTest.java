package canteen.orders;

import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.time.Week;
import canteen.orders.OrderRequest.RequestStatus;
import canteen.user.User;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // FIX: Behebt UnnecessaryStubbing
class OrderManagementTest {

	@Mock
	private MenuOrderRepository repo;
	@Mock
	private OrderManagement<MenuOrder> orderManagement;
	@Mock
	private OrderRequestRepository orderRequestRepository;
	@Mock
	private CancelOrderRequestRepository cancelOrderRequestRepository;
	@Mock
	private SubscriptionRepository subscriptionRepository;

	@InjectMocks
	private MenuOrderManagement menuOrderManagement;

	private UserAccount testAccount;
	private User testUser;
	private MenuOrder testOrder;

	private Dish createDish() {
		return new Dish("x", "y", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), false, false);
	}

	private MenuOrder createOrder(UserAccount account, int dayIndex) {
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(dayIndex, new Week(LocalDate.now())));
		return new MenuOrder(account, entry);
	}

	@BeforeEach
	void setUp() {
		testAccount = mock(UserAccount.class);
		when(testAccount.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		testUser = mock(User.class);
		when(testUser.getUserAccount()).thenReturn(testAccount);

		testOrder = createOrder(testAccount, 1);

	}

	@Test
	void addOrderStoresOrderIfNoConflict() {
		MenuOrder order = createOrder(testAccount, 1);
		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.empty());

		menuOrderManagement.save(order);

		verify(orderManagement).save(order);
	}

	@Test
	void addOrderThrowsIfSameMenuEntryId() {
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder newOrder = new MenuOrder(testAccount, entry);
		MenuOrder existing = new MenuOrder(testAccount, entry);

		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> menuOrderManagement.save(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("already exists");

		verify(orderManagement, never()).save(any());
	}

	@Test
	void addOrderThrowsIfSameServeDate() {
		MenuOrder newOrder = createOrder(testAccount, 1);
		MenuOrder existing = createOrder(testAccount, 1);

		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> menuOrderManagement.save(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("date");

		verify(orderManagement, never()).save(any());
	}

	@Test
	void deleteOrderDeletesEntry() {
		menuOrderManagement.delete(testOrder);

		verify(orderManagement).delete(testOrder);
		verify(repo).delete(testOrder);
	}

	@Test
	void deleteOrderDoesntThrowIfNonExistent() {
		MenuOrder nonExistentOrder = createOrder(testAccount, 5);

		menuOrderManagement.delete(nonExistentOrder);

		verify(orderManagement).delete(nonExistentOrder);
		verify(repo).delete(nonExistentOrder);
	}

	@Test
	void hasOrderedReturnsTrueIfMatch() {
		MenuOrder existing = createOrder(testAccount, 1);

		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.of(existing));

		boolean result = menuOrderManagement.hasOrdered(testAccount.getId(), existing.getDish(), existing.getServeDate());

		assertThat(result).isTrue();
	}

	@Test
	void hasOrderedReturnsFalseIfNoMatch() {
		MenuOrder existing = createOrder(testAccount, 1);
		MenuOrder lookup = createOrder(testAccount, 2);

		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.of(existing));

		boolean result = menuOrderManagement.hasOrdered(testAccount.getId(), lookup.getDish(), lookup.getServeDate());

		assertThat(result).isFalse();
	}

	@Test
	void createCancelRequest_shouldCreateNewRequest_whenNoneExists() {
		when(cancelOrderRequestRepository.findByUserAndOrderToCancel(testUser, testOrder)).thenReturn(Optional.empty());

		menuOrderManagement.createCancelRequest(testUser, testOrder);

		verify(cancelOrderRequestRepository, times(1)).save(any(CancelOrderRequest.class));
	}

	@Test
	void createCancelRequest_shouldResetStatusToPending_whenExistingRequestFound() {
		CancelOrderRequest existingRequest = new CancelOrderRequest(testUser, testOrder);
		existingRequest.setStatus(RequestStatus.REJECTED);

		when(cancelOrderRequestRepository.findByUserAndOrderToCancel(testUser, testOrder)).thenReturn(Optional.of(existingRequest));

		menuOrderManagement.createCancelRequest(testUser, testOrder);

		assertThat(existingRequest.getRequestStatus()).isEqualTo(RequestStatus.PENDING);
		verify(cancelOrderRequestRepository, times(1)).save(existingRequest);
	}

	@Test
	void approveCancelRequest_shouldDeleteRequestAndOrder_whenPending() {
		Long requestId = 1L;
		CancelOrderRequest pendingRequest = new CancelOrderRequest(testUser, testOrder);

		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.of(pendingRequest));

		menuOrderManagement.approveCancelRequest(requestId);

		assertThat(pendingRequest.getRequestStatus()).isEqualTo(RequestStatus.APPROVED);
		verify(cancelOrderRequestRepository, times(1)).save(pendingRequest);

		verify(cancelOrderRequestRepository, times(1)).delete(pendingRequest);

		verify(orderManagement, times(1)).delete(testOrder);
		verify(repo, times(1)).delete(testOrder);
	}

	@Test
	void approveCancelRequest_shouldThrowException_whenRequestNotFound() {
		Long requestId = 99L;
		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> menuOrderManagement.approveCancelRequest(requestId))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("No cancel request found");

		verify(cancelOrderRequestRepository, never()).delete(any(CancelOrderRequest.class));
	}

	@Test
	void approveCancelRequest_shouldDoNothing_whenAlreadyApproved() {
		Long requestId = 1L;
		CancelOrderRequest approvedRequest = new CancelOrderRequest(testUser, testOrder);
		approvedRequest.setStatus(RequestStatus.APPROVED);
		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.of(approvedRequest));

		menuOrderManagement.approveCancelRequest(requestId);

		verify(cancelOrderRequestRepository, never()).delete(any(CancelOrderRequest.class));
		verify(orderManagement, never()).delete(any(MenuOrder.class));
		verify(repo, never()).delete(any(MenuOrder.class));

		verify(cancelOrderRequestRepository, never()).save(any(CancelOrderRequest.class));
	}

	@Test
	void rejectCancelRequest_shouldSetStatusToRejected() {
		Long requestId = 1L;
		CancelOrderRequest pendingRequest = new CancelOrderRequest(testUser, testOrder);
		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.of(pendingRequest));

		menuOrderManagement.rejectCancelRequest(requestId);

		assertThat(pendingRequest.getRequestStatus()).isEqualTo(RequestStatus.REJECTED);
		verify(cancelOrderRequestRepository, times(1)).save(pendingRequest);
	}
}