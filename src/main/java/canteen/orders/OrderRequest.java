package canteen.orders;

import jakarta.persistence.*;
import canteen.menu.Dish;
import canteen.user.User;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a request from a {@link User} for ordering a {@link Dish} after the ordering deadline. <br/>
 * The request can be approved which creates a new {@link MenuOrder} or rejected by an admin. <br/>
 * A request can have one of three statuses: <br/> PENDING (waiting for action from admin) <br/> APPROVED (request
 * approved by admin) <br/> REJECTED (request rejected by admin)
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
	private OrderRequestStatus requestStatus;

	@CreatedDate
	private LocalDateTime createdDate;

	/**
	 * Default constructor for JPA.
	 */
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
		this.requestStatus = OrderRequestStatus.PENDING;
		this.createdDate = LocalDateTime.now();
	}

	/**
	 * @return the {@link OrderRequestStatus} of the OrderRequest.
	 * Possible values: <br/>
	 * PENDING (waiting for action from admin) <br/>
	 * APPROVED (request approved by admin) <br/>
	 * REJECTED (request rejected by admin) <br/>
	 */
	public OrderRequestStatus getRequestStatus() {
		return requestStatus;
	}

	/**
	 * Sets the status of this order request.
	 *
	 * @param requestStatus the new request status
	 */
	public void setStatus(OrderRequestStatus requestStatus){this.requestStatus = requestStatus;}

	/**
	 * Sets the dish for this order request.
	 *
	 * @param dish the dish to be ordered
	 */
	public void setDish(Dish dish) {this.dish = dish;}

	/**
	 * Returns the user who created this request.
	 *
	 * @return the requesting user
	 */
	public User getUser() {return user;}

	/**
	 * Returns the dish that was requested.
	 *
	 * @return the requested dish
	 */
	public Dish getDish() {return dish;}

	/**
	 * Returns the date on which the dish should be served.
	 *
	 * @return the serving date
	 */
	public LocalDate getServeDate() {return serveDate;}

	/**
	 * Returns the unique identifier of this request.
	 *
	 * @return the request ID
	 */
	public Long  getId() {return id;}

	/**
	 * Returns the timestamp when this request was created.
	 *
	 * @return the creation timestamp
	 */
	public LocalDateTime getCreatedDate() {return createdDate;}
}
