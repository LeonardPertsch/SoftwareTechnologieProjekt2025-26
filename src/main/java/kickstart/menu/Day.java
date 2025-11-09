package kickstart.menu;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.Date;

public class Day {

	private Week week;
	private byte weekDay;

	public Day(Week week, int weekDay) {
		this.week = week;
		this.weekDay = (byte)weekDay;
	}

	public Day(Date date) {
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

	public void fromDate(Date date){
		LocalDate localDate = date.toInstant()
			.atZone(ZoneId.systemDefault())
			.toLocalDate();

		WeekFields weekFields = WeekFields.ISO;

		week.fromDate(date);
		weekDay = (byte)localDate.get(weekFields.dayOfWeek());
	}

	public Date getDate() {

		WeekFields weekFields = WeekFields.ISO;

		LocalDate localDate = LocalDate
			.now()
			.withYear(week.getYear())
			.with(weekFields.weekOfYear(), week.getCalendarWeek())
			.with(weekFields.dayOfWeek(), weekDay);

		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}
}
