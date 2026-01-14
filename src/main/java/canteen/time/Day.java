package canteen.time;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Objects;

/**
 * Represents a date with the accuracy of days by storing the corresponding {@link Week} and the day of the week
 * (starting at 1 (Monday) and going to 7(Sunday)).
 */
public class Day {

	private Week week;
	private byte weekDay;

	/**
	 * Creates a day from a given week day and {@link Week}.
	 *
	 * @param weekDay day of the week (starting at 1 (Monday) and going to 7(Sunday))
	 * @param week {@link Week} the day is in. Must not be {@literal  null}
	 */
	public Day(int weekDay, Week week) {
		if(week == null) {
			throw new NullPointerException("Failed to create day. week must not be null.");
		}
		if(weekDay <= 0 || weekDay > 7) {
			throw new IllegalArgumentException(
				"Failed to create day. weekDay must not be smaller than 1 or larger than 7."
			);
		}

		this.weekDay = (byte)weekDay;
		this.week = week;
	}

	/**
	 * Creates a day from a {@link LocalDate}.
	 *
	 * @param date {@link LocalDate} from which the day is extracted and converted to week and week day. Must not be
	 * {@literal  null}
	 */
	public Day(LocalDate date) {
		if(date == null) {
			throw new NullPointerException("Failed to create day. date must not be null.");
		}

		fromDate(date);
	}
	/**
	 * Default constructor creating an uninitialized Day object.
	 */
	public Day() {

	}

	/**
	 * Returns the week this day belongs to.
	 *
	 * @return The week of this day
	 */
	public Week getWeek() {
		return week;
	}

	/**
	 * @return day of the week (starting at 1 (Monday) and going to 7(Sunday))
	 */
	public byte getWeekDay() {
		return weekDay;
	}

	/**
	 * Sets the day's week and week day from a {@link LocalDate}.
	 *
	 * @param date {@link LocalDate} from which the day is extracted and converted to week and week day. Must not be
	 * {@literal  null}
	 */
	public void fromDate(LocalDate date){
		if(date == null) {
			throw new NullPointerException("Failed to set day from date. date must not be null.");
		}

		WeekFields weekFields = WeekFields.ISO;

		week = new Week(date);
		weekDay = (byte)date.get(weekFields.dayOfWeek());
	}

	/**
	 * Converts the day's week and week day to a {@link LocalDate} and returns it.
	 *
	 * @return a {@link LocalDate} representing the day's date
	 */
	public LocalDate getDate() {

		WeekFields weekFields = WeekFields.ISO;

		return LocalDate
			.now()
			.withYear(week.getYear())
			.with(weekFields.weekOfYear(), week.getCalendarWeek())
			.with(weekFields.dayOfWeek(), weekDay);
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Day day = (Day) o;
		return weekDay == day.weekDay && week.equals(day.week);
	}
}
