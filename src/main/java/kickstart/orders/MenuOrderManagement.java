package kickstart.orders;

import kickstart.common.Day;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.orders.OrderRequest.RequestStatus;
import kickstart.user.User;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier; // Import korrigiert
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import kickstart.orders.OrderRequest.RequestStatus;
import java.time.LocalDate;
import java.util.Optional;

import static kickstart.orders.OrderRequest.RequestStatus.APPROVED;
import static kickstart.orders.OrderRequest.RequestStatus.PENDING;
import static kickstart.orders.OrderRequest.RequestStatus.REJECTED;

@Service
@Transactional
public class MenuOrderManagement {

	private final MenuOrderRepository orderRepository;
	private final OrderManagement<MenuOrder> orderManagement;
	private final OrderRequestRepository orderRequestRepository;
	private final CancelOrderRequestRepository cancelOrderRequestRepository;

	public MenuOrderManagement(MenuOrderRepository orderRepository, OrderManagement<MenuOrder> orderManagement,
							   OrderRequestRepository orderRequestRepository,
							   CancelOrderRequestRepository cancelOrderRequestRepository) {
		Assert.notNull(orderRepository, "MenuOrderRepository must not be null!");
		Assert.notNull(orderManagement, "OrderManagement must not be null!");
		Assert.notNull(orderRequestRepository, "OrderRequestRepository must not be null!");
		Assert.notNull(cancelOrderRequestRepository, "CancelOrderRequestRepository must not be null!");

		this.orderRepository = orderRepository;
		this.orderManagement = orderManagement;
		this.orderRequestRepository = orderRequestRepository;
		this.cancelOrderRequestRepository = cancelOrderRequestRepository;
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

	public boolean hasRequested(UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		Assert.notNull(userIdentifier, "UserAccountIdentifier must not be null!");
		Assert.notNull(menuEntry, "MenuEntry must not be null!");

		return Streamable.of(orderRequestRepository.findAll()).stream()
			.anyMatch(request ->
				request.getUser().getUserAccount().getId().equals(userIdentifier) &&
					request.getDish().equals(menuEntry.getDish())&&
					request.getServeDate().equals(menuEntry.getDate())&&
					request.getRequestStatus()== RequestStatus.PENDING);
	}

	public Streamable<OrderRequest> findRequestsByUser(User user){
		Assert.notNull(user, "User must not be null!");

		return Streamable.of(orderRequestRepository.findAll()).filter(request -> request.getUser().equals(user));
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


	public void createRequest(User user, MenuEntry entry){
		Assert.notNull(user, "User must not be null!");
		Assert.notNull(entry, "MenuEntry must not be null!");

		Optional<OrderRequest> existingRequest = orderRequestRepository.findByUserAndServeDate(user, entry.getDate());
		if(existingRequest.isPresent()){
			OrderRequest orderRequest = existingRequest.get();
			orderRequest.setDish(entry.getDish());
			orderRequest.setStatus(PENDING);
			orderRequestRepository.save(orderRequest);
		}
		else {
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
		}
		else {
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