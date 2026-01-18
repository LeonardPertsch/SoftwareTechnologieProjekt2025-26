package canteen.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Enumerated; // KORREKTER IMPORT
import jakarta.persistence.EnumType; // DIESER IST AUCH NOTWENDIG
import canteen.user.User;
import org.springframework.data.annotation.CreatedDate;
import java.time.LocalDateTime;

/**
 * Represents a request from a {@link User} to cancel an existing {@link MenuOrder} after the cancellation deadline.
 */
@Entity
public class CancelOrderRequest {
	@Id
	@GeneratedValue
	private long id;

	@ManyToOne
	private User user; // Der Benutzer, der die Stornierung anfragt

	@ManyToOne
	private MenuOrder orderToCancel; // Die Bestellung, die storniert werden soll

	@Enumerated(EnumType.STRING) // KORREKTE VERWENDUNG
	private OrderRequestStatus requestStatus; // Nutzt den bestehenden Status

	@CreatedDate
	private LocalDateTime createdDate;

	/**
	 * Default constructor for JPA.
	 */
	public CancelOrderRequest() {}

	/**
	 * Creates a new cancel order request with pending status.
	 *
	 * @param user the user requesting the cancellation
	 * @param orderToCancel the menu order to be cancelled
	 */
	public CancelOrderRequest(User user, MenuOrder orderToCancel) {
		this.user = user;
		this.orderToCancel = orderToCancel;
		this.requestStatus = OrderRequestStatus.PENDING;
		this.createdDate = LocalDateTime.now();
	}

	/**
	 * Returns the status of this cancel request.
	 *
	 * @return the request status
	 */
	public OrderRequestStatus getRequestStatus() {
		return requestStatus;
	}

	/**
	 * Sets the status of this cancel request.
	 *
	 * @param requestStatus the new request status
	 */
	public void setStatus(OrderRequestStatus requestStatus) {
		this.requestStatus = requestStatus;
	}

	/**
	 * Returns the user who created this cancel request.
	 *
	 * @return the requesting user
	 */
	public User getUser() {
		return user;
	}

	/**
	 * Returns the order that should be cancelled.
	 *
	 * @return the menu order to cancel
	 */
	public MenuOrder getOrderToCancel() {
		return orderToCancel;
	}

	/**
	 * Returns the unique identifier of this cancel request.
	 *
	 * @return the request ID
	 */
	public Long getId() {
		return id;
	}

	/**
	 * Returns the timestamp when this request was created.
	 *
	 * @return the creation timestamp
	 */
	public LocalDateTime getCreatedDate() {
		return createdDate;
	}
}