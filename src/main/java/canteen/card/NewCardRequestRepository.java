package canteen.card;

import org.salespointframework.core.SalespointRepository;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NewCardRequestRepository extends SalespointRepository<NewCardRequest, NewCardRequest.NewCardRequestId> {

	List<NewCardRequest> findByStatus(CardRequestStatus status);

	Optional<NewCardRequest> findByRequestingUserAndStatus(UserAccount requestingUser, CardRequestStatus status);

	/**
	 * Custom Query: Ermöglicht das Finden eines Requests über die einfache Long-Datenbank-ID,
	 * um den Konflikt mit dem DDD-Identifier-Objekt zu umgehen.
	 */
	@Query("SELECT r FROM NewCardRequest r WHERE r.id = :id")
	Optional<NewCardRequest> findByLongId(@Param("id") Long id);
}