package canteen.menu;

import canteen.time.Day;
import canteen.time.Week;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * AT0209 ADMIN: CREATE MENU (valid)
 */
class MenuEntryTest {

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void settersWorkCorrectly() {
		Dish initialDish = new Dish(
			"Initial",
			"Desc",
			Money.of(BigDecimal.TEN, "EUR"),
			new ArrayList<>(),
			Dish.DishClassification.NOT_VEGETARIAN
		);

		LocalDate today = LocalDate.now();
		Day initialDay = new Day(today);

		MenuEntry entry = new MenuEntry(initialDish, initialDay);

		Dish newDish = new Dish(
			"New Dish",
			"New Desc",
			Money.of(BigDecimal.valueOf(15), "EUR"),
			new ArrayList<>(),
			Dish.DishClassification.VEGETARIAN
		);
		entry.setDish(newDish);
		assertThat(entry.getDish()).isEqualTo(newDish);

		LocalDate tomorrow = today.plusDays(1);
		Day newDay = new Day(tomorrow);

		entry.setServeDay(newDay);

		assertThat(entry.getServeDay().getDate()).isEqualTo(tomorrow);
		assertThat(entry.getDate()).isEqualTo(tomorrow);
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void constructorThrowsExceptionForNullArguments() {
		Dish dish = new Dish(
			"Test Dish",
			"Desc",
			Money.of(BigDecimal.ONE, "EUR"),
			new ArrayList<>(),
			Dish.DishClassification.VEGETARIAN
		);

		Day day = new Day(1, new Week(LocalDate.now()));

		assertThatThrownBy(() -> new MenuEntry(null, day))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("dish must not be null");

		assertThatThrownBy(() -> new MenuEntry(dish, null))
			.isInstanceOf(NullPointerException.class)
			.hasMessageContaining("day must not be null");
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void equalsAndHashCodeWorkCorrectly() {
		Dish dish = new Dish(
			"Test",
			"Test",
			Money.of(BigDecimal.ONE, "EUR"),
			new ArrayList<>(),
			Dish.DishClassification.VEGETARIAN
		);
		Day day = new Day(1, new Week(LocalDate.now()));

		MenuEntry entry1 = new MenuEntry(dish, day);
		MenuEntry entry2 = new MenuEntry(dish, day);

		assertThat(entry1).isNotEqualTo(entry2);
		assertThat(entry1.hashCode()).isNotEqualTo(entry2.hashCode());

		assertThat(entry1).isEqualTo(entry1);
		assertThat(entry1.hashCode()).isEqualTo(entry1.hashCode());

		assertThat(entry1).isNotEqualTo(null);
		assertThat(entry1).isNotEqualTo(new Object());

		MenuEntry.MenuEntryIdentifier id1 = entry1.getId();
		MenuEntry.MenuEntryIdentifier id2 = entry2.getId();

		assertThat(id1).isNotEqualTo(id2);
		assertThat(id1).isEqualTo(id1);
		assertThat(id1).isNotEqualTo(null);
		assertThat(id1).isNotEqualTo(new Object());

		assertThat(id1.toString()).contains(id1.getIdentifier().toString());
	}
}