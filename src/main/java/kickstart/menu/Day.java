package kickstart.menu;

import java.time.LocalDate;
import java.time.temporal.WeekFields;

public class Day {

	private Week week;
	private byte weekDay;

	public Day(int weekDay, Week week) {
		this.weekDay = (byte)weekDay;
		this.week = week;
	}

	public Day(LocalDate date) {
		fromDate(date);
	}

	public Day() {

	}

	public Week getWeek() {
		return week;
	}

	public byte getWeekDay() {
		return weekDay;
	}

	public void fromDate(LocalDate date){
		WeekFields weekFields = WeekFields.ISO;

		week = new Week(date);
		weekDay = (byte)date.get(weekFields.dayOfWeek());
	}

	public LocalDate getDate() {

		WeekFields weekFields = WeekFields.ISO;

		return LocalDate
			.now()
			.withYear(week.getYear())
			.with(weekFields.weekOfYear(), week.getCalendarWeek())
			.with(weekFields.dayOfWeek(), weekDay);
	}
}
