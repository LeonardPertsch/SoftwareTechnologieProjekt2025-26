package canteen.user.pin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;

@Service
public class PinGenerator {

	private static final int PIN_LENGTH = 5;
	private final PinSequenceRepository repository;

	public PinGenerator(PinSequenceRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public String generate() {
		YearMonth month = YearMonth.now();

		PinSequence seq = repository.findById(month)
			.orElseGet(() -> repository.save(new PinSequence(month)));

		long value = seq.next();
		return String.format("%0" + PIN_LENGTH + "d", value);
	}
}