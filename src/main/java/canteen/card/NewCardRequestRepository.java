package canteen.card;

import canteen.menu.MenuEntry;
import org.salespointframework.core.SalespointRepository;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * A repository interface to manage {@link NewCardRequest} instances.
 */
public interface NewCardRequestRepository extends SalespointRepository<NewCardRequest, NewCardRequest.NewCardRequestId> {

	List<NewCardRequest> findByStatus(CardRequestStatus status);

	Optional<NewCardRequest> findByRequestingUserAndStatus(UserAccount requestingUser, CardRequestStatus status);

	/**
	 * Custom Query: Allows finding requests with a long as id to circumvent conflicts with the
	 * {@link canteen.card.NewCardRequest.NewCardRequestId}
	 */
	@Query("SELECT r FROM NewCardRequest r WHERE r.id = :id")
	Optional<NewCardRequest> findByLongId(@Param("id") Long id);
}