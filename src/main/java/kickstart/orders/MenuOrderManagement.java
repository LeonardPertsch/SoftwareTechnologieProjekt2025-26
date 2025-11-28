package kickstart.orders;

import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.user.User;
import kickstart.orders.OrderRequest.RequestStatus;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.time.Interval;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Manages the {@link MenuOrder} objects providing functionality to add, and delete them as well as retrieve them from their repository.
 */
@Service
public class MenuOrderManagement {
	private final MenuOrderRepository orderRepository;
	private final OrderManagement<MenuOrder> orderManagement;
	private final OrderRequestRepository orderRequestRepository;

	/**
	 * Creates a OrderManagement object with a {@link MenuOrderRepository} as parameter.
	 *
	 * @param orderRepository {@link MenuOrderRepository} persistently storing {@link MenuOrder} objects. Must not be {@literal  null}
	 */
	public MenuOrderManagement(MenuOrderRepository orderRepository, OrderManagement<MenuOrder> orderManagement, OrderRequestRepository orderRequestRepository) {
		this.orderRepository = orderRepository;
		this.orderManagement = orderManagement;
		this.orderRequestRepository = orderRequestRepository;
	}

	/**
	 * Returns a {@link Streamable} of {@link MenuOrder} containing all menu orders in the {@link MenuOrderRepository} with the given {@link MenuEntry} as the order.
	 *
	 * @param order {@link MenuEntry} menu entries for which all orders should be returned
	 * @return {@link Streamable} of {@link MenuOrder} containing all matching menu orders
	 */
	public Streamable<MenuOrder> findBy(MenuEntry order){
		return orderRepository.findByServeDate(order.getDate()).filter(menuOrder -> menuOrder.getDish().equals(order.getDish()));
	}

	/**
	 * Returns a {@link Streamable} of {@link MenuOrder} containing all menu orders in the {@link MenuOrderRepository} from the user with the given {@link UserAccount.UserAccountIdentifier}.
	 *
	 * @param accountIdentifier {@link UserAccount.UserAccountIdentifier} of the user for which all orders should be returned
	 * @return {@link Streamable} of {@link MenuOrder} containing all matching menu orders
	 */
	public Streamable<MenuOrder> findBy(UserAccount.UserAccountIdentifier accountIdentifier) {
		return orderRepository.findByUserAccountIdentifier(accountIdentifier);
	}

	/**
	 * Returns true if the given {@link User} has ordered the given {@link MenuEntry}.
	 *
	 * @param userIdentifier {@link UserAccount.UserAccountIdentifier} of user for which is checked if he ordered the menu entry
	 * @param menuEntry {@link MenuEntry} that is checked for
	 * @return true, if the user has ordered the entry. false, if the user hasn't ordered the entry.
	 */
	public boolean hasOrdered(UserAccount.UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		return getOpenOrder(userIdentifier, menuEntry) != null;
	}

	public boolean hasOrdered(UserAccount.UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate) {
		return getOpenOrder(userIdentifier, dish, serveDate) != null;
	}

	public MenuOrder getOpenOrder(UserAccount.UserAccountIdentifier userIdentifier, MenuEntry menuEntry){
		return getOpenOrder(userIdentifier, menuEntry.getDish(), menuEntry.getDate());
	}

	public MenuOrder getOpenOrder(UserAccount.UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate){
		return findBy(userIdentifier).filter(order -> {
			return order.getDish().equals(dish) && order.getServeDate().equals(serveDate) && order.isOpen();
		}).stream().findFirst().orElse(null);
	}

	public void createRequest(User user, Dish dish, LocalDate serveDate){
		//Check if already a Request exist
		Optional<OrderRequest> existingRequest = orderRequestRepository.findByUserAndServeDate(user, serveDate);
		if(existingRequest.isPresent()){
			OrderRequest orderRequest = existingRequest.get();
			orderRequest.setDish(dish);
			orderRequest.setStatus(OrderRequest.RequestStatus.PENDING);
			orderRequestRepository.save(orderRequest);
		}
		else {
			OrderRequest request = new OrderRequest(user, dish, serveDate);
			orderRequestRepository.save(request);
		}
	}

	public void approveRequest(Long requestId){
		// Find the request
		OrderRequest request = orderRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("No request found with id: " + requestId));

		// Already approved or rejected Request
		if(request.getRequestStatus() != RequestStatus.PENDING){
			return;
		}

		User user = request.getUser();
		UserAccount userAccount = user.getUserAccount();

		// Is there any Order from before
		MenuOrder existingOrder = getOpenOrder(userAccount.getId(), request.getDish(), request.getServeDate());

		var sameDateOrder = findBy(userAccount.getId()).filter(order -> order.getServeDate().equals(request.getServeDate()) && order.isOpen()).stream().findFirst().orElse(null);

		if(sameDateOrder != null){
			// original Order gets cancelled
			orderManagement.delete(sameDateOrder);
		}
		// create new order and save (ADMIN)
		kickstart.common.Day day = new kickstart.common.Day(request.getServeDate());
		kickstart.common.MenuEntry tempEntry = new kickstart.common.MenuEntry(request.getDish(), day);

		MenuOrder newOrder = new MenuOrder(userAccount, tempEntry);

		//Approve
		request.setStatus(RequestStatus.APPROVED);
		orderManagement.save(newOrder);
	}

	public void rejectedRequest(Long requestId){
		OrderRequest request = orderRequestRepository.findById(requestId).orElseThrow();
		request.setStatus(RequestStatus.REJECTED);
		orderRequestRepository.save(request);
	}

	public Streamable<OrderRequest> findPendingRequests(){
		return orderRequestRepository.findAllByRequestStatus(RequestStatus.PENDING);
	}

	public MenuOrderRepository getRepository() {
		return orderRepository;
	}

	public OrderManagement<MenuOrder> getOrderManagement() {
		return orderManagement;
	}

	/**
	 * Saves a new {@link MenuOrder}
	 * @throws IllegalArgumentException if there is already an order on the same date
	 *
	 * @param order {@link MenuOrder} to be saved
	 */
	public void save(MenuOrder order) {
		// TODO: maybe remove because redundant
		MenuOrder existing = getOpenOrder(order.getUserAccountIdentifier(), order.getDish(), order.getServeDate());
		if(existing != null && !existing.hasId(order.getId())){
			throw new IllegalArgumentException("Different order with the same dish and date already exists");
		}

		var sameDate = findBy(order.getUserAccountIdentifier())
			.filter(ord -> {return ord.getServeDate().equals(order.getServeDate());})
			.stream().findFirst()
			.orElse(null);
		if(sameDate != null && !sameDate.hasId(order.getId())){
			throw new IllegalArgumentException("Different order with the same date already exists");
		}

		orderManagement.save(order);
	}

	/**
	 * Deletes a given {@link MenuOrder} from the repository
	 *
	 * @param order {@link MenuOrder} to be deleted
	 *
	 * @return {@link MenuOrder} that has been deleted or {@literal null} if the given order couldn't be found
	 */
	public MenuOrder delete(MenuOrder order) {
		if(orderRepository.findById(order.getId()).isPresent()) {
			var ret = orderManagement.delete(order);
			orderRepository.delete(order);
			return ret;
		}
		return null;
	}

//
//	@Override
//	public Optional<MenuOrder> get(Order.OrderIdentifier orderIdentifier) {
//		return orderManagement.get(orderIdentifier);
//	}
//
//	@Override
//	public boolean contains(Order.OrderIdentifier orderIdentifier) {
//		return orderManagement.contains(orderIdentifier);
//	}
//
//	@Override
//	public Streamable<MenuOrder> findBy(OrderStatus orderStatus) {
//		return orderManagement.findBy(orderStatus);
//	}
//
//	@Override
//	public Streamable<MenuOrder> findBy(Interval interval) {
//		return orderManagement.findBy(interval);
//	}
//
//	@Override
//	public Streamable<MenuOrder> findBy(UserAccount userAccount) {
//		return orderManagement.findBy(userAccount);
//	}
//
//	@Override
//	public Streamable<MenuOrder> findBy(UserAccount userAccount, Interval interval) {
//		return orderManagement.findBy(userAccount, interval);
//	}
//
//	@Override
//	public void completeOrder(MenuOrder order) throws OrderCompletionFailure {
//		orderManagement.completeOrder(order);
//	}
//
//	@Override
//	public boolean payOrder(MenuOrder order) {
//		return orderManagement.payOrder(order);
//	}
//
//	@Override
//	public boolean cancelOrder(MenuOrder order, String reason) {
//		return orderManagement.cancelOrder(order, reason);
//	}
//
//	@Override
//	public MenuOrder delete(MenuOrder order) {
//		if(orderRepository.findById(order.getId()).isPresent()) {
//			var ret = orderManagement.delete(order);
//			orderRepository.delete(order);
//			return ret;
//		}
//		return null;
//	}
//
//	@Override
//	public Page<MenuOrder> findAll(Pageable pageable) {
//		return orderManagement.findAll(pageable);
//	}
}
