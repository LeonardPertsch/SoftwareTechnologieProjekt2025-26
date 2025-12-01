package kickstart.orders;

import jakarta.persistence.*;
import kickstart.common.Dish;
import kickstart.user.User;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a request from a {@link User} for ordering a {@link Dish} after the ordering deadline. <br/>
 * The request can be approved which creates a new {@link MenuOrder} or rejected by an admin. <br/>
 * A request can have one of three statuses: <br/> PENDING (waiting for action from admin) <br/> APPROVED (request approved by admin) <br/> REJECTED (request rejected by admin)
 */
@Entity
public class OrderRequest {
	@Id
	@GeneratedValue
	private long id;

	@ManyToOne
	private User user;

	@ManyToOne
	private Dish dish;
	private LocalDate serveDate;

	@Enumerated(EnumType.STRING)
	private RequestStatus requestStatus;

	@CreatedDate
	private LocalDateTime createdDate;

	public OrderRequest() {}

	/**
	 * Creates a new {@link OrderRequest}
	 *
	 * @param user {@link User} that created the request
	 * @param dish {@link Dish} that the user wants to order
	 * @param serveDate date on which the dish is served
	 */
	public OrderRequest(User user, Dish dish, LocalDate serveDate) {
		this.user = user;
		this.dish = dish;
		this.serveDate = serveDate;
		this.requestStatus = RequestStatus.PENDING;
		this.createdDate = LocalDateTime.now();
	}

	/**
	 * @return the {@link RequestStatus} of the OrderRequest.
	 * Possible values: <br/>
	 * PENDING (waiting for action from admin) <br/>
	 * APPROVED (request approved by admin) <br/>
	 * REJECTED (request rejected by admin) <br/>
	 */
	public RequestStatus getRequestStatus() {
		return requestStatus;
	}

	public void setStatus(RequestStatus requestStatus){this.requestStatus = requestStatus;}
	public void setDish(Dish dish) {this.dish = dish;}

	public User getUser() {return user;}
	public Dish getDish() {return dish;}
	public LocalDate getServeDate() {return serveDate;}
	public Long  getId() {return id;}
	public LocalDateTime getCreatedDate() {return createdDate;}

	//ENUM
	public enum RequestStatus {PENDING, APPROVED, REJECTED}
}
