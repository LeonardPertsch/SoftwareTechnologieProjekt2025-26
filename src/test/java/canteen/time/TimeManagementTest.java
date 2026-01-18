package canteen.time;

import canteen.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TimeManagementTest {

	BusinessTime businessTime = mock(BusinessTime.class);

	TimeManagement timeManagement = new TimeManagement(businessTime);

	@BeforeEach
	void setUp() {
		when(businessTime.getTime()).thenReturn(LocalDateTime.now());
	}

	@Test
	void calendarWeekThrowsIfDateIsNull(){
		assertThatThrownBy(() -> TimeManagement.calendarWeek(null))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("date must not be null");
	}

	@Test
	void calendarWeekReturnsCorrectValue(){
		int week = TimeManagement.calendarWeek(LocalDate.of(2025, 12, 28));
		assertThat(week).isEqualTo(52);
		week = TimeManagement.calendarWeek(LocalDate.of(2025, 12, 29));
		assertThat(week).isEqualTo(1);
		week = TimeManagement.calendarWeek(LocalDate.of(2026, 1, 4));
		assertThat(week).isEqualTo(1);
		week = TimeManagement.calendarWeek(LocalDate.of(2026, 1, 5));
		assertThat(week).isEqualTo(2);
	}

	@Test
	void weekStartThrowsIfDateIsNull(){
		assertThatThrownBy(() -> TimeManagement.weekStart(null))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("date must not be null");
	}

	@Test
	void dateStringThrowsIfDateIsNull(){
		assertThatThrownBy(() -> TimeManagement.dateString(null))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("date must not be null");
	}

	@Test
	void dateStringReturnsCorrectValue(){
		String dateString = TimeManagement.dateString(LocalDate.of(2026, 6, 15));
		assertThat(dateString).isEqualTo("15.06.2026");
	}

	@Test
	void manipulateTimeInvalidCommand(){
		ByteArrayOutputStream outStream= new ByteArrayOutputStream();
		System.setOut(new PrintStream(outStream));

		timeManagement.manipulateTime("e");

		assertThat(outStream.toString()).contains("invalid command");
	}

	@Test
	void manipulateTimeMissingArgument(){
		ByteArrayOutputStream outStream= new ByteArrayOutputStream();
		System.setOut(new PrintStream(outStream));

		timeManagement.manipulateTime("date");

		assertThat(outStream.toString()).contains("missing argument");
	}

	@Test
	void manipulateTimeCallsRightMethods(){
		ByteArrayOutputStream outStream= new ByteArrayOutputStream();
		System.setOut(new PrintStream(outStream));

		timeManagement.manipulateTime("date reset");
		assertThat(outStream.toString()).contains("date reset");
		outStream.reset();

		timeManagement.manipulateTime("date +3");
		assertThat(outStream.toString()).contains("added 3 days");
		outStream.reset();

		timeManagement.manipulateTime("date -2");
		assertThat(outStream.toString()).contains("subtracted 2 days");
		outStream.reset();

		timeManagement.manipulateTime("date +e");
		assertThat(outStream.toString()).contains("invalid number");
		outStream.reset();

		timeManagement.manipulateTime("date -e");
		assertThat(outStream.toString()).contains("invalid number");
		outStream.reset();

		timeManagement.manipulateTime("date 01.02.2026");
		assertThat(outStream.toString()).contains("set date to 2026-02-01");
		outStream.reset();

		verify(businessTime, times(1)).reset();
		verify(businessTime, times(3)).forward(any());
	}
}
