package canteen.time;

import jakarta.annotation.PostConstruct;
import org.salespointframework.time.BusinessTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.Scanner;

/**
 * Service class for managing and querying business time in the canteen application.
 * Provides utility methods for date calculations, week handling, and order deadline checks.
 */
@Service
public class TimeManagement{

	private static BusinessTime businessTime;

	/**
	 * Constructs a TimeManagement instance with the specified business time.
	 *
	 * @param businessTime The business time instance to use for time-related operations
	 */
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

	/**
	 * Returns the current business time instance.
	 *
	 * @return The business time instance
	 */
	public static BusinessTime getBusinessTime() {
		return businessTime;
	}

	/**
	 * Returns the current date according to the business time.
	 *
	 * @return The current business date
	 */

	public static LocalDate getCurrentDate(){ return businessTime.getTime().toLocalDate(); }

	/**
	 * Event listener that is triggered when a business day has passed.
	 * Logs a message to the console.
	 *
	 * @param event The day has passed event
	 */
	@EventListener
	void on(BusinessTime.DayHasPassed event) {
		System.out.println("day passed");
	}

	/**
	 * Event listener that is triggered when a business month has passed.
	 * Logs a message to the console.
	 *
	 * @param event The month has passed event
	 */
	@EventListener
	void on(BusinessTime.MonthHasPassed event) {
		System.out.println("month passed");
	}

	/**
	 * listens to command line inputs on a separate thread allowing time manipulation commands to work
	 */
	@PostConstruct
	public void listenToCommandLine() {
		// Nicht im Test-Modus starten
		if (System.getProperty("surefire.test.class.path") != null) {
			return;
		}

		Thread thread = new Thread(() -> {
			Scanner scanner = new Scanner(System.in);
			while (!Thread.currentThread().isInterrupted()) {
				try {
					String line = scanner.nextLine();
					manipulateTime(line);
				} catch (Exception e) {
					break;
				}
			}
			scanner.close();
		});
		thread.setDaemon(true);
		thread.start();
	}

	/**
	 * Allows manipulation of {@link BusinessTime} with a String command starting with "date"
	 * commands:
	 * 	date reset (resets the business time to the actual date)
	 * 	date +n (adds n days to the business time)
	 * 	date -n (subtracts n days from the business time)
	 * 	date dd.MM.yyyy (sets the business time to the specified date)
	 *
	 * @param command command string
	 */
	private void manipulateTime(String command){
		if(command.startsWith("date") && TimeManagement.getBusinessTime() != null) {
			String dateString;
			try {
				dateString = command.split(" ")[1].trim();
			}catch(ArrayIndexOutOfBoundsException e) {
				System.out.println("missing argument");
				return;
			}

			// reset business time to real time
			if(dateString.equals("reset")) {
				TimeManagement.getBusinessTime().reset();
				System.out.println("date reset");
			}
			// add n days to business time
			else if(dateString.startsWith("+")) {
				try {
					long days = Integer.parseInt(dateString.substring(1));
					TimeManagement.getBusinessTime().forward(Duration.ofDays(days));

					System.out.println("added " + days + " days");
				} catch (NumberFormatException e) {
					System.out.println("invalid number");
				}
			}
			// subtract n days from business time
			else if(dateString.startsWith("-")) {
				try {
					long days = -Integer.parseInt(dateString.substring(1));
					TimeManagement.getBusinessTime().forward(Duration.ofDays(days));

					System.out.println("subtracted " + -days + " days");
				} catch (NumberFormatException e) {
					System.out.println("invalid number");
				}
			}
			// set business time to specified date
			else {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
				formatter = formatter.withLocale(Locale.GERMANY);
				try {
					LocalDate date = LocalDate.parse(dateString, formatter);

					TimeManagement.getBusinessTime().forward(
						Duration.between(TimeManagement.getCurrentDate().atStartOfDay(), date.atStartOfDay()));
					System.out.println("set date to " + date);
				} catch (DateTimeParseException e) {
					System.out.println("invalid date");
				}
			}
		}
	}
}
