package kickstart.menu;

import java.util.ArrayList;
import java.util.List;

import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

@Component
@Order(10)
public class MenuDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(MenuDataInitializer.class);

	private final MenuManagement menuManagement;

	MenuDataInitializer(MenuManagement menuManagement) {

		Assert.notNull(menuManagement, "MenuManagement must not be null!");

		this.menuManagement = menuManagement;
	}

	@Override
	public void initialize() {

		LOG.info("Creating default menu entries");

		List.of(
			new Dish("Pizza", "Pizza", new ArrayList<>(List.of(Allergens.GLUTEN)), false, false),
			new Dish("Spaghetti", "Spaghetti with tomato sauce and cheese", new ArrayList<>(List.of(Allergens.GLUTEN)), true, false),
			new Dish("Dish3", "sdfsdfsdc", new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS, Allergens.CRUSTACEANS)), true, false),
			new Dish("Dish4", "sdfsdfsdc", new ArrayList<>(List.of(Allergens.GLUTEN, Allergens.EGGS, Allergens.SESAME)), false, true)
		).forEach(menuManagement::addDish);

		Dish pizzaDish = menuManagement.findDishByName("Pizza", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish spaghettiDish = menuManagement.findDishByName("Spaghetti", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish3 = menuManagement.findDishByName("Dish3", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);
		Dish dish4 = menuManagement.findDishByName("Dish4", Sort.by(Sort.Direction.DESC, "name")).stream().findFirst().orElse(null);

		List.of(
			new MenuEntry(pizzaDish, new Day(new Week(1, 2025), 1)),
			new MenuEntry(spaghettiDish, new Day(new Week(1, 2025), 1)),
			new MenuEntry(dish3, new Day(new Week(1, 2025), 1)),
			new MenuEntry(pizzaDish, new Day(new Week(1, 2025), 2)),
			new MenuEntry(dish3, new Day(new Week(1, 2025), 2)),
			new MenuEntry(dish4, new Day(new Week(1, 2025), 2)),
			new MenuEntry(dish3, new Day(new Week(1, 2025), 3)),
			new MenuEntry(spaghettiDish, new Day(new Week(1, 2025), 3))
		).forEach(menuManagement::addEntry);
	}
}
