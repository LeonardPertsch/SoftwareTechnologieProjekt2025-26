package kickstart.orders;

import kickstart.user.User;
import org.salespointframework.order.OrderStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import kickstart.orders.OrderRequest;
import kickstart.orders.OrderRequest.RequestStatus;
import java.util.Optional;
import java.time.LocalDate;

import java.time.LocalDate;

public interface OrderRequestRepository extends CrudRepository<OrderRequest, Long>{
	// Für Admin wird nur die Pending Requests gezeigt.
	Streamable<OrderRequest> findAllByRequestStatus(RequestStatus requestStatus);

	Optional<OrderRequest> findByUserAndServeDate(User user, LocalDate serveDate);
}
