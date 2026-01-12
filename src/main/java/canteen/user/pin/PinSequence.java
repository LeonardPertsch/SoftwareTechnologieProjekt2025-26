package canteen.user.pin;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.YearMonth;

@Entity
public class PinSequence {

	@Id
	private YearMonth month;

	private long nextValue;

	protected PinSequence() {}

	public PinSequence(YearMonth month) {
		this.month = month;
		this.nextValue = 1;
	}

	public long next() {
		return nextValue++;
	}
}