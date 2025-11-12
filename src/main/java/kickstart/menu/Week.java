package kickstart.menu;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;

public class Week {

	private byte calendarWeek;
	private int year;

	public Week(int calendarWeek, int year){
		this.calendarWeek = (byte)calendarWeek;
		this.year = year;
	}

	public Week(LocalDate date) {
		fromDate(date);
	}

	public void increment(){
		var date = getDate().plusWeeks(1);
		fromDate(date);
	}

	public void decrement(){
		var date = getDate().minusWeeks(1);
		fromDate(date);
	}

	@Override
	public String toString(){
		return Integer.valueOf(year).toString() + "_" + Byte.valueOf(calendarWeek).toString();
	}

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

	@Override
	public int hashCode() {
		return toString().hashCode();
	}

	public int getYear(){

		return year;
	}

	public String getYearString(){
		return Integer.valueOf(year).toString();
	}

	public byte getCalendarWeek(){

		return calendarWeek;
	}

	public String getCalendarWeekString(){
		return Integer.valueOf(calendarWeek).toString();
	}

	public void fromDate(LocalDate date){
		WeekFields weekFields = WeekFields.ISO;

		year = date.get(weekFields.weekBasedYear());
		calendarWeek = (byte)date.get(weekFields.weekOfWeekBasedYear());
	}

	public LocalDate getDate() {

		WeekFields weekFields = WeekFields.ISO;

		return LocalDate
			.now()
			.withYear(year)
			.with(weekFields.weekOfWeekBasedYear(), calendarWeek)
			.with(weekFields.dayOfWeek(), 1);
	}

	public String dateString(int dayOffset){
		return getDate().plusDays(dayOffset).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
	}
}
