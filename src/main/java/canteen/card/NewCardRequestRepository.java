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

	/**
	 * Finds all card requests with the specified status.
	 *
	 * @param status the status to filter by
	 * @return a list of card requests with the given status
	 */
	List<NewCardRequest> findByStatus(CardRequestStatus status);

	/**
	 * Finds a pending card request for a specific user.
	 *
	 * @param requestingUser the user account to search for
	 * @param status the status to filter by
	 * @return an optional containing the card request if found
	 */
	Optional<NewCardRequest> findByRequestingUserAndStatus(UserAccount requestingUser, CardRequestStatus status);

	/**
	 * Finds a card request by its numeric ID representation.
	 * Custom Query: Allows finding requests with a long as id to circumvent conflicts with the
	 * {@link canteen.card.NewCardRequest.NewCardRequestId}
	 *
	 * @param id the numeric ID to search for
	 * @return an optional containing the card request if found
	 */
	@Query("SELECT r FROM NewCardRequest r WHERE r.id = :id")
	Optional<NewCardRequest> findByLongId(@Param("id") Long id);
}