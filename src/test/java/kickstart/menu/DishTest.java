package kickstart.menu;

import kickstart.menu.Allergens;
import kickstart.menu.Dish;
import org.salespointframework.core.Currencies;
import kickstart.menu.MenuForm;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

public class DishTest{

	private Dish createValidDish() {
		Money price = Money.of(1.50, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();
		allergens.add(Allergens.GLUTEN);

		return new Dish(
			"Linsensuppe",
			"Suppe mit Linsen",
			price,
			allergens,
			true, // vegetarian
			true  // vegan
		);
	}

	@Test
	void testDishCreationSuccessfully() {
		Dish dish = createValidDish();

		assertThat(dish.getName()).isEqualTo("Linsensuppe");
		assertThat(dish.getDescription()).isEqualTo("Suppe mit Linsen");
		assertThat(dish.getPrice()).isEqualTo(Money.of(1.50, "EUR"));
		assertThat(dish.isVegetarian()).isTrue();
		assertThat(dish.isVegan()).isTrue();

		assertThat(dish.getAllergens())
			.hasSize(1)
			.contains(Allergens.GLUTEN);

		assertThat(dish.getId()).isNotNull();
	}

	@Test
	void testVeganDishIsAlwaysVegetarian() {
		Money price = Money.of(8.00, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();


		Dish veganDish = new Dish(
			"Linsensuppe",
			"Suppe mit Linsen",
			price,
			allergens,
			false,
			true
		);

		assertThat(veganDish.isVegan()).isTrue();
		assertThat(veganDish.isVegetarian()).isTrue();

		Dish vegetarianDish = new Dish(
			"Yoghurtsuppe",
			"Suppe mit Yoghurt",
			price,
			allergens,
			true,
			false
		);

		assertThat(vegetarianDish.isVegetarian()).isTrue();
		assertThat(vegetarianDish.isVegan()).isFalse();
	}

	@Test
	void testConstructorValidations() {
		Money price = Money.of(10, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();


		assertThatThrownBy(() -> {
			new Dish(null, "description", price, allergens, false, false);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. name must not be null.");


		assertThatThrownBy(() -> {
			new Dish("", "description", price, allergens, false, false);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. name must not be empty.");

		assertThatThrownBy(() -> {
			new Dish("name", null, price, allergens, false, false);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. description must not be null.");

		assertThatThrownBy(() -> {
			new Dish("name", "", price, allergens, false, false);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. description must not be empty.");

		assertThatThrownBy(() -> {
			new Dish("name", "description", null, allergens, false, false);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. price must not be null.");

		assertThatThrownBy(() -> {
			new Dish("name", "description", price, null, false, false);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. allergens must not be null.");

		ArrayList<Allergens> tooManyAllergens = new ArrayList<>();
		int totalAllergenTypes = Allergens.values().length;
		Allergens oneValidAllergen = Allergens.GLUTEN;
		for (int i = 0; i <= totalAllergenTypes; i++) {
			tooManyAllergens.add(oneValidAllergen);
		}
		assertThatThrownBy(() -> {
			new Dish("name", "description", price, tooManyAllergens, false, false);
		})
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Failed to create dish. to many allergens given");
	}

	@Test
	void getPriceStringTest(){
		Money price = Money.of(8.00, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();

		Dish veganDish = new Dish(
			"Linsensuppe",
			"Suppe mit Linsen",
			price,
			allergens,
			false,
			true
		);

		assertThat(veganDish.getPriceString()).isEqualTo("8,00 €");
	}

	@Test
	void fromFormTest(){
		BigDecimal price = new BigDecimal("10.50");
		ArrayList<String> allergens = new ArrayList<>();
		allergens.add("GLUTEN");
		Dish dish = new Dish();
		MenuForm menuFormDish = new MenuForm("Yoghurtsuppe", "Suppe mit Yogurth", price, LocalDate.now(), true, false );
		menuFormDish.setAllergens(allergens);
		dish.fromForm(menuFormDish);
		assertThat(dish.getName()).isEqualTo("Yoghurtsuppe");
		assertThat(dish.getDescription()).isEqualTo("Suppe mit Yogurth");
		assertThat(dish.getPrice()).isEqualTo(Money.of(10.50, Currencies.EURO));
		assertThat(dish.getAllergens()).hasSize(allergens.size());
		assertThat(dish.isVegetarian()).isTrue();
		assertThat(dish.isVegan()).isFalse();
	}

	@Test
	void testFromFormThrowsExceptionWhenFormIsNull() {
		Dish dish = new Dish();
		assertThatThrownBy(() -> {
			dish.fromForm(null);
		})
		.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish from form. form must not be null.");
	}

	@Test
	void DishIdentifierTest(){
		UUID uuid1 = UUID.randomUUID();
		Dish.DishIdentifier identifier1 = new Dish.DishIdentifier(uuid1);
		Dish.DishIdentifier identifier2 = new Dish.DishIdentifier(uuid1);
		Dish.DishIdentifier id3 = new Dish.DishIdentifier(UUID.randomUUID());
		assertThat(identifier1.equals(identifier2)).isTrue();
		assertThat(identifier1.equals(id3)).isFalse();
		assertThat(identifier1.equals(null)).isFalse();
		assertThat(identifier1.equals(identifier1)).isTrue();
	}
}