package kickstart.orders;

import kickstart.user.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import kickstart.orders.OrderRequest.RequestStatus;

import java.util.Optional;

/**
 * A repository interface to manage {@link CancelOrderRequest} instances.
 */
public interface CancelOrderRequestRepository extends CrudRepository<CancelOrderRequest, Long> {

	/**
	 * Returns a {@link Streamable} of all {@link CancelOrderRequest} objects with a certain {@link RequestStatus}.
	 */
	Streamable<CancelOrderRequest> findAllByRequestStatus(RequestStatus requestStatus);

	/**
	 * Returns an {@link Optional} of {@link CancelOrderRequest} for a specific {@link MenuOrder} and {@link User}.
	 */
	Optional<CancelOrderRequest> findByUserAndOrderToCancel(User user, MenuOrder orderToCancel);
}