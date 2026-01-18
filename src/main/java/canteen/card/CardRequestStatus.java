package canteen.card;

/**
 * status of a {@link NewCardRequest}
 */
public enum CardRequestStatus {
	/** Request is pending approval */
	PENDING,

	/** Request has been approved by an administrator */
	APPROVED,

	/** Request has been rejected by an administrator */
	REJECTED,

	/** Request has been processed and card has been issued */
	PROCESSED,
}
