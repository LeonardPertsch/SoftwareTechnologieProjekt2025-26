package kickstart.orders;

import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.user.User;
import kickstart.orders.OrderRequest.RequestStatus;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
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
	private final CancelOrderRequestRepository cancelOrderRequestRepository;

	/**
	 * Creates a OrderManagement object with a {@link MenuOrderRepository} as parameter.
	 *
	 * @param orderRepository {@link MenuOrderRepository} persistently storing {@link MenuOrder} objects. Must not be {@literal  null}
	 */
	public MenuOrderManagement(MenuOrderRepository orderRepository, OrderManagement<MenuOrder> orderManagement,
							   OrderRequestRepository orderRequestRepository,
							   CancelOrderRequestRepository cancelOrderRequestRepository) {
		this.orderRepository = orderRepository;
		this.orderManagement = orderManagement;
		this.orderRequestRepository = orderRequestRepository;
		this.cancelOrderRequestRepository = cancelOrderRequestRepository;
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
	 * @param userIdentifier {@link UserAccount.UserAccountIdentifier} of user for which is checked if they ordered the menu entry
	 * @param menuEntry {@link MenuEntry} that is checked for
	 * @return true, if the user has ordered the entry. false, if the user hasn't ordered the entry.
	 */
	public boolean hasOrdered(UserAccount.UserAccountIdentifier userIdentifier, MenuEntry menuEntry) {
		return getOpenOrder(userIdentifier, menuEntry) != null;
	}

	/**
	 * Returns true if the given {@link User} has an order for a specific {@link Dish} that is served on a certain date.
	 *
	 * @param userIdentifier {@link UserAccount.UserAccountIdentifier} of user for which is checked if they ordered the dish
	 * @param dish {@link Dish} that is checked for
	 * @param serveDate {@link LocalDate} on which the ordered dish should be served
	 * @return true, if the user has ordered the dish on the specified date. false, if the user hasn't.
	 */
	public boolean hasOrdered(UserAccount.UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate) {
		return getOpenOrder(userIdentifier, dish, serveDate) != null;
	}

	/**
	 * Returns the {@link MenuOrder} if the given {@link User} has an order for a specific {@link MenuEntry} or {@literal null} if there is no such order.
	 *
	 * @param userIdentifier {@link UserAccount.UserAccountIdentifier} of user for which is checked if they ordered the dish
	 * @param menuEntry {@link MenuEntry} that is checked for
	 * @return the {@link MenuOrder} if it exists or {@literal null if it doesn't}.
	 */
	public MenuOrder getOpenOrder(UserAccount.UserAccountIdentifier userIdentifier, MenuEntry menuEntry){
		return getOpenOrder(userIdentifier, menuEntry.getDish(), menuEntry.getDate());
	}

	/**
	 * Returns the {@link MenuOrder} if the given {@link User} has an order for a specific {@link Dish} that is served on a certain date or {@literal null} if there is no such order.
	 *
	 * @param userIdentifier {@link UserAccount.UserAccountIdentifier} of user for which is checked if they ordered the dish
	 * @param dish {@link Dish} that is checked for
	 * @param serveDate {@link LocalDate} on which the ordered dish should be served
	 * @return the {@link MenuOrder} if it exists or {@literal null if it doesn't}.
	 */
	public MenuOrder getOpenOrder(UserAccount.UserAccountIdentifier userIdentifier, Dish dish, LocalDate serveDate){
		return findBy(userIdentifier).filter(order -> {
			return order.getDish().equals(dish) && order.getServeDate().equals(serveDate) && order.isOpen();
		}).stream().findFirst().orElse(null);
	}

	/**
	 * Creates an {@link OrderRequest} from a {@link User} for a certain {@link MenuEntry} and store it in the {@link OrderRequestRepository}.
	 * The {@link OrderRequest} allows users to order a dish after the deadline passed when an admin approves the request.
	 * If a request for the serve date already exists, the request's {@link Dish} gets updated to the new one and the request gets opened again if it had
	 *
	 * @param user {@link User} that created the request
	 * @param entry {@link MenuEntry} for which the request is created
	 */
	public void createRequest(User user, MenuEntry entry){
		//Check if already a Request exist
		Optional<OrderRequest> existingRequest = orderRequestRepository.findByUserAndServeDate(user, entry.getDate());
		if(existingRequest.isPresent()){
			OrderRequest orderRequest = existingRequest.get();
			orderRequest.setDish(entry.getDish());
			orderRequest.setStatus(OrderRequest.RequestStatus.PENDING);
			orderRequestRepository.save(orderRequest);
		}
		else {
			OrderRequest request = new OrderRequest(user, entry.getDish(), entry.getDate());
			orderRequestRepository.save(request);
		}
	}

	/**
	 * NEU: Creates a {@link CancelOrderRequest} from a {@link User} for a certain {@link MenuOrder} and stores it in the {@link CancelOrderRequestRepository}.
	 *
	 * @param user {@link User} that created the request
	 * @param orderToCancel {@link MenuOrder} that the user wants to cancel
	 */
	public void createCancelRequest(User user, MenuOrder orderToCancel){
		// Check if a request for this specific order already exists
		Optional<CancelOrderRequest> existingRequest = cancelOrderRequestRepository.findByUserAndOrderToCancel(user, orderToCancel);

		if(existingRequest.isPresent()){
			CancelOrderRequest cancelRequest = existingRequest.get();
			// If a request exists, just reopen it if it was rejected/approved before
			cancelRequest.setStatus(RequestStatus.PENDING);
			cancelOrderRequestRepository.save(cancelRequest);
		}
		else {
			CancelOrderRequest request = new CancelOrderRequest(user, orderToCancel);
			cancelOrderRequestRepository.save(request);
		}
	}

	/**
	 * Approves a pending {@link OrderRequest}
	 *
	 * @throws IllegalArgumentException if there is no request found with the given id
	 *
	 * @param requestId id of the request that should be approved
	 */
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
			delete(sameDateOrder);
		}
		// create new order and save (ADMIN)
		kickstart.common.Day day = new kickstart.common.Day(request.getServeDate());
		kickstart.common.MenuEntry tempEntry = new kickstart.common.MenuEntry(request.getDish(), day);

		MenuOrder newOrder = new MenuOrder(userAccount, tempEntry);

		//Approve
		request.setStatus(RequestStatus.APPROVED);
		save(newOrder);
	}

	/**
	 * NEU: Approves a pending {@link CancelOrderRequest}.
	 * The associated {@link MenuOrder} is permanently deleted.
	 *
	 * @throws IllegalArgumentException if there is no request found with the given id
	 * @param requestId id of the request that should be approved
	 */
	public void approveCancelRequest(Long requestId){
		// 1. Find the request
		CancelOrderRequest request = cancelOrderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No cancel request found with id: " + requestId));

		// Only process pending requests
		if(request.getRequestStatus() != RequestStatus.PENDING){
			return;
		}

		MenuOrder orderToDelete = request.getOrderToCancel();

		// 2. KORREKTUR: ZUERST DIE ANFRAGE LÖSCHEN, UM DEN FREMDSCHLÜSSEL ZU ENTFERNEN (Referentielle Integrität)
		request.setStatus(RequestStatus.APPROVED);
		cancelOrderRequestRepository.save(request);
		cancelOrderRequestRepository.delete(request);


		// 3. Führe die Löschung der Bestellung aus (die jetzt möglich ist)
		delete(orderToDelete);
	}

	/**
	 * Rejects a pending {@link OrderRequest}
	 *
	 * @throws IllegalArgumentException if there is no request found with the given id
	 *
	 * @param requestId id of the request that should be rejected
	 */
	public void rejectedRequest(Long requestId){
		OrderRequest request = orderRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("No request found with id: " + requestId));
		request.setStatus(RequestStatus.REJECTED);
		orderRequestRepository.save(request);
	}

	/**
	 * NEU: Rejects a pending {@link CancelOrderRequest}.
	 *
	 * @throws IllegalArgumentException if there is no request found with the given id
	 * @param requestId id of the request that should be rejected
	 */
	public void rejectCancelRequest(Long requestId){
		CancelOrderRequest request = cancelOrderRequestRepository.findById(requestId)
			.orElseThrow(() -> new IllegalArgumentException("No cancel request found with id: " + requestId));

		request.setStatus(RequestStatus.REJECTED);
		cancelOrderRequestRepository.save(request);
	}

	/**
	 * finds all {@link OrderRequest} objects with the pending status
	 *
	 * @return {@link Streamable} of all {@link OrderRequest} objects with pending status
	 */
	public Streamable<OrderRequest> findPendingRequests(){
		return orderRequestRepository.findAllByRequestStatus(RequestStatus.PENDING);
	}

	/**
	 * NEU: finds all {@link CancelOrderRequest} objects with the pending status
	 *
	 * @return {@link Streamable} of all {@link CancelOrderRequest} objects with pending status
	 */
	public Streamable<CancelOrderRequest> findPendingCancelRequests(){
		return cancelOrderRequestRepository.findAllByRequestStatus(RequestStatus.PENDING);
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
	 * Deletes a given {@link MenuOrder} from the repository.
	 * KORRIGIERT: Die redundante findById-Prüfung, die den Salespoint-ID-Konvertierungsfehler verursachte, wurde entfernt.
	 *
	 * @param order {@link MenuOrder} to be deleted
	 *
	 * @return {@link MenuOrder} that has been deleted or {@literal null} if the given order couldn't be found
	 */
	public MenuOrder delete(MenuOrder order) {


		orderManagement.delete(order);
		orderRepository.delete(order);

		return order;
	}
}