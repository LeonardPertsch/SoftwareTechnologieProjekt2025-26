package canteen.time;

import org.salespointframework.time.BusinessTime;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;

@Service
public class TimeManagement {

	private static BusinessTime businessTime;

	public TimeManagement(BusinessTime businessTime) {
		TimeManagement.businessTime = businessTime;
	}

	public static boolean inOrderDeadline(LocalDate date) {
		LocalDate currentWeek = weekStart(LocalDate.from(businessTime.getTime()));

		return weekStart(date).isAfter(currentWeek.plusWeeks(2));
	}

	public static int calendarWeek(LocalDate date){
		if(date == null) throw new NullPointerException("date must not be null.");

		WeekFields weekFields = WeekFields.ISO;
		return date.get(weekFields.weekOfWeekBasedYear());
	}

	public static LocalDate weekStart(LocalDate date){
		if(date == null) throw new NullPointerException("date must not be null.");

		return date.with(DayOfWeek.MONDAY);
	}

	/**
	 * Returns a string representation of the given {@link LocalDate} in dd.MM.yyyy format
	 *
	 * @param date {@link LocalDate} for which the string representation gets returned
	 * @return string representation of the given {@link LocalDate} in dd.MM.yyyy format
	 */
	public static String dateString(LocalDate date){
		if(date == null) throw new NullPointerException("date must not be null.");

		return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
	}

	public static BusinessTime getBusinessTime() {
		return businessTime;
	}

	@EventListener
	void on(BusinessTime.DayHasPassed event) {
		System.out.println("day passed");
	}

	@EventListener
	void on(BusinessTime.MonthHasPassed event) {
		System.out.println("month passed");
	}
}
