package canteen.menu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import canteen.time.Day;
import canteen.time.Week;
import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import static org.salespointframework.core.Currencies.*;

/**
 * A class used to automatically initialize the menu with some sample entries.
 */
@Component
@Order(10)
@Profile("!test")
public class MenuDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(MenuDataInitializer.class);

	private final MenuManagement menuManagement;

	/**
	 * Constructs a MenuDataInitializer with the required menu management.
	 *
	 * @param menuManagement the menu management service for initializing menu data
	 */
	MenuDataInitializer(MenuManagement menuManagement) {

		Assert.notNull(menuManagement, "MenuManagement must not be null!");

		this.menuManagement = menuManagement;
	}

	/**
	 * Called on program start.
	 * Initializes the menu with some sample entries.
	 */
	@Override
	public void initialize() {

		LOG.info("Creating default menu entries");

		List.of(
			new Dish("Salami Pizza", "Pizza mit Salamischeiben, Tomatensoße und Mozarella-Käse",
				Money.of(4.20, EURO), new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS, Allergens.MILK)),
				Dish.DishClassification.NOT_VEGETARIAN),
			new Dish("Spaghetti mit Tomatensoße und Käse", "Spaghetti mit Tomatensoße aus Tomaten aus der Region und geriebenen Käse",
				Money.of(1.23, EURO), new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS)), Dish.DishClassification.VEGETARIAN),
			new Dish("Schnitzel Wiener Art", "Schnitzel Wiener Art mit Bratkartoffeln", Money.of(13.37, EURO),
				new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS)), Dish.DishClassification.NOT_VEGETARIAN),
			new Dish("Vegane Falafel-Bowl", "Falafel mit Hummus, Quinoa, frischem Gemüse und Tahini-Dressing",
				Money.of(5, EURO), new ArrayList<>(List.of(Allergens.SESAME)), Dish.DishClassification.VEGAN),
			new Dish("Käsespätzle", "Hausgemachte Spätzle mit Bergkäse und Röstzwiebeln",
				Money.of(7.3, EURO), new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS, Allergens.MILK)), Dish.DishClassification.VEGETARIAN),
			new Dish("Rinderfilet mit Kräuterbutter", "Zartes Rinderfilet, gebraten, serviert mit Rosmarinkartoffeln und Kräuterbutter",
				Money.of(5, EURO), new ArrayList<>(List.of(Allergens.MILK)), Dish.DishClassification.NOT_VEGETARIAN),
			new Dish("Vegane Linsen-Bolognese", "Linsen-Bolognese mit Spaghetti und frischen Kräutern",
				Money.of(6, EURO), new ArrayList<>(List.of(Allergens.GLUTEN)), Dish.DishClassification.VEGAN),
			new Dish("Vegetarischer Flammkuchen", "Flammkuchen mit Crème fraîche, Lauch und Bergkäse",
				Money.of(6, EURO), new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.MILK)), Dish.DishClassification.VEGETARIAN)
		).forEach(menuManagement::saveDish);

		Dish dish1 = menuManagement.findDishByName("Salami Pizza", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish2 = menuManagement.findDishByName("Spaghetti mit Tomatensoße und Käse", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish3 = menuManagement.findDishByName("Schnitzel Wiener Art", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish4 = menuManagement.findDishByName("Vegane Falafel-Bowl", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish5 = menuManagement.findDishByName("Käsespätzle", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish6 = menuManagement.findDishByName("Rinderfilet mit Kräuterbutter", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish7 = menuManagement.findDishByName("Vegane Linsen-Bolognese", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish8 = menuManagement.findDishByName("Vegetarischer Flammkuchen", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);

		Week week = new Week(LocalDate.now());

		for(int i = 0; i < 5; i++) {
			List.of(
				new MenuEntry(dish1, new Day(1, week)),
				new MenuEntry(dish2, new Day(1, week)),
				new MenuEntry(dish3, new Day(1, week)),
				new MenuEntry(dish4, new Day(2, week)),
				new MenuEntry(dish7, new Day(2, week)),
				new MenuEntry(dish5, new Day(2, week)),
				new MenuEntry(dish6, new Day(3, week)),
				new MenuEntry(dish8, new Day(3, week)),
				new MenuEntry(dish2, new Day(4, week)),
				new MenuEntry(dish1, new Day(4, week)),
				new MenuEntry(dish4, new Day(5, week)),
				new MenuEntry(dish3, new Day(5, week))
			).forEach(menuManagement::saveEntry);

			menuManagement.postMenu(week);

			week.increment();
		}
	}
}
