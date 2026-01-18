package canteen.orders;

import canteen.menu.MenuManagement;
import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.time.TimeManagement;
import canteen.time.Week;
import canteen.user.User;
import canteen.user.UserManagement;
import jakarta.persistence.EntityTransaction;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.springframework.context.event.EventListener;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static canteen.orders.OrderRequestStatus.APPROVED;
import static canteen.orders.OrderRequestStatus.PENDING;
import static canteen.orders.OrderRequestStatus.REJECTED;

/**
 * Service for managing menu orders, order requests, cancel requests, and subscriptions.
 * Handles creation, approval, and processing of orders and related requests.
 */
@Service
@Transactional
public class MenuOrderManagement {

	private final MenuOrderRepository orderRepository;
	private final OrderManagement<MenuOrder> orderManagement;
	private final OrderRequestRepository orderRequestRepository;
	private final CancelOrderRequestRepository cancelOrderRequestRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final UserManagement userManagement;
	private final MenuManagement menuManagement;

	/**
	 * Constructs a MenuOrderManagement with the required dependencies.
	 *
	 * @param orderRepository repository for menu orders
	 * @param orderManagement SalesPoint order management
	 * @param orderRequestRepository repository for order requests
	 * @param cancelOrderRequestRepository repository for cancel order requests
	 * @param subscriptionRepository repository for subscriptions
	 * @param userManagement user management service
	 * @param menuManagement menu management service
	 */
	public MenuOrderManagement(
		MenuOrderRepository orderRepository,
		OrderManagement<MenuOrder> orderManagement,
		OrderRequestRepository orderRequestRepository,
		CancelOrderRequestRepository cancelOrderRequestRepository,
		SubscriptionRepository subscriptionRepository,
		UserManagement userManagement, MenuManagement menuManagement
	) {
		Assert.notNull(orderRepository, "MenuOrderRepository must not be null!");
		Assert.notNull(orderManagement, "OrderManagement must not be null!");
		Assert.notNull(orderRequestRepository, "OrderRequestRepository must not be null!");
		Assert.notNull(cancelOrderRequestRepository, "CancelOrderRequestRepository must not be null!");
		Assert.notNull(subscriptionRepository, "subscriptionRepository must not be null!");

		this.orderRepository = orderRepository;
		this.orderManagement = orderManagement;
		this.orderRequestRepository = orderRequestRepository;
		this.cancelOrderRequestRepository = cancelOrderRequestRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.userManagement = userManagement;
		this.menuManagement = menuManagement;
	}

	/**
	 * Event listener for menu entry deletion events. Removes all orders and requests for the deleted menu entry.
	 *
	 * @param event published {@link canteen.menu.MenuManagement.EntryDeletedEvent} containing the deleted entry
	 */
	@EventListener
	void on(MenuManagement.EntryDeletedEvent event) {
		MenuEntry entry = event.getEntry();

		// delete orders for this entry
		findBy(entry).forEach(this::delete);
		// delete order requests for this entry
		orderRequestRepository.findAll().forEach(orderRequest -> {
			if(orderRequest.getDish().equals(entry.getDish()) && orderRequest.getServeDate().equals(entry.getDate())){
				orderRequestRepository.delete(orderRequest);
			}
		});

		// delete cancel order requests for this entry
		cancelOrderRequestRepository.findAll().forEach(cancelRequest -> {
			if(
				cancelRequest.getOrderToCancel().getDish().equals(entry.getDish()) &&
				cancelRequest.getOrderToCancel().getServeDate().equals(entry.getDate())
			){
				cancelOrderRequestRepository.delete(cancelRequest);
			}
		});
	}

	/**
	 * Event listener for menu post events. Handles automatic ordering for customers with enabled subscription.
	 *
	 * @param event published {@link canteen.menu.MenuManagement.MenuPostEvent} containing the date of the first week
	 * day for the posted menu
	 */
	@EventListener
	void on(MenuManagement.MenuPostEvent event) {
		if (TimeManagement.inOrderDeadline(event.getWeekStart())) {
			for (Subscription subscription : subscriptionRepository.findAll()) {
				UserAccount account = subscription.getUserAccount();

				automaticOrder(new Week(event.getWeekStart()), account);
			}
		}
	}

	/**
	 * Saves a given {@link MenuOrder} in the repository
	 *
	 * @param order {@link MenuOrder} to be saved
	 * @return the saved {@link MenuOrder}
	 */
	public MenuOrder save(MenuOrder order) {
		Assert.notNull(order, "Order must not be null!");

		UserAccountIdentifier userId = order.getUserAccountIdentifier();
		LocalDate serveDate = order.getServeDate();

		boolean hasOrderForSameDate = findBy(userId).stream()
			.anyMatch(existing ->
				existing.getServeDate().equals(serveDate) &&
				!existing.hasId(order.getId())
			);

		if (hasOrderForSameDate) {
			throw new IllegalArgumentException("Different order with the same date already exists");
		}

		boolean alreadyExists = findBy(userId).stream()
			.anyMatch(existing ->
				existing.getDish().equals(order.getDish()) &&
				existing.getServeDate().equals(order.getServeDate()) && !existing.hasId(order.getId())
			);

		if (alreadyExists) {
			throw new IllegalArgumentException("Different order with the same dish and date already exists");
		}

		orderManagement.save(order);
		return orderRepository.save(order);
	}

	/**
	 * Deletes a given {@link MenuOrder} from the repository
	 *
	 * @param order {@link MenuOrder} to be deleted
	 * @return the deleted {@link MenuOrder}
	 */
	public MenuOrder delete(MenuOrder order) {
		Assert.notNull(order, "Order must not be null!");

		orderManagement.delete(order);
		orderRepository.delete(order);

		return order;
	}

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects for the given {@link MenuOrder}
	 *
	 * @param entry {@link MenuEntry} for which all orders should be found
	 * @return {@link Streamable} of all {@link MenuOrder} objects for the given {@link MenuOrder}
	 */
	public Streamable<MenuOrder> findBy(MenuEntry entry){
		Assert.notNull(entry, "MenuEntry must not be null!");
		return orderRepository.findByServeDate(entry.getDate()).filter(
			menuOrder -> menuOrder.getDish().equals(entry.getDish())
		);
	}

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects for the given {@link UserAccountIdentifier}
	 *
	 * @param accountIdentifier {@link UserAccountIdentifier} of the user for which all orders should be found
	 * @return {@link Streamable} of all {@link MenuOrder} objects for the given {@link UserAccountIdentifier}
	 */
	public Streamable<MenuOrder> findBy(UserAccountIdentifier accountIdentifier) {
		Assert.notNull(accountIdentifier, "UserAccountIdentifier must not be null!");
		return orderRepository.findByUserAccountIdentifier(accountIdentifier);
	}

	/**
	 * Checks if a {@link User} given its {@link UserAccountIdentifier} has ordered a given {@link MenuEntry} and
	 * returns true if this is the case
	 *
	 * @param userIdentifier {@link UserAccountIdentifier} of the user for which is checked if it ordered the entry
	 * @param menuEntry {@link MenuEntry} that is checked for
	 * @return true if an order from the user for the entry exists. Else returns false
	 */
	public boolean hasOrdered(UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		return getOpenOrder(userIdentifier, menuEntry) != null;
	}

	/**
	 * Checks if a {@link User} given its {@link UserAccountIdentifier} has ordered a given {@link Dish} that is served
	 * on a specific date and returns true if this is the case
	 *
	 * @param userIdentifier {@link UserAccountIdentifier} of the user for which is checked if it ordered the dish
	 * @param dish {@link Dish} that is checked for
	 * @param serveDate date on which the dish should be served
	 * @return true if an order from the user for the dish served on the given day exists. Else returns false
	 */
	public boolean hasOrdered(UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate) {
		return getOpenOrder(userIdentifier, dish, serveDate) != null;
	}

	/**
	 * Checks if a {@link User} given its {@link UserAccountIdentifier} has ordered a given {@link MenuEntry} and
	 * returns the {@link MenuOrder} in this case
	 *
	 * @param userIdentifier {@link UserAccountIdentifier} of the user for which is checked if it ordered the entry
	 * @param menuEntry {@link MenuEntry} that is checked for
	 * @return the {@link MenuOrder} if it exists. Else returns {@literal null}
	 */
	public MenuOrder getOpenOrder(UserAccountIdentifier userIdentifier, MenuEntry menuEntry){
		return getOpenOrder(userIdentifier, menuEntry.getDish(), menuEntry.getDate());
	}

	/**
	 * Checks if a {@link User} given its {@link UserAccountIdentifier} has ordered a given {@link Dish} that is served
	 * on a specific date and returns the {@link MenuOrder} in this case
	 *
	 * @param userIdentifier {@link UserAccountIdentifier} of the user for which is checked if it ordered the entry
	 * @param dish {@link Dish} that is checked for
	 * @param serveDate date on which the dish should be served
	 * @return the {@link MenuOrder} if it exists. Else returns {@literal null}
	 */
	public MenuOrder getOpenOrder(UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate){
		Assert.notNull(userIdentifier, "UserIdentifier must not be null!");
		Assert.notNull(dish, "Dish must not be null!");
		Assert.notNull(serveDate, "ServeDate must not be null!");

		return findBy(userIdentifier).filter(order ->
				order.getDish().equals(dish) &&
				order.getServeDate().equals(serveDate) && order.isOpen()
		).stream().findFirst().orElse(null);
	}

	/**
	 * Checks if a user given by its {@link UserAccountIdentifier} has a pending {@link OrderRequest} for a given
	 * {@link MenuEntry}
	 *
	 * @param userIdentifier identifier for user for whom is checked if he has requested the entry
	 * @param menuEntry requested {@link MenuEntry}
	 * @return true if the entry is requested or false if it isn't
	 */
	public boolean hasRequested(UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		Assert.notNull(userIdentifier, "UserAccountIdentifier must not be null!");
		Assert.notNull(menuEntry, "MenuEntry must not be null!");

		return Streamable.of(orderRequestRepository.findAll()).stream()
			.anyMatch(request ->
				request.getUser().getUserAccount().getId().equals(userIdentifier) &&
					request.getDish().equals(menuEntry.getDish())&&
					request.getServeDate().equals(menuEntry.getDate())&&
					request.getRequestStatus()== OrderRequestStatus.PENDING);
	}

	/**
	 * Checks if a user given by its {@link UserAccountIdentifier} has a pending {@link CancelOrderRequest} for a given
	 * {@link MenuEntry}
	 *
	 * @param userIdentifier identifier for user for whom is checked if he has a cancel request for the entry
	 * @param menuEntry {@link MenuEntry} requested for cancelling
	 * @return true if the entry has a cancel request or false if it isn't
	 */
	public boolean hasCancelRequest(UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		Assert.notNull(userIdentifier, "UserAccountIdentifier must not be null!");
		Assert.notNull(menuEntry, "MenuEntry must not be null!");

		return Streamable.of(cancelOrderRequestRepository.findAll()).stream()
			.anyMatch(cancelRequest ->
				cancelRequest.getUser().getUserAccount().getId().equals(userIdentifier) &&
				cancelRequest.getOrderToCancel().getDish().equals(menuEntry.getDish())&&
				cancelRequest.getOrderToCancel().getServeDate().equals(menuEntry.getDate())&&
				cancelRequest.getRequestStatus()== OrderRequestStatus.PENDING);
	}

	/**
	 * @param user {@link User} for whom all requests should be returned
	 * @return {@link Streamable} of all {@link OrderRequest} objects from the given {@link User}
	 */
	public Streamable<OrderRequest> findRequestsByUser(User user){
		Assert.notNull(user, "User must not be null!");

		return Streamable.of(orderRequestRepository.findAll()).filter(
			request -> request.getUser().equals(user)
		);
	}

	/**
	 * @param user {@link User} for whom all cancel requests should be returned
	 * @return {@link Streamable} of all {@link CancelOrderRequest} objects from the given {@link User}
	 */
	public Streamable<CancelOrderRequest> findCancelRequestsByUser(User user){
		Assert.notNull(user, "User must not be null!");

		return Streamable.of(cancelOrderRequestRepository.findAll()).filter(
			request -> request.getUser().equals(user)
		);
	}

	/**
	 * activates the subscription order for the passed {@link UserAccount}.
	 *
	 * @param userAccount {@link UserAccount} for which the subscription should be enabled
	 */
	public void subscribe(UserAccount userAccount){
		if(userManagement.findUser(userAccount).isPresent()) {
			Subscription subscription = subscriptionRepository.findByUserAccount(userAccount)
				.orElse(new Subscription(userAccount, false, true));
			subscription.setActive(true);

			subscriptionRepository.save(subscription);

			for(Week week : menuManagement.getMenuStatuses().keySet()){
				if(menuManagement.getMenuStatuses().get(week).equals(MenuManagement.MenuStatus.POSTED)){
					automaticOrder(week, userAccount);
				}
			}
		}
	}

	/**
	 * sets if the {@link Subscription} only orders vegetarian dishes or not.
	 *
	 * @param userAccount {@link UserAccount} for which the subscription should be changed
	 * @param vegetarian decides if the subscription should only order vegetarian dishes or not.
	 */
	public void vegetarianSubscription(UserAccount userAccount, boolean vegetarian){
		if(userManagement.findUser(userAccount).isPresent()) {
			Subscription subscription = subscriptionRepository.findByUserAccount(userAccount).orElse(null);

			if(subscription == null){
				subscriptionRepository.save(new Subscription(userAccount, vegetarian, false));
			}else{
				subscription.setVegetarian(vegetarian);
				subscriptionRepository.save(subscription);
			}
		}
	}

	/**
	 * Automatically orders the first entry for each day of the given {@link Week} for the given {@link User} if there
	 * is an entry and no order for that day.
	 * Only works if the User has an active subscription.
	 * If the subscription is vegetarian only vegetarian dishes get ordered.
	 *
	 * @param week {@link Week} for which the automatic orders should be created
	 * @param account {@link UserAccount} for which the automatic orders should be created
	 */
	private void automaticOrder(Week week, UserAccount account){
		var subscription = subscriptionRepository.findByUserAccount(account);

		if(subscription.isEmpty() || !subscription.get().isActive()){
			return;
		}

		boolean vegetarianOnly = subscription.get().isVegetarian();

		for(int i = 0; i < 5; i++){
			LocalDate date = week.getDate().plusDays(i);

			if(!TimeManagement.inOrderDeadline(date)){
				continue;
			}

			List<MenuEntry> entries = menuManagement.entryList(new Day(date));

			if(!entries.isEmpty() && orderRepository.findByUserAccountIdentifier(account.getId()).stream().noneMatch(
				order -> order.getServeDate().equals(date))){
				entries.stream().filter(
					e ->
						!vegetarianOnly || (e.getDish().isVegan() || e.getDish().isVegetarian())
				).findFirst().ifPresent(entry -> save(new MenuOrder(account, entry)));
			}
		}
	}

	/**
	 * deactivates the subscription order for the passed {@link UserAccount}.
	 *
	 * @param userAccount {@link UserAccount} for which the subscription should be disabled
	 */
	public void unsubscribe(UserAccount userAccount){
		var subscription = subscriptionRepository.findByUserAccount(userAccount);

		subscription.ifPresent(sub -> {
			sub.setActive(false);
			subscriptionRepository.save(sub);
		});
	}

	/**
	 * Returns true if the given {@link UserAccount} has an active subscription.
	 *
	 * @param userAccount {@link UserAccount} for which should be checked if a subscription exists.
	 * @return true if the given {@link UserAccount} has an active subscription. Else returns false.
	 */
	public boolean isSubscribed(UserAccount userAccount){
		var subscription = subscriptionRepository.findByUserAccount(userAccount);

		return subscription.map(Subscription::isActive).orElse(false);
	}

	/**
	 * Creates a {@link OrderRequest} from a {@link User} for a {@link MenuEntry}
	 *
	 * @param user {@link User} that requested the order
	 * @param entry {@link MenuEntry} that the user wants to order
	 */
	public void createRequest(User user, MenuEntry entry){
		Assert.notNull(user, "User must not be null!");
		Assert.notNull(entry, "MenuEntry must not be null!");

		if(entry.getDate().isBefore(TimeManagement.getCurrentDate())){
			throw new IllegalArgumentException("entry serve date must not be before current date!");
		}

		Optional<OrderRequest> existingRequest = orderRequestRepository.findByUserAndServeDate(user, entry.getDate());
		if(existingRequest.isPresent()){
			OrderRequest orderRequest = existingRequest.get();
			orderRequest.setDish(entry.getDish());
			orderRequest.setStatus(PENDING);
			orderRequestRepository.save(orderRequest);
		} else {
			OrderRequest request = new OrderRequest(user, entry.getDish(), entry.getDate());
			orderRequestRepository.save(request);
		}
	}

	/**
	 * Approve a pending {@link OrderRequest} given by its id
	 *
	 * @param requestId id of the {@link OrderRequest}
	 */
	public void approveRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		OrderRequest request = orderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No request found with id: " + requestId));

		if(request.getRequestStatus() != PENDING){
			return;
		}

		User user = request.getUser();
		UserAccount userAccount = user.getUserAccount();

		var sameDateOrder = findBy(userAccount.getId()).filter(ord ->
			ord.getServeDate().equals(request.getServeDate()) &&
			ord.isOpen()
		).stream().findFirst().orElse(null);

		if(sameDateOrder != null){
			delete(sameDateOrder);
		}

		Day day = new Day(request.getServeDate());
		MenuEntry tempEntry = new MenuEntry(request.getDish(), day);

		MenuOrder newOrder = new MenuOrder(userAccount, tempEntry);

		request.setStatus(APPROVED);
		orderRequestRepository.save(request);
		save(newOrder);
	}

	/**
	 * Reject a pending {@link OrderRequest} given by its id
	 *
	 * @param requestId id of the {@link OrderRequest}
	 */
	public void rejectedRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		OrderRequest request = orderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No request found with id: " + requestId));
		request.setStatus(REJECTED);
		orderRequestRepository.save(request);
	}

	/**
	 * @return all {@link OrderRequest} objects in the pending state
	 */
	public Streamable<OrderRequest> findPendingRequests(){
		return orderRequestRepository.findAllByRequestStatus(PENDING);
	}

	/**
	 * Creates a {@link CancelOrderRequest} from a {@link User} for a {@link MenuOrder}
	 *
	 * @param user {@link User} that requested the order
	 * @param orderToCancel {@link MenuOrder} that the user wants to cancel
	 */
	public void createCancelRequest(User user, MenuOrder orderToCancel){
		Assert.notNull(user, "User must not be null!");
		Assert.notNull(orderToCancel, "Order must not be null!");

		if(orderToCancel.getServeDate().isBefore(TimeManagement.getCurrentDate())){
			throw new IllegalArgumentException("serve date must not be before current date!");
		}

		Optional<CancelOrderRequest> existingRequest =
			cancelOrderRequestRepository.findByUserAndOrderToCancel(user, orderToCancel);

		if(existingRequest.isPresent()){
			CancelOrderRequest cancelRequest = existingRequest.get();
			cancelRequest.setStatus(PENDING);
			cancelOrderRequestRepository.save(cancelRequest);
		} else {
			CancelOrderRequest request = new CancelOrderRequest(user, orderToCancel);
			cancelOrderRequestRepository.save(request);
		}
	}

	/**
	 * Approve a pending {@link CancelOrderRequest} given by its id
	 *
	 * @param requestId id of the {@link CancelOrderRequest}
	 */
	public void approveCancelRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		CancelOrderRequest request = cancelOrderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No cancel request found with id: " + requestId));

		if(request.getRequestStatus() != PENDING){
			return;
		}

		request.setStatus(APPROVED);
		cancelOrderRequestRepository.save(request);
		cancelOrderRequestRepository.delete(request);

		MenuOrder orderToDelete = request.getOrderToCancel();
		delete(orderToDelete);
	}

	/**
	 * Reject a pending {@link CancelOrderRequest} given by its id
	 *
	 * @param requestId id of the {@link CancelOrderRequest}
	 */
	public void rejectCancelRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		CancelOrderRequest request = cancelOrderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No cancel request found with id: " + requestId));

		request.setStatus(REJECTED);
		cancelOrderRequestRepository.save(request);
	}

	/**
	 * @return all {@link CancelOrderRequest} objects in the pending state
	 */
	public Streamable<CancelOrderRequest> findPendingCancelRequests(){
		return cancelOrderRequestRepository.findAllByRequestStatus(PENDING);
	}

	/**
	 * Returns the menu order repository.
	 *
	 * @return the order repository
	 */
	public MenuOrderRepository getRepository() {
		return orderRepository;
	}

	/**
	 * Returns the SalesPoint order management.
	 *
	 * @return the order management
	 */
	public OrderManagement<MenuOrder> getOrderManagement() {
		return orderManagement;
	}
}