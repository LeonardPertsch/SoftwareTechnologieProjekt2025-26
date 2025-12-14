package canteen.time;

import org.salespointframework.time.BusinessTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;

@Service
public class TimeManagement {

	private static BusinessTime businessTime;

	@Autowired
	public TimeManagement(BusinessTime businessTime) {
		TimeManagement.businessTime = businessTime;
	}

	/**
	 * Checks if the current date is within the order deadline from the given date (at least 2 weeks before monday of
	 * the week the given date is in)
	 *
	 * @param date date where the ordered dish will be served
	 * @return true, if the current date is in the order deadline from the given date
	 */
	public static boolean inOrderDeadline(LocalDate date) {
		LocalDate currentWeek = weekStart(LocalDate.from(businessTime.getTime()));

		return weekStart(date).isAfter(currentWeek.plusWeeks(2));
	}

	/**
	 * Returns the calendar week number of the given date
	 *
	 * @param date date for which the calendar week number should be returned
	 * @return he calendar week number of the given date
	 */
	public static int calendarWeek(LocalDate date){
		if(date == null) {
			throw new NullPointerException("date must not be null.");
		}

		WeekFields weekFields = WeekFields.ISO;
		return date.get(weekFields.weekOfWeekBasedYear());
	}

	/**
	 * Returns the date of the monday of the week the given date is in
	 *
	 * @param date date for which's week's monday date gets returned
	 * @return the date of monday of the week the given date is in
	 */
	public static LocalDate weekStart(LocalDate date){
		if(date == null) {
			throw new NullPointerException("date must not be null.");
		}

		return date.with(DayOfWeek.MONDAY);
	}

	/**
	 * Returns a string representation of the given {@link LocalDate} in dd.MM.yyyy format
	 *
	 * @param date {@link LocalDate} for which the string representation gets returned
	 * @return string representation of the given {@link LocalDate} in dd.MM.yyyy format
	 */
	public static String dateString(LocalDate date){
		if(date == null) {
			throw new NullPointerException("date must not be null.");
		}

		return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
	}

	public static BusinessTime getBusinessTime() {
		return businessTime;
	}

	public static LocalDate getCurrentDate(){ return businessTime.getTime().toLocalDate(); }

	@EventListener
	void on(BusinessTime.DayHasPassed event) {
		System.out.println("day passed");
	}

	@EventListener
	void on(BusinessTime.MonthHasPassed event) {
		System.out.println("month passed");
	}
}
