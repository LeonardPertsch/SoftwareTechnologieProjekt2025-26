package kickstart.menu;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.Date;

public class Week {

	private byte calendarWeek;
	private int year;

	public Week(int calendarWeek, int year){
		this.calendarWeek = (byte)calendarWeek;
		this.year = year;
	}

	public Week(Date date) {
		fromDate(date);
	}

	public void increment(){
		if(calendarWeek < 51){
			calendarWeek++;
		}else{
			calendarWeek = 1;
			year++;
		}
	}

	public void decrement(){
		if(calendarWeek > 1){
			calendarWeek--;
		}else{
			calendarWeek = 51;
			year--;
		}
	}

	public String toString(){
		return Integer.valueOf(year).toString() + "_" + Byte.valueOf(calendarWeek).toString();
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

	public void fromDate(Date date){
		LocalDate localDate = date.toInstant()
			.atZone(ZoneId.systemDefault())
			.toLocalDate();

		WeekFields weekFields = WeekFields.ISO;

		year = localDate.get(weekFields.weekBasedYear());
		calendarWeek = (byte)localDate.get(weekFields.weekOfYear());
	}

	public Date getDate() {

		WeekFields weekFields = WeekFields.ISO;

		LocalDate localDate = LocalDate
			.now()
			.withYear(year)
			.with(weekFields.weekOfYear(), calendarWeek);

		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}
}
