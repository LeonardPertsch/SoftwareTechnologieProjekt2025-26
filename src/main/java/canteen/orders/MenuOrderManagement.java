package canteen.orders;

import canteen.menu.MenuManagement;
import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.user.User;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier; // Import korrigiert
import org.springframework.context.event.EventListener;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.Optional;

import static canteen.orders.OrderRequest.RequestStatus.APPROVED;
import static canteen.orders.OrderRequest.RequestStatus.PENDING;
import static canteen.orders.OrderRequest.RequestStatus.REJECTED;

@Service
@Transactional
public class MenuOrderManagement {

	private final MenuOrderRepository orderRepository;
	private final OrderManagement<MenuOrder> orderManagement;
	private final OrderRequestRepository orderRequestRepository;
	private final CancelOrderRequestRepository cancelOrderRequestRepository;
	private final SubscriptionRepository subscriptionRepository;

	public MenuOrderManagement(
		MenuOrderRepository orderRepository,
		OrderManagement<MenuOrder> orderManagement,
		OrderRequestRepository orderRequestRepository,
		CancelOrderRequestRepository cancelOrderRequestRepository,
		SubscriptionRepository subscriptionRepository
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
			if(cancelRequest.getOrderToCancel().getDish().equals(entry.getDish()) && cancelRequest.getOrderToCancel().getServeDate().equals(entry.getDate())){
				cancelOrderRequestRepository.delete(cancelRequest);
			}
		});
	}

	/**
	 * Event listener for menu post events. Handles automatic ordering for customers with enabled subscription.
	 *
	 * @param event published {@link canteen.menu.MenuManagement.MenuPostEvent} containing the date of the first week day for the posted menu
	 */
	@EventListener
	void on(MenuManagement.MenuPostEvent event) {
		for(Subscription subscription : subscriptionRepository.findAll()){
			UserAccount account = subscription.getUserAccount();

			for(MenuEntry entry : event.getEntries()){
				if(orderRepository.findByUserAccountIdentifier(account.getId()).filter(
					order -> order.getServeDate().equals(entry.getDate())
				).isEmpty()){
					save(new MenuOrder(account, entry));
				}
			}
		}
	}

	// --- Core CRUD Operations ---

	public MenuOrder save(MenuOrder order) {
		Assert.notNull(order, "Order must not be null!");

		UserAccountIdentifier userId = order.getUserAccountIdentifier();
		LocalDate serveDate = order.getServeDate();

		boolean hasOrderForSameDate = findBy(userId).stream()
			.anyMatch(existing -> existing.getServeDate().equals(serveDate) && !existing.hasId(order.getId()));

		if (hasOrderForSameDate) {
			throw new IllegalArgumentException("Different order with the same date already exists");
		}

		boolean alreadyExists = findBy(userId).stream()
			.anyMatch(existing -> existing.getDish().equals(order.getDish()) && existing.getServeDate().equals(order.getServeDate()) && !existing.hasId(order.getId()));

		if (alreadyExists) {
			throw new IllegalArgumentException("Different order with the same dish and date already exists");
		}

		orderManagement.save(order);
		return orderRepository.save(order);
	}

	public MenuOrder delete(MenuOrder order) {
		Assert.notNull(order, "Order must not be null!");

		orderManagement.delete(order);
		orderRepository.delete(order);

		return order;
	}


	public Streamable<MenuOrder> findBy(MenuEntry entry){
		Assert.notNull(entry, "MenuEntry must not be null!");
		return orderRepository.findByServeDate(entry.getDate()).filter(menuOrder -> menuOrder.getDish().equals(entry.getDish()));
	}

	public Streamable<MenuOrder> findBy(UserAccountIdentifier accountIdentifier) {
		Assert.notNull(accountIdentifier, "UserAccountIdentifier must not be null!");
		return orderRepository.findByUserAccountIdentifier(accountIdentifier);
	}

	public boolean hasOrdered(UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		return getOpenOrder(userIdentifier, menuEntry) != null;
	}

	public boolean hasOrdered(UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate) {
		return getOpenOrder(userIdentifier, dish, serveDate) != null;
	}

	public MenuOrder getOpenOrder(UserAccountIdentifier userIdentifier, MenuEntry menuEntry){
		return getOpenOrder(userIdentifier, menuEntry.getDish(), menuEntry.getDate());
	}

	public MenuOrder getOpenOrder(UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate){
		Assert.notNull(userIdentifier, "UserIdentifier must not be null!");
		Assert.notNull(dish, "Dish must not be null!");
		Assert.notNull(serveDate, "ServeDate must not be null!");

		return findBy(userIdentifier).filter(order -> {
			return order.getDish().equals(dish) && order.getServeDate().equals(serveDate) && order.isOpen();
		}).stream().findFirst().orElse(null);
	}

	/**
	 * activates the subscription order for the passed {@link UserAccount}.
	 *
	 * @param userAccount {@link UserAccount} for which the subscription should be enabled
	 */
	public void subscribe(UserAccount userAccount){
		subscriptionRepository.save(new Subscription(userAccount));
	}

	/**
	 * deactivates the subscription order for the passed {@link UserAccount}.
	 *
	 * @param userAccount {@link UserAccount} for which the subscription should be disabled
	 */
	public void unsubscribe(UserAccount userAccount){
		var subscription = subscriptionRepository.findByUserAccount(userAccount);

		subscription.ifPresent(subscriptionRepository::delete);
	}

	/**
	 * Returns true if the given {@link UserAccount} has an active subscription.
	 *
	 * @param userAccount {@link UserAccount} for which should be checked if a subscription exists.
	 * @return true if the given {@link UserAccount} has an active subscription. Else returns false.
	 */
	public boolean isSubscribed(UserAccount userAccount){
		return subscriptionRepository.findByUserAccount(userAccount).isPresent();
	}

	public void createRequest(User user, MenuEntry entry){
		Assert.notNull(user, "User must not be null!");
		Assert.notNull(entry, "MenuEntry must not be null!");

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

	public void approveRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		OrderRequest request = orderRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("No request found with id: " + requestId));

		if(request.getRequestStatus() != PENDING){
			return;
		}

		User user = request.getUser();
		UserAccount userAccount = user.getUserAccount();

		var sameDateOrder = findBy(userAccount.getId()).filter(ord -> ord.getServeDate().equals(request.getServeDate()) && ord.isOpen()).stream().findFirst().orElse(null);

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

	public void rejectedRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		OrderRequest request = orderRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("No request found with id: " + requestId));
		request.setStatus(REJECTED);
		orderRequestRepository.save(request);
	}

	public Streamable<OrderRequest> findPendingRequests(){
		return orderRequestRepository.findAllByRequestStatus(PENDING);
	}

	public void createCancelRequest(User user, MenuOrder orderToCancel){
		Assert.notNull(user, "User must not be null!");
		Assert.notNull(orderToCancel, "Order must not be null!");

		Optional<CancelOrderRequest> existingRequest = cancelOrderRequestRepository.findByUserAndOrderToCancel(user, orderToCancel);

		if(existingRequest.isPresent()){
			CancelOrderRequest cancelRequest = existingRequest.get();
			cancelRequest.setStatus(PENDING);
			cancelOrderRequestRepository.save(cancelRequest);
		} else {
			CancelOrderRequest request = new CancelOrderRequest(user, orderToCancel);
			cancelOrderRequestRepository.save(request);
		}
	}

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

	public void rejectCancelRequest(Long requestId){
		Assert.notNull(requestId, "RequestId must not be null!");

		CancelOrderRequest request = cancelOrderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No cancel request found with id: " + requestId));

		request.setStatus(REJECTED);
		cancelOrderRequestRepository.save(request);
	}

	public Streamable<CancelOrderRequest> findPendingCancelRequests(){
		return cancelOrderRequestRepository.findAllByRequestStatus(PENDING);
	}

	public MenuOrderRepository getRepository() {
		return orderRepository;
	}

	public OrderManagement<MenuOrder> getOrderManagement() {
		return orderManagement;
	}
}