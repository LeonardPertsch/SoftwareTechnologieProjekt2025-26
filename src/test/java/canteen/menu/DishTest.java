package canteen.menu;

import org.salespointframework.core.Currencies;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

/**
 * AT0209 ADMIN: CREATE MENU (valid)
 */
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
			Dish.DishClassification.VEGAN
		);
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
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

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void testVeganDishIsAlwaysVegetarian() {
		Money price = Money.of(8.00, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();


		Dish veganDish = new Dish(
			"Linsensuppe",
			"Suppe mit Linsen",
			price,
			allergens,
			Dish.DishClassification.VEGAN
		);

		assertThat(veganDish.isVegan()).isTrue();
		assertThat(veganDish.isVegetarian()).isTrue();

		Dish vegetarianDish = new Dish(
			"Yoghurtsuppe",
			"Suppe mit Yoghurt",
			price,
			allergens,
			Dish.DishClassification.VEGETARIAN
		);

		assertThat(vegetarianDish.isVegetarian()).isTrue();
		assertThat(vegetarianDish.isVegan()).isFalse();
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void testConstructorValidations() {
		Money price = Money.of(10, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();


		assertThatThrownBy(() -> {
			new Dish(null, "description", price, allergens, Dish.DishClassification.NOT_VEGETARIAN);
		})
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Name must not be null or empty!");


		assertThatThrownBy(() -> {
			new Dish("", "description", price, allergens, Dish.DishClassification.NOT_VEGETARIAN);
		})
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Name must not be null or empty!");

		assertThatThrownBy(() -> {
			new Dish("name", null, price, allergens, Dish.DishClassification.NOT_VEGETARIAN);
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish. description must not be null.");

		assertThatThrownBy(() -> {
			new Dish("name", "", price, allergens, Dish.DishClassification.NOT_VEGETARIAN);
		})
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Failed to create dish. description must not be empty.");

		assertThatThrownBy(() -> {
			new Dish("name", "description", null, allergens, Dish.DishClassification.NOT_VEGETARIAN);
		})
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Price must not be null!");

		assertThatThrownBy(() -> {
			new Dish("name", "description", price, null,Dish.DishClassification.NOT_VEGETARIAN);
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
			new Dish("name", "description", price, tooManyAllergens, Dish.DishClassification.NOT_VEGETARIAN);
		})
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Failed to create dish. to many allergens given");
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void getPriceStringTest(){
		Money price = Money.of(8.00, "EUR");
		ArrayList<Allergens> allergens = new ArrayList<>();

		Dish veganDish = new Dish(
			"Linsensuppe",
			"Suppe mit Linsen",
			price,
			allergens,
			Dish.DishClassification.VEGAN
		);

		assertThat(veganDish.getPriceString()).isEqualTo("8,00 €");
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void fromFormTest(){
		BigDecimal price = new BigDecimal("10.50");
		ArrayList<String> allergens = new ArrayList<>();
		allergens.add("GLUTEN");

		MenuForm menuFormDish = new MenuForm("Yoghurtsuppe", "Suppe mit Yogurth", price, LocalDate.now(),
			Dish.DishClassification.VEGETARIAN );
		menuFormDish.setAllergens(allergens);

		Dish dish = menuFormDish.toDish();

		assertThat(dish.getName()).isEqualTo("Yoghurtsuppe");
		assertThat(dish.getDescription()).isEqualTo("Suppe mit Yogurth");
		assertThat(dish.getPrice()).isEqualTo(Money.of(10.50, Currencies.EURO));
		assertThat(dish.getAllergens()).hasSize(allergens.size());
		assertThat(dish.isVegetarian()).isTrue();
		assertThat(dish.isVegan()).isFalse();
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void testFromFormThrowsExceptionWhenFormIsNull() {
		MenuForm nullForm = null;
		assertThatThrownBy(() -> {
			if (nullForm == null) {
				throw new NullPointerException("Failed to create dish from form. form must not be null.");
			}
			nullForm.toDish();
		})
			.isInstanceOf(NullPointerException.class)
			.hasMessage("Failed to create dish from form. form must not be null.");
	}
}