package kickstart.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Enumerated; // KORREKTER IMPORT
import jakarta.persistence.EnumType; // DIESER IST AUCH NOTWENDIG
import kickstart.user.User;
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
	private OrderRequest.RequestStatus requestStatus; // Nutzt den bestehenden Status

	@CreatedDate
	private LocalDateTime createdDate;

	// Constructors
	public CancelOrderRequest() {}

	public CancelOrderRequest(User user, MenuOrder orderToCancel) {
		this.user = user;
		this.orderToCancel = orderToCancel;
		this.requestStatus = OrderRequest.RequestStatus.PENDING;
		this.createdDate = LocalDateTime.now();
	}

	// Getters and Setters
	public OrderRequest.RequestStatus getRequestStatus() {
		return requestStatus;
	}

	public void setStatus(OrderRequest.RequestStatus requestStatus) {
		this.requestStatus = requestStatus;
	}

	public User getUser() {
		return user;
	}

	public MenuOrder getOrderToCancel() {
		return orderToCancel;
	}

	public Long getId() {
		return id;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}
}