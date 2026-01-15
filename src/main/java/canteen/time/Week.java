package canteen.time;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;

/**
 * Represents a date with the accuracy of weeks by storing the corresponding calendar week and week based year.
 */
public class Week {

	private byte calendarWeek;
	private int year;

	/**
	 * Creates a day from a given calendar week and week based year.
	 *
	 * @param calendarWeek calendar week
	 * @param year week based year
	 */
	public Week(int calendarWeek, int year){
		this.calendarWeek = (byte)calendarWeek;
		this.year = year;
	}

	/**
	 * Creates a week from a {@link LocalDate}.
	 *
	 * @param date {@link LocalDate} from which the week is extracted and converted to calendar week and week based
	 *                                 year. Must not be {@literal  null}
	 */
	public Week(LocalDate date) {
		if(date == null) {
			throw new NullPointerException("Failed to create week. date must not be null.");
		}

		fromDate(date);
	}

	/**
	 * makes the {@link Week} object point to the next week to what it currently stores.
	 */
	public void increment(){
		var date = getDate().plusWeeks(1);
		fromDate(date);
	}

	/**
	 * makes the {@link Week} object point to the previous week to what it currently stores.
	 */
	public void decrement(){
		var date = getDate().minusWeeks(1);
		fromDate(date);
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#toString(java.lang.Object)
	 */
	@Override
	public String toString(){
		return Integer.valueOf(year).toString() + "_" + Byte.valueOf(calendarWeek).toString();
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}

		if (!(obj instanceof Week other)) {
			return false;
		}

		return this.calendarWeek == other.calendarWeek && this.year == other.year;
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#hashCode(java.lang.Object)
	 */
	@Override
	public int hashCode() {
		return toString().hashCode();
	}

	/**
	 * Returns the week-based year of this week.
	 *
	 * @return The year
	 */
	public int getYear(){
		return year;
	}

	/**
	 * Sets the week-based year of this week.
	 *
	 * @param year The year to set
	 */
	public void setYear(int year) {
		this.year = year;
	}

	/**
	 * Converts the week based year from a number to a {@link String} and returns it.
	 */
	public String getYearString(){
		return Integer.valueOf(year).toString();
	}

	/**
	 * Returns the calendar week number of this week.
	 *
	 * @return The calendar week number
	 */
	public byte getCalendarWeek(){
		return calendarWeek;
	}

	/**
	 * Sets the calendar week number of this week.
	 *
	 * @param calendarWeek The calendar week to set
	 */
	public void setCalendarWeek(byte calendarWeek) {
		this.calendarWeek = calendarWeek;
	}

	/**
	 * Converts the calendar week from a number to a {@link String} and returns it.
	 */
	public String getCalendarWeekString(){
		return Integer.valueOf(calendarWeek).toString();
	}

	/**
	 * Sets the week's calendar week and week based year from a {@link LocalDate}.
	 *
	 * @param date {@link LocalDate} from which the week is extracted and converted to calendar week and week based
	 * year. Must not be {@literal  null}
	 */
	public void fromDate(LocalDate date){
		if(date == null) {
			throw new NullPointerException("Failed to set week from date. date must not be null.");
		}

		WeekFields weekFields = WeekFields.ISO;

		year = date.get(weekFields.weekBasedYear());
		calendarWeek = (byte)date.get(weekFields.weekOfWeekBasedYear());
	}

	/**
	 * Converts the week's calendar week and week based year to a {@link LocalDate} and returns it.
	 *
	 * @return a {@link LocalDate} representing the date of monday of the week
	 */
	public LocalDate getDate() {
		WeekFields weekFields = WeekFields.ISO;

		return LocalDate
			.now()
			.withYear(year)
			.with(weekFields.weekOfWeekBasedYear(), calendarWeek)
			.with(weekFields.dayOfWeek(), 1);
	}

	/**
	 * Converts the week's calendar week and week based year as well as a day offset into the week to a {@link String}
	 * representing the date in dd.MM.yyyy format and returns it.
	 *
	 * @param dayOffset week day offset of which the date should be returned. an offset of 0 (min. value) means Monday
	 * and 6 (max. value) is Sunday.
	 * @return a {@link String} representing the date of monday of the week
	 */
	public String dateString(int dayOffset){
		if(dayOffset < 0 || dayOffset > 6) {
			throw new IllegalArgumentException("Failed to get date string of week. dayOffset must be between 0 and 6!");
		}

		return getDate().plusDays(dayOffset).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
	}
}
