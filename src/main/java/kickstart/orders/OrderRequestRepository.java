package kickstart.orders;

import kickstart.common.Dish;
import kickstart.user.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import kickstart.orders.OrderRequest.RequestStatus;
import java.util.Optional;
import java.time.LocalDate;

/**
 * A repository interface to manage {@link OrderRequest} instances.
 */
public interface OrderRequestRepository extends CrudRepository<OrderRequest, Long>{
	/**
	 * Returns a {@link Streamable} of all {@link OrderRequest} objects in the {@link OrderRequestRepository} with a certain {@link RequestStatus}.
	 *
	 * @param requestStatus {@link RequestStatus} for which all order requests should be returned
	 * @return {@link Streamable} of all {@link OrderRequest} objects with the given {@link RequestStatus}
	 */
	Streamable<OrderRequest> findAllByRequestStatus(RequestStatus requestStatus);

	/**
	 * Returns an {@link Optional} of {@link OrderRequest} in the {@link OrderRequestRepository} from a certain {@link User} with a specific serve date.
	 *
	 * @param user {@link User} for which the order request should be returned
	 * @param serveDate date for which an order request is searched for
	 * @return {@link Optional} of {@link OrderRequest} from the given {@link User} with the given serve date
	 */
	Optional<OrderRequest> findByUserAndServeDate(User user, LocalDate serveDate);
}
