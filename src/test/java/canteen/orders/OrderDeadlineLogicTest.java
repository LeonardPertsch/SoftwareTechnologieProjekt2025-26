package canteen.orders;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * AT0102 ORDER REQUEST AFTER DEADLINE
 */
class OrderDeadlineLogicTest {

	/**
	 * Diese Methode kapselt die Logik für AT0102.
	 * Regel: Bestellung am selben Tag nur vor 10:00 Uhr erlaubt.
	 */
	private boolean isWithinDeadline(LocalDateTime now, LocalDate serveDate) {
		if (now.toLocalDate().isBefore(serveDate)) {
			return true;
		}
		if (now.toLocalDate().isEqual(serveDate)) {
			return now.getHour() < 10;
		}
		return false;
	}

	@Test
	@DisplayName("AT0102: Erlaube Bestellung für heute um 09:59 Uhr")
	void allowOrderBeforeTen() {
		LocalDateTime now = LocalDateTime.of(2026, 1, 18, 9, 59);
		LocalDate serveDate = LocalDate.of(2026, 1, 18);

		assertThat(isWithinDeadline(now, serveDate)).isTrue();
	}

	@Test
	@DisplayName("AT0102: Verbiete Bestellung für heute um 10:01 Uhr")
	void denyOrderAfterTen() {
		LocalDateTime now = LocalDateTime.of(2026, 1, 18, 10, 1);
		LocalDate serveDate = LocalDate.of(2026, 1, 18);

		assertThat(isWithinDeadline(now, serveDate)).isFalse();
	}

	@Test
	@DisplayName("Erlaube Bestellung für einen Tag in der Zukunft")
	void allowFutureOrder() {
		LocalDateTime now = LocalDateTime.of(2026, 1, 18, 15, 0);
		LocalDate serveDate = LocalDate.of(2026, 1, 19);

		assertThat(isWithinDeadline(now, serveDate)).isTrue();
	}
}