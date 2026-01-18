package canteen.orders;

import canteen.menu.MenuManagement;
import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.time.TimeManagement;
import canteen.time.Week;
import canteen.user.User;
import canteen.user.UserManagement;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

/**
 * AT0100 ORDER DISH
 * AT0101 CANCEL REQUEST
 * AT0102 ORDER REQUEST AFTER DEADLINE
 * AT0103 CANCEL REQUEST AFTER DEADLINE
 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
 * AT0111 CANCEL SUBSCRIPTION
 * AT0112 ACTIVATE SUBSCRIPTION
 * AT0113 SUBSCRIPTION AUTOMATIC VEG. ORDER
 */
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
	@Mock
	private UserManagement userManagement;
	@Mock
	private MenuManagement menuManagement;

	@InjectMocks
	private MenuOrderManagement menuOrderManagement;

	@Mock
	private BusinessTime businessTime;

	@InjectMocks
	private TimeManagement timeManagement;

	private UserAccount testAccount;
	private User testUser;
	private MenuOrder testOrder;

	private Dish createDish() {
		return new Dish("x", "y", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(),
			Dish.DishClassification.NOT_VEGETARIAN);
	}

	private MenuOrder createOrder(UserAccount account, int dayIndex) {
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(dayIndex, new Week(TimeManagement.getCurrentDate().plusWeeks(3))));
		return new MenuOrder(account, entry);
	}

	@BeforeEach
	void setUp() {
		when(businessTime.getTime()).thenReturn(LocalDateTime.now());

		testAccount = mock(UserAccount.class);
		when(testAccount.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		testUser = mock(User.class);
		when(testUser.getUserAccount()).thenReturn(testAccount);

		testOrder = createOrder(testAccount, 1);
	}

/**
 * AT0100 ORDER DISH
 */
	@Test
	void addOrderStoresOrderIfNoConflict() {
		MenuOrder order = createOrder(testAccount, 1);
		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.empty());

		menuOrderManagement.save(order);

		verify(orderManagement).save(order);
	}
/**
 * AT0100 ORDER DISH
 */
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

	/**
	 * AT0100 ORDER DISH
	 */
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


	/**
	 * AT0101 CANCEL REQUEST
	 */
	@Test
	void deleteOrderDeletesEntry() {
		menuOrderManagement.delete(testOrder);

		verify(orderManagement).delete(testOrder);
		verify(repo).delete(testOrder);
	}

	/**
	 * AT0101 CANCEL REQUEST
	 */
	@Test
	void deleteOrderDoesntThrowIfNonExistent() {
		MenuOrder nonExistentOrder = createOrder(testAccount, 5);

		menuOrderManagement.delete(nonExistentOrder);

		verify(orderManagement).delete(nonExistentOrder);
		verify(repo).delete(nonExistentOrder);
	}

	/**
	 * AT0100 ORDER DISH
	 */
	@Test
	void hasOrderedReturnsTrueIfMatch() {
		MenuOrder existing = createOrder(testAccount, 1);

		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.of(existing));

		boolean result = menuOrderManagement.hasOrdered(testAccount.getId(), existing.getDish(), existing.getServeDate());

		assertThat(result).isTrue();
	}

	/**
	 * AT0100 ORDER DISH
	 */
	@Test
	void hasOrderedReturnsFalseIfNoMatch() {
		MenuOrder existing = createOrder(testAccount, 1);
		MenuOrder lookup = createOrder(testAccount, 2);

		when(menuOrderManagement.findBy(testAccount.getId())).thenReturn(Streamable.of(existing));

		boolean result = menuOrderManagement.hasOrdered(testAccount.getId(), lookup.getDish(), lookup.getServeDate());

		assertThat(result).isFalse();
	}

	/**
	 * AT0102 ORDER REQUEST AFTER DEADLINE
	 */
	@Test
	void createOrderRequest_shouldThrowException_whenServeDateInThePast() {
		LocalDate date = TimeManagement.getCurrentDate().minusDays(1);
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(date));
		when(orderRequestRepository.findByUserAndServeDate(testUser, date)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> menuOrderManagement.createRequest(testUser, entry))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("must not be before");

		verify(orderRequestRepository, never()).save(any(OrderRequest.class));
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void createCancelRequest_shouldCreateNewRequest_whenNoneExists() {
		when(cancelOrderRequestRepository.findByUserAndOrderToCancel(testUser, testOrder)).thenReturn(Optional.empty());

		menuOrderManagement.createCancelRequest(testUser, testOrder);

		verify(cancelOrderRequestRepository, times(1)).save(any(CancelOrderRequest.class));
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void createCancelRequest_shouldThrowException_whenServeDateInThePast() {
		LocalDate date = TimeManagement.getCurrentDate().minusDays(1);
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(date));
		MenuOrder order = new MenuOrder(testAccount, entry);
		when(cancelOrderRequestRepository.findByUserAndOrderToCancel(testUser, order)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> menuOrderManagement.createCancelRequest(testUser, order))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("must not be before");

		verify(cancelOrderRequestRepository, never()).save(any(CancelOrderRequest.class));
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void createCancelRequest_shouldResetStatusToPending_whenExistingRequestFound() {
		CancelOrderRequest existingRequest = new CancelOrderRequest(testUser, testOrder);
		existingRequest.setStatus(OrderRequestStatus.REJECTED);

		when(cancelOrderRequestRepository.findByUserAndOrderToCancel(testUser, testOrder)).thenReturn(Optional.of(existingRequest));

		menuOrderManagement.createCancelRequest(testUser, testOrder);

		assertThat(existingRequest.getRequestStatus()).isEqualTo(OrderRequestStatus.PENDING);
		verify(cancelOrderRequestRepository, times(1)).save(existingRequest);
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void approveCancelRequest_shouldDeleteRequestAndOrder_whenPending() {
		Long requestId = 1L;
		CancelOrderRequest pendingRequest = new CancelOrderRequest(testUser, testOrder);

		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.of(pendingRequest));

		menuOrderManagement.approveCancelRequest(requestId);

		assertThat(pendingRequest.getRequestStatus()).isEqualTo(OrderRequestStatus.APPROVED);
		verify(cancelOrderRequestRepository, times(1)).save(pendingRequest);

		verify(cancelOrderRequestRepository, times(1)).delete(pendingRequest);

		verify(orderManagement, times(1)).delete(testOrder);
		verify(repo, times(1)).delete(testOrder);
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void approveCancelRequest_shouldThrowException_whenRequestNotFound() {
		Long requestId = 99L;
		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> menuOrderManagement.approveCancelRequest(requestId))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("No cancel request found");

		verify(cancelOrderRequestRepository, never()).delete(any(CancelOrderRequest.class));
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void approveCancelRequest_shouldDoNothing_whenAlreadyApproved() {
		Long requestId = 1L;
		CancelOrderRequest approvedRequest = new CancelOrderRequest(testUser, testOrder);
		approvedRequest.setStatus(OrderRequestStatus.APPROVED);
		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.of(approvedRequest));

		menuOrderManagement.approveCancelRequest(requestId);

		verify(cancelOrderRequestRepository, never()).delete(any(CancelOrderRequest.class));
		verify(orderManagement, never()).delete(any(MenuOrder.class));
		verify(repo, never()).delete(any(MenuOrder.class));

		verify(cancelOrderRequestRepository, never()).save(any(CancelOrderRequest.class));
	}

	/**
	 * AT0103 CANCEL REQUEST AFTER DEADLINE
	 */
	@Test
	void rejectCancelRequest_shouldSetStatusToRejected() {
		Long requestId = 1L;
		CancelOrderRequest pendingRequest = new CancelOrderRequest(testUser, testOrder);
		when(cancelOrderRequestRepository.findById(requestId)).thenReturn(Optional.of(pendingRequest));

		menuOrderManagement.rejectCancelRequest(requestId);

		assertThat(pendingRequest.getRequestStatus()).isEqualTo(OrderRequestStatus.REJECTED);
		verify(cancelOrderRequestRepository, times(1)).save(pendingRequest);
	}

	/**
	 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
	 */
	@Test
	void subscribeSavesSubscription(){
		when(userManagement.findUser(testAccount)).thenReturn(Optional.of(testUser));

		menuOrderManagement.subscribe(testAccount);

		verify(subscriptionRepository, times(1)).save(any(Subscription.class));
	}

	/**
	 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
	 */
	@Test
	void subscribeDoesntSaveSubscriptionForInvalidUser(){
		when(userManagement.findUser(testAccount)).thenReturn(Optional.empty());

		menuOrderManagement.subscribe(testAccount);

		verify(subscriptionRepository, never()).save(any(Subscription.class));
	}

		/**
		 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
		 */
	@Test
	void subscribeOrdersFirstEntries() {
		Week week = new Week(LocalDate.now().plusWeeks(4));

		// create entries on two days
		Dish dish1 = createDish();
		Dish dish2 = createDish();
		MenuEntry entry1 = new MenuEntry(dish1, new Day(1, week));
		MenuEntry entry2 = new MenuEntry(dish2, new Day(1, week));
		MenuEntry entry3 = new MenuEntry(dish1, new Day(2, week));
		MenuEntry entry4 = new MenuEntry(dish2, new Day(2, week));

		ArrayList<MenuEntry> entries1 = new ArrayList<>(Arrays.asList(entry1, entry2));
		ArrayList<MenuEntry> entries2 = new ArrayList<>(Arrays.asList(entry3, entry4));

		when(menuManagement.entryList(new Day(1, week))).thenReturn(entries1);
		when(menuManagement.entryList(new Day(2, week))).thenReturn(entries2);

		HashMap<Week, MenuManagement.MenuStatus> menuStatuses = new HashMap<>();
		menuStatuses.put(week, MenuManagement.MenuStatus.POSTED);
		when(menuManagement.getMenuStatuses()).thenReturn(menuStatuses);

		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.of(new Subscription()));

		when(menuManagement.findEntryByDate(any(), any())).thenReturn(Streamable.of(entry1));

		when(userManagement.findUser(testAccount)).thenReturn(Optional.of(testUser));

		// there are no existing orders so the subscription can create an order for each of the two days
		when(repo.findByUserAccountIdentifier(testAccount.getId())).thenReturn(Streamable.empty());

		when(businessTime.getTime()).thenReturn(LocalDateTime.now());

		menuOrderManagement.subscribe(testAccount);

		ArgumentCaptor<MenuOrder> captor = ArgumentCaptor.forClass(MenuOrder.class);
		verify(repo, times(2)).save(captor.capture());

		assertThat(captor.getAllValues().size()).isEqualTo(2);
		assertThat(captor.getAllValues().get(0).getDish()).isEqualTo(dish1);
		assertThat(captor.getAllValues().get(1).getDish()).isEqualTo(dish1);
	}

	/**
	 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
	 */
	@Test
	void subscribeOrdersOnlyWhenNoOrderPresent() {
		Week week = new Week(LocalDate.now().plusWeeks(4));

		// create entries on two days
		Dish dish1 = createDish();
		Dish dish2 = createDish();
		MenuEntry entry1 = new MenuEntry(dish1, new Day(1, week));
		MenuEntry entry2 = new MenuEntry(dish2, new Day(1, week));
		MenuEntry entry3 = new MenuEntry(dish1, new Day(2, week));
		MenuEntry entry4 = new MenuEntry(dish2, new Day(2, week));

		ArrayList<MenuEntry> entries1 = new ArrayList<>(Arrays.asList(entry1, entry2));
		ArrayList<MenuEntry> entries2 = new ArrayList<>(Arrays.asList(entry3, entry4));

		when(menuManagement.entryList(new Day(1, week))).thenReturn(entries1);
		when(menuManagement.entryList(new Day(2, week))).thenReturn(entries2);

		HashMap<Week, MenuManagement.MenuStatus> menuStatuses = new HashMap<>();
		menuStatuses.put(week, MenuManagement.MenuStatus.POSTED);
		when(menuManagement.getMenuStatuses()).thenReturn(menuStatuses);

		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.of(new Subscription()));

		when(menuManagement.findEntryByDate(any(), any())).thenReturn(Streamable.of(entry1));

		when(userManagement.findUser(testAccount)).thenReturn(Optional.of(testUser));

		// create existing order so on first of the two days so only one new order should be created by the subscription
		MenuOrder order = new MenuOrder(testAccount, entry1);
		when(repo.findByUserAccountIdentifier(testAccount.getId())).thenReturn(Streamable.of(order));

		menuOrderManagement.subscribe(testAccount);

		verify(repo, times(1)).save(any());
	}

	/**
	 * AT0111 CANCEL SUBSCRIPTION
	 */
	@Test
	void unsubscribeDeactivatesSubscription(){
		when(userManagement.findUser(testAccount)).thenReturn(Optional.of(testUser));
		Subscription subscription = new Subscription();
		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.of(subscription));

		menuOrderManagement.unsubscribe(testAccount);

		verify(subscriptionRepository, times(1)).save(subscription);
		assertThat(subscription.isActive()).isFalse();
	}

	/**
	 * AT0111 CANCEL SUBSCRIPTION
	 */
	@Test
	void unsubscribeDoesntSaveWhenNoSubscription(){
		when(userManagement.findUser(testAccount)).thenReturn(Optional.of(testUser));
		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.empty());

		menuOrderManagement.unsubscribe(testAccount);

		verify(subscriptionRepository, never()).save(any(Subscription.class));
	}

	/**
	 * AT0111 CANCEL SUBSCRIPTION
	 */
	@Test
	void unsubscribeDoesntDeleteSubscriptionForInvalidUser(){
		when(userManagement.findUser(testAccount)).thenReturn(Optional.empty());

		menuOrderManagement.unsubscribe(testAccount);

		verify(subscriptionRepository, never()).delete(any(Subscription.class));
	}

	/**
	 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
	 */
	@Test
	void isSubscribedReturnsTrueWhenUserIsSubscribed(){
		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.of(new Subscription(testAccount, false, true)));

		assertThat(menuOrderManagement.isSubscribed(testAccount)).isTrue();
	}

	/**
	 * AT0110 SUBSCRIPTION AUTOMATIC ORDER WHEN NEW MENU
	 */
	@Test
	void isSubscribedReturnsFalseWhenNoSubscription(){
		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.empty());

		assertThat(menuOrderManagement.isSubscribed(testAccount)).isFalse();
	}

	/**
	 * AT0111 CANCEL SUBSCRIPTION
	 */
	@Test
	void isSubscribedReturnsFalseWhenSubscriptionInactive(){
		when(subscriptionRepository.findByUserAccount(testAccount)).thenReturn(Optional.of(new Subscription(testAccount, false, false)));

		assertThat(menuOrderManagement.isSubscribed(testAccount)).isFalse();
	}
}