package kickstart.orders;

import kickstart.menu.Day;
import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import kickstart.menu.Week;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import kickstart.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MenuOrderTest {

	@Test
	void constructorStoresUserAndEntry() {
		User user = new User();
		Dish dish = new Dish("a", "b", Money.of(BigDecimal.TEN, "EUR"), new ArrayList<>(), false, false);
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder order = new MenuOrder(entry, user);

		assertThat(order.getUser()).isEqualTo(user);
		assertThat(order.getOrder()).isEqualTo(entry);
	}

	@Test
	void getServeDateDelegatesToEntryServeDate() {
		Dish dish = new Dish("a", "b", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), false, false);
		Day day = new Day(2, new Week(LocalDate.now()));
		MenuEntry entry = new MenuEntry(dish, day);

		MenuOrder order = new MenuOrder(entry, new User());

		assertThat(order.getServeDate()).isEqualTo(day.getDate());
	}

	@Test
	void identifierIsGenerated() {
		MenuOrder.MenuOrderIdentifier id1 = new MenuOrder.MenuOrderIdentifier();
		MenuOrder.MenuOrderIdentifier id2 = new MenuOrder.MenuOrderIdentifier();

		assertThat(id1).isNotEqualTo(id2);
		assertThat(id1.toString()).hasSizeGreaterThan(10);
	}

	@Test
	void identifierEqualityWorks() {
		UUID uuid = UUID.randomUUID();
		MenuOrder.MenuOrderIdentifier id1 = new MenuOrder.MenuOrderIdentifier(uuid);
		MenuOrder.MenuOrderIdentifier id2 = new MenuOrder.MenuOrderIdentifier(uuid);

		assertThat(id1).isEqualTo(id2);
		assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
	}
}
