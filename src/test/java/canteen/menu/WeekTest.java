package canteen.menu;

import canteen.time.Week;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;

import static org.assertj.core.api.Assertions.*;

/**
 * no AT
 */
class WeekTest {

	private static final LocalDate BASE_DATE = LocalDate.of(2025, 12, 1);
	private static final int BASE_WEEK = BASE_DATE.get(WeekFields.ISO.weekOfWeekBasedYear());
	private static final int BASE_YEAR = BASE_DATE.get(WeekFields.ISO.weekBasedYear());

	@Test
	void constructorWithIntsCreatesWeekCorrectly() {
		int kw = 50;
		int jahr = 2026;
		Week week = new Week(kw, jahr);
		assertThat(week.getCalendarWeek()).isEqualTo((byte)kw);
		assertThat(week.getYear()).isEqualTo(jahr);
	}

	@Test
	void constructorWithDateCreatesWeekCorrectly() {
		Week week = new Week(BASE_DATE);
		assertThat(week.getCalendarWeek()).isEqualTo((byte)BASE_WEEK);
		assertThat(week.getYear()).isEqualTo(BASE_YEAR);
	}

	@Test
	void constructorWithNullDateThrowsException() {
		assertThatThrownBy(() -> new Week(null))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("date must not be null");
	}

	@Test
	void incrementAdvancesToNextWeek() {
		Week week = new Week(BASE_DATE);
		week.increment();
		assertThat(week.getCalendarWeek()).isEqualTo((byte)(BASE_WEEK + 1));
		assertThat(week.getYear()).isEqualTo(BASE_YEAR);
	}

	@Test
	void decrementGoesToPreviousWeek() {
		Week week = new Week(BASE_DATE);
		week.decrement();
		assertThat(week.getCalendarWeek()).isEqualTo((byte)(BASE_WEEK - 1));
		assertThat(week.getYear()).isEqualTo(BASE_YEAR);
	}

	@Test
	void decrementHandlesYearChangeBackward() {
		LocalDate jan4 = LocalDate.of(2025, 1, 4);
		Week week = new Week(jan4);

		week.decrement();

		assertThat(week.getYear()).isEqualTo(2024);
		assertThat(week.getCalendarWeek()).isEqualTo((byte)52);
	}

	@Test
	void getDateReturnsCorrectMonday() {
		Week week = new Week(BASE_DATE);
		LocalDate monday = week.getDate();
		assertThat(monday).isEqualTo(BASE_DATE);
		assertThat(monday.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
	}

	@Test
	void dateStringWithOffsetZeroReturnsMonday() {
		Week week = new Week(BASE_DATE);
		String dateString = week.dateString(0);
		assertThat(dateString).isEqualTo("01.12.2025");
	}

	@Test
	void dateStringWithOffsetSixReturnsSunday() {
		Week week = new Week(BASE_DATE);
		String dateString = week.dateString(6);
		assertThat(dateString).isEqualTo("07.12.2025");
	}

	@Test
	void dateStringThrowsExceptionForInvalidOffset() {
		Week week = new Week(BASE_DATE);
		assertThatThrownBy(() -> week.dateString(-1))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("dayOffset must be between 0 and 6!");

		assertThatThrownBy(() -> week.dateString(7))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("dayOffset must be between 0 and 6!");
	}

	@Test
	void fromDateThrowsExceptionForNullDate() {
		Week week = new Week(BASE_DATE);
		assertThatThrownBy(() -> week.fromDate(null))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("date must not be null");
	}

	@Test
	void toStringReturnsCorrectFormat() {
		Week week = new Week(BASE_DATE);
		assertThat(week.toString()).isEqualTo("2025_49");
	}

	@Test
	void getYearStringReturnsCorrectFormat() {
		Week week = new Week(BASE_DATE);
		assertThat(week.getYearString()).isEqualTo("2025");
	}

	@Test
	void getCalendarWeekStringReturnsCorrectFormat() {
		Week week = new Week(BASE_DATE);
		assertThat(week.getCalendarWeekString()).isEqualTo("49");
	}

	@Test
	void equalsAndHashCodeAreEqualForSameData() {
		Week week1 = new Week(50, 2026);
		Week week2 = new Week(50, 2026);
		assertThat(week1).isEqualTo(week2);
		assertThat(week1.hashCode()).isEqualTo(week2.hashCode());
	}

	@Test
	void equalsReturnsFalseForDifferentData() {
		Week week1 = new Week(50, 2026);
		Week week2 = new Week(51, 2026);
		Week week3 = new Week(50, 2027);
		assertThat(week1).isNotEqualTo(week2);
		assertThat(week1).isNotEqualTo(week3);
	}

	@Test
	void equalsReturnsFalseForDifferentClass() {
		Week week = new Week(50, 2026);
		Object obj = "Not a Week";
		assertThat(week).isNotEqualTo(obj);
	}

	@Test
	void equalsReturnsTrueForSameObject() {
		Week week = new Week(50, 2026);
		assertThat(week).isEqualTo(week);
	}
}