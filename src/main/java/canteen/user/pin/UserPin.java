package canteen.user.pin;


import canteen.user.User;
import jakarta.persistence.*;
import org.springframework.util.Assert;

import java.time.YearMonth;
import java.util.Objects;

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

	public UserPin(User user, String pin) {
		Assert.notNull(user, "User must not be null");
		Assert.notNull(pin, "PIN must not be null");

		this.user = user;
		this.pin = pin;
		this.validMonth = YearMonth.now();
		this.usesThisMonth = 0;
	}

	public void use(String enteredPin) {
		Assert.notNull(enteredPin, "PIN must not be null");

		resetCounterIfNewMonth();

		if(!Objects.equals(this.pin, enteredPin)) {
			throw new IllegalArgumentException("Invalid PIN");
		}

		if(usesThisMonth >= MAX_USES_PER_MONTH) {
			throw new IllegalStateException("PIN usage limit reached for this month");
		}

		usesThisMonth++;

	}

	private void resetCounterIfNewMonth() {
		YearMonth currentMonth = YearMonth.now();
		if(!currentMonth.equals(this.validMonth)) {
			this.validMonth = currentMonth;
			this.usesThisMonth = 0;
		}
	}

	public int remainingUses() {
		resetCounterIfNewMonth();
		return MAX_USES_PER_MONTH - usesThisMonth;
	}

	public String getPin() {
		return pin;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}