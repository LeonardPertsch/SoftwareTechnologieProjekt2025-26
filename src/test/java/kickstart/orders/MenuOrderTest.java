package kickstart.orders;

import kickstart.menu.Day;
import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import kickstart.menu.Week;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import kickstart.user.User;
import org.salespointframework.useraccount.UserAccount;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class MenuOrderTest {

	@Test
	void constructorStoresUserAndEntry() {
		UserAccount acc = mock(UserAccount.class);
		Dish dish = new Dish("a", "b", Money.of(BigDecimal.TEN, "EUR"), new ArrayList<>(), false, false);
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder order = new MenuOrder(acc, entry);

		assertThat(order.getUserAccountIdentifier()).isEqualTo(acc.getId());
		assertThat(order.getOrder()).isEqualTo(entry);
	}

	@Test
	void getServeDateDelegatesToEntryServeDate() {
		UserAccount acc = mock(UserAccount.class);
		Dish dish = new Dish("a", "b", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), false, false);
		Day day = new Day(2, new Week(LocalDate.now()));
		MenuEntry entry = new MenuEntry(dish, day);

		MenuOrder order = new MenuOrder(acc, entry);

		assertThat(order.getServeDate()).isEqualTo(day.getDate());
	}
}
