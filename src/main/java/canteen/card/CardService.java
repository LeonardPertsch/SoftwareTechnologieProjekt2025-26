package canteen.card;

import canteen.user.User;
import canteen.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing card requests and card operations.
 * Handles creation, approval, and processing of card requests.
 */
@Service
@Transactional
public class CardService {

	private final NewCardRequestRepository requestRepository;
	private final UserManagement userManagement;

	/**
	 * Constructs a CardService with the required dependencies.
	 *
	 * @param requestRepository the repository for card requests
	 * @param userManagement the user management service
	 */
	public CardService(NewCardRequestRepository requestRepository,
					   UserManagement userManagement) {
		this.requestRepository = requestRepository;
		this.userManagement = userManagement;
	}

	/**
	 * creates a new {@link NewCardRequest}
	 *
	 * @param requestingUser {@link UserAccount} of requesting user
	 * @param newCodeIdentifier identifier for new {@link NewCardRequest} in String form
	 * @return new {@link NewCardRequest} object
	 */
	public NewCardRequest startNewCardRequest(UserAccount requestingUser, String newCodeIdentifier) {

		Optional<NewCardRequest> existingRequest = requestRepository
			.findByRequestingUserAndStatus(requestingUser, CardRequestStatus.PENDING);

		if (existingRequest.isPresent()) {
			throw new IllegalStateException("Sie haben bereits eine offene Kartenanfrage.");
		}

		boolean codeIsUsed = userManagement.getUserRepository().findByCardID(newCodeIdentifier).isPresent();
		if (codeIsUsed) {
			throw new IllegalArgumentException("Der angegebene Code ist bereits aktiv.");
		}

		NewCardRequest newRequest = new NewCardRequest(requestingUser, newCodeIdentifier);
		return requestRepository.save(newRequest);
	}

	/**
	 * approves a {@link NewCardRequest}
	 *
	 * @param requestId id of request to be approved
	 * @param admin {@link UserAccount} of admin
	 */
	@Transactional
	public void approveAndProcessRequest(Long requestId, UserAccount admin) {

		NewCardRequest request = requestRepository.findByLongId(requestId)
			.orElseThrow(() -> new IllegalArgumentException("Anfrage nicht gefunden."));

		if (request.getStatus() != CardRequestStatus.PENDING) {
			throw new IllegalStateException("Anfrage ist nicht im PENDING-Status.");
		}


		UserAccount requestingUserAccount = request.getRequestingUser();
		String newCode = request.getNewCodeIdentifier();

		User requestingUser = userManagement.findUser(requestingUserAccount)
			.orElseThrow(() -> new IllegalStateException(
				"Kein aktives Benutzerprofil zum Ersetzen gefunden."
			));

		requestingUser.setCardID(newCode);

		userManagement.getUserRepository().save(requestingUser);

		request.setStatus(CardRequestStatus.PROCESSED);
		requestRepository.save(request);
	}

	/**
	 * @return list of all {@link NewCardRequest} objects with pending status
	 */
	public List<NewCardRequest> findPendingRequests() {
		return requestRepository.findByStatus(CardRequestStatus.PENDING);
	}

	/**
	 * @return current card id of the given {@link UserAccount}
	 */
	public Optional<String> findActiveCardId(UserAccount user) {
		return userManagement.findUser(user)
			.map(User::getCardID);
	}

	/**
	 * @return a randomly generated 10 digit card id in String form
	 */
	public String generateNewCardId() {
		String uuid = UUID.randomUUID().toString().replace("-", "");
		return uuid.substring(0, 10).replaceAll("[^0-9]", "1");
	}

	/**
	 * approves a {@link NewCardRequest}
	 *
	 * @param requestUUID id of request to be approved as a {@link UUID}
	 * @param admin {@link UserAccount} of admin
	 */
	@Transactional
	public void approveAndProcessRequestByUUID(UUID requestUUID, UserAccount admin) {

		NewCardRequest.NewCardRequestId requestId = NewCardRequest.NewCardRequestId.of(requestUUID);

		NewCardRequest request = requestRepository.findById(requestId)
				.orElseThrow(() -> new IllegalArgumentException("Anfrage nicht gefunden."));

		if (request.getStatus() != CardRequestStatus.PENDING) {
			throw new IllegalStateException("Anfrage ist nicht im PENDING-Status.");
		}

		UserAccount requestingUserAccount = request.getRequestingUser();
		String newCode = request.getNewCodeIdentifier();

		User requestingUser = userManagement.findUser(requestingUserAccount)
				.orElseThrow(() -> new IllegalStateException(
						"Kein aktives Benutzerprofil zum Ersetzen gefunden."
				));

		requestingUser.setCardID(newCode);
		userManagement.getUserRepository().save(requestingUser);

		request.setStatus(CardRequestStatus.PROCESSED);
		requestRepository.save(request);
		requestRepository.delete(request);
	}
}