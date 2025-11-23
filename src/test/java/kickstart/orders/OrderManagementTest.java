package kickstart.orders;

import kickstart.menu.Day;
import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import kickstart.menu.Week;
import kickstart.user.User;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.OrderManagement;
import org.springframework.data.util.Streamable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderManagementTest {

	private MenuOrderRepository repo;
	private MenuOrderManagement orderManagement;

	@BeforeEach
	void setup() {
		orderManagement = mock(MenuOrderManagement.class);
		repo = orderManagement.getRepository();
	}

	private Dish createDish() {
		return new Dish("x", "y", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), false, false);
	}

	private MenuOrder createOrder(User user, int dayIndex) {
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(dayIndex, new Week(LocalDate.now())));
		return new MenuOrder(user.getUserAccount(), entry);
	}

	@Test
	void addOrderStoresOrderIfNoConflict() {
		User user = new User();
		MenuOrder order = createOrder(user, 1);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.empty());

		orderManagement.save(order);

		verify(repo).save(order);
	}

	@Test
	void addOrderThrowsIfSameMenuEntryId() {
		User user = new User();
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder newOrder = new MenuOrder(user.getUserAccount(), entry);
		MenuOrder existing = new MenuOrder(user.getUserAccount(), entry);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> orderManagement.save(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("already exists");

		verify(repo, never()).save(any());
	}

	@Test
	void addOrderThrowsIfSameServeDate() {
		User user = new User();
		MenuOrder newOrder = createOrder(user, 1);
		MenuOrder existing = createOrder(user, 1);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> orderManagement.save(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("date");

		verify(repo, never()).save(any());
	}

	@Test
	void removeOrderDeletesMatchingEntry() {
		User user = new User();
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder existing = new MenuOrder(user.getUserAccount(), entry);
		MenuOrder target = new MenuOrder(user.getUserAccount(), entry);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.of(existing));

		orderManagement.delete(target);

		verify(repo).delete(existing);
	}

	@Test
	void removeOrderDoesNothingIfNotExisting() {
		User user = new User();
		MenuOrder target = createOrder(user, 1);
		MenuOrder other = createOrder(user, 2);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.of(other));

		orderManagement.delete(target);

		verify(repo, never()).delete(any());
	}

	@Test
	void hasOrderedReturnsTrueIfMatch() {
		User user = new User();
		MenuOrder existing = createOrder(user, 1);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.of(existing));

		boolean result = orderManagement.hasOrdered(user.getUserAccount(), existing.getOrder());

		assertThat(result).isTrue();
	}

	@Test
	void hasOrderedReturnsFalseIfNoMatch() {
		User user = new User();
		MenuOrder existing = createOrder(user, 1);
		MenuOrder lookup = createOrder(user, 2);

		when(orderManagement.findBy(user.getUserAccount())).thenReturn(Streamable.of(existing));

		boolean result = orderManagement.hasOrdered(user.getUserAccount(), lookup.getOrder());

		assertThat(result).isFalse();
	}
}
