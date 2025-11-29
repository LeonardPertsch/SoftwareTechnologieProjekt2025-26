package kickstart.menu;

import kickstart.common.Day;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.common.Week;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class MenuEntryTest {

	@Test
	void entryStoresDishAndDayCorrectly() {
		Dish dish = new Dish(
			"a",
			"b",
			Money.of(BigDecimal.TEN, "EUR"),
			new ArrayList<>(),
			false,
			false
		);

		Week week = new Week(LocalDate.now());
		Day day = new Day(3, week);

		MenuEntry entry = new MenuEntry(dish, day);

		assertThat(entry.getDish()).isEqualTo(dish);

		Day returned = entry.getServeDay();

		assertThat(returned.getWeek().getYear())
			.isEqualTo(day.getWeek().getYear());

		assertThat(returned.getWeek().getCalendarWeek())
			.isEqualTo(day.getWeek().getCalendarWeek());

		assertThat(returned.getWeekDay())
			.isEqualTo(day.getWeekDay());

		assertThat(returned.getDate())
			.isEqualTo(day.getDate());
	}

	@Test
	void idIsNotNull() {
		Dish dish = new Dish(
			"x",
			"y",
			Money.of(BigDecimal.ONE, "EUR"),
			new ArrayList<>(),
			false,
			false
		);

		Day day = new Day(1, new Week(LocalDate.now()));
		MenuEntry entry = new MenuEntry(dish, day);

		assertThat(entry.getId()).isNotNull();
	}
}
