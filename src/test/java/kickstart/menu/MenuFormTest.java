package kickstart.menu;

import kickstart.common.*;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class MenuFormTest {

	@Test
	void toDishConvertsCorrectly() {
		MenuForm form = new MenuForm(
			"Name", "Desc", BigDecimal.TEN, LocalDate.now(), true, false
		);

		ArrayList<String> allergens = new ArrayList<>();
		allergens.add("GLUTEN");
		form.setAllergens(allergens);

		Dish dish = form.toDish();

		assertThat(dish.getName()).isEqualTo("Name");
		assertThat(dish.getDescription()).isEqualTo("Desc");
		assertThat(dish.getAllergens()).hasSize(1);
	}

	@Test
	void fromEntryCopiesValues() {
		Dish dish = new Dish(
			"TestDish",
			"d",
			Money.of(BigDecimal.TEN, "EUR"),
			new ArrayList<>(),
			false,
			false
		);

		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuForm form = new MenuForm("", "", BigDecimal.ONE, LocalDate.now(), false, false);
		form.fromEntry(entry);

		assertThat(form.getName()).isEqualTo("TestDish");
		assertThat(form.getDescription()).isEqualTo("d");
		assertThat(form.getPrice()).isEqualByComparingTo(BigDecimal.TEN);  // FIXED
		assertThat(form.getServeDate()).isEqualTo(entry.getDate());
	}
}
