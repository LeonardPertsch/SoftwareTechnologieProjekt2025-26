package canteen.user.pin;


import canteen.time.TimeManagement;
import canteen.user.User;
import jakarta.persistence.*;
import org.springframework.util.Assert;

import java.time.YearMonth;
import java.util.Objects;
/**
 * Represents a user's PIN for canteen access.
 * Each PIN is valid for a specific month and has a limited number of uses per month (3).
 * The PIN automatically resets its usage counter when a new month starts.
 */
@Entity
@Table(
	name = "user_pin",
	uniqueConstraints = @UniqueConstraint(columnNames = "pin")
)
public class UserPin {

	private static final int MAX_USES_PER_MONTH = 3;
	private static final int PIN_LENGTH = 5;

	@Id
	@GeneratedValue
	private Long id;

	@OneToOne(optional = false)
	@JoinColumn(unique = true)
	private User user;

	@Column(nullable = false, length = PIN_LENGTH, unique = true)
	private String pin;

	@Column(nullable = false)
	private YearMonth validMonth;

	private int usesThisMonth;

	protected UserPin() {}


	/**
	 * Constructs a new UserPin for the specified user with the given PIN.
	 * Initializes the valid month to the current month and sets usage count to 0.
	 *
	 * @param user the user to associate with this PIN
	 * @param pin the PIN string
	 * @throws IllegalArgumentException if user or pin is null
	 */
	public UserPin(User user, String pin) {
		Assert.notNull(user, "User must not be null");
		Assert.notNull(pin, "PIN must not be null");

		this.user = user;
		this.pin = pin;
		this.validMonth = YearMonth.from(TimeManagement.getCurrentDate());
		this.usesThisMonth = 0;
	}

	/**
	 * Records a usage of this PIN for the current month.
	 * Automatically resets the usage counter if a new month has started.
	 *
	 * @throws IllegalStateException if the maximum number of uses per month has been reached
	 */
	public void use() {

		resetCounterIfNewMonth();

		if(usesThisMonth >= MAX_USES_PER_MONTH) {
			throw new IllegalStateException("PIN usage limit reached for this month");
		}

		usesThisMonth++;
	}


	/**
	 * Checks whether this PIN can still be used in the current month.
	 *
	 * @return true if the PIN has remaining uses, false otherwise
	 */
	public boolean canBeUsed() {
		return getRemainingUses() > 0;
	}

	/**
	 * Resets the usage counter and updates the valid month if a new month has started.
	 */
	private void resetCounterIfNewMonth() {
		YearMonth currentMonth = YearMonth.from(TimeManagement.getCurrentDate());
		if(!currentMonth.equals(this.validMonth)) {
			this.validMonth = currentMonth;
			this.usesThisMonth = 0;
		}
	}

	/**
	 * Returns the number of remaining uses for this PIN in the current month.
	 * Automatically resets the counter if a new month has started.
	 *
	 * @return the number of remaining uses (0 to MAX_USES_PER_MONTH)
	 */
	public int getRemainingUses() {
		resetCounterIfNewMonth();
		return MAX_USES_PER_MONTH - usesThisMonth;
	}

	/**
	 * Returns the PIN string.
	 *
	 * @return the PIN
	 */
	public String getPin() {
		return pin;
	}

	/**
	 * Returns the user associated with this PIN.
	 *
	 * @return the user
	 */
	public User getUser() {
		return user;
	}

	/**
	 * Sets the user associated with this PIN.
	 *
	 * @param user the user to set
	 */
	public void setUser(User user) {
		this.user = user;
	}

}