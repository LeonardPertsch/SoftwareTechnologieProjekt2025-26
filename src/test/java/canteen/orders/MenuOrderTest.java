package canteen.orders;

import canteen.time.Day;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.time.Week;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * AT0100 ORDER DISH
 * AT0120 COLLECT DISH WITH CHIP CARD
 */
class MenuOrderTest {

	/**
	 * AT0100 ORDER DISH
	 */
	@Test
	void constructorStoresUserDishAndDate() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		Dish dish = new Dish("a", "b", Money.of(BigDecimal.TEN, "EUR"), new ArrayList<>(), Dish.DishClassification.NOT_VEGETARIAN);
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder order = new MenuOrder(acc, entry);

		assertThat(order.getUserAccountIdentifier()).isEqualTo(acc.getId());
		assertThat(order.getDish()).isEqualTo(entry.getDish());
		assertThat(order.getServeDate()).isEqualTo(entry.getDate());
	}

	/**
	 * AT0100 ORDER DISH
	 * AT0120 COLLECT DISH WITH CHIP CARD
	 */
	@Test
	void getServeDateDelegatesToEntryServeDate() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		Dish dish = new Dish("a", "b", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), Dish.DishClassification.NOT_VEGETARIAN);
		Day day = new Day(2, new Week(LocalDate.now()));
		MenuEntry entry = new MenuEntry(dish, day);

		MenuOrder order = new MenuOrder(acc, entry);

		assertThat(order.getServeDate()).isEqualTo(day.getDate());
	}
}
