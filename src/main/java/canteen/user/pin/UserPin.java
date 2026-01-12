package canteen.user.pin;


import canteen.user.User;
import jakarta.persistence.*;
import org.springframework.util.Assert;

import java.time.YearMonth;
import java.util.Objects;

@Entity
public class UserPin {

	private static final int MAX_USES_PER_MONTH = 3;

	@Id
	@GeneratedValue
	private Long id;

	@OneToOne(optional = false)
	@JoinColumn(name = "user_id", unique = true)
	private User user;

	private String pin;
	private YearMonth validMonth;
	private int usesThisMonth;

	protected UserPin() {}

	public UserPin(User user, String initialPin) {
		Assert.notNull(user, "User must not be null");
		Assert.notNull(initialPin, "Initial PIN must not be null");

		this.user = user;
		this.pin = initialPin;
		this.validMonth = YearMonth.now();
		this.usesThisMonth = 0;
	}

	public void use(String enteredPin) {
		Assert.notNull(enteredPin, "PIN must not be null");

		if (!isValidForCurrentMonth()) {
			throw new IllegalStateException("PIN expired");
		}

		if (!Objects.equals(this.pin, enteredPin)) {
			throw new IllegalArgumentException("Invalid PIN");
		}

		if (usesThisMonth >= MAX_USES_PER_MONTH) {
			throw new IllegalStateException("PIN usage limit reached for this month");
		}

		usesThisMonth++;
	}

	public void rotate(String newPin) {
		this.pin = newPin;
		this.validMonth = YearMonth.now();
		this.usesThisMonth = 0;
	}

	public boolean isValidForCurrentMonth() {
		return YearMonth.now().equals(validMonth);
	}

	public int remainingUses() {
		return MAX_USES_PER_MONTH - usesThisMonth;
	}

	public String getPin() {
		return pin;
	}
}