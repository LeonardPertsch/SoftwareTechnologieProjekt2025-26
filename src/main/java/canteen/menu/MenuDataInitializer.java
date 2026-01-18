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
			new Dish("Pizza", "Pizza", Money.of(4.20, EURO), new ArrayList<>(List.of(Allergens.GLUTEN)), Dish.DishClassification.NOT_VEGETARIAN),
			new Dish("Spaghetti", "Spaghetti with tomato sauce and cheese", Money.of(1.23, EURO), new ArrayList<>(List.of(Allergens.GLUTEN)), Dish.DishClassification.VEGETARIAN),
			new Dish("Lasagne", "Lasagne", Money.of(13.37, EURO), new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS, Allergens.CRUSTACEANS)), Dish.DishClassification.VEGETARIAN),
			new Dish("Ramen", "Ramen", Money.of(2, EURO), new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS, Allergens.SESAME)), Dish.DishClassification.VEGAN)
		).forEach(menuManagement::saveDish);

		Dish pizzaDish = menuManagement.findDishByName("Pizza", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish spaghettiDish = menuManagement.findDishByName("Spaghetti", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish3 = menuManagement.findDishByName("Lasagne", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish4 = menuManagement.findDishByName("Ramen", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);

		Week week = new Week(LocalDate.now());

		for(int i = 0; i < 5; i++) {
			List.of(
				new MenuEntry(pizzaDish, new Day(1, week)),
				new MenuEntry(spaghettiDish, new Day(1, week)),
				new MenuEntry(dish3, new Day(1, week)),
				new MenuEntry(pizzaDish, new Day(2, week)),
				new MenuEntry(dish3, new Day(2, week)),
				new MenuEntry(dish4, new Day(2, week)),
				new MenuEntry(dish3, new Day(3, week)),
				new MenuEntry(spaghettiDish, new Day(3, week)),
				new MenuEntry(spaghettiDish, new Day(4, week)),
				new MenuEntry(dish4, new Day(4, week)),
				new MenuEntry(spaghettiDish, new Day(5, week)),
				new MenuEntry(dish3, new Day(5, week))
			).forEach(menuManagement::saveEntry);

			menuManagement.postMenu(week);

			week.increment();
		}
	}
}
