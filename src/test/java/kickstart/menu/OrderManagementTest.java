package kickstart.menu;

import kickstart.user.User;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.util.Streamable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderManagementTest {

	private MenuOrderRepository repo;
	private OrderManagement orderManagement;

	@BeforeEach
	void setup() {
		repo = mock(MenuOrderRepository.class);
		orderManagement = new OrderManagement(repo);
	}

	private Dish createDish() {
		return new Dish("x", "y", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), false, false);
	}

	private MenuOrder createOrder(User user, int dayIndex) {
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(dayIndex, new Week(LocalDate.now())));
		return new MenuOrder(entry, user);
	}

	@Test
	void addOrderStoresOrderIfNoConflict() {
		User user = new User();
		MenuOrder order = createOrder(user, 1);

		when(repo.findByUser(user)).thenReturn(Streamable.empty());

		orderManagement.addOrder(order);

		verify(repo).save(order);
	}

	@Test
	void addOrderThrowsIfSameMenuEntryId() {
		User user = new User();
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder newOrder = new MenuOrder(entry, user);
		MenuOrder existing = new MenuOrder(entry, user);

		when(repo.findByUser(user)).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> orderManagement.addOrder(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("already exists");

		verify(repo, never()).save(any());
	}

	@Test
	void addOrderThrowsIfSameDate() {
		User user = new User();
		MenuOrder newOrder = createOrder(user, 1);
		MenuOrder existing = createOrder(user, 1);

		// make same date
//		when(existing.getDate()).thenReturn(newOrder.getDate());
		when(repo.findByUser(user)).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> orderManagement.addOrder(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("date");

		verify(repo, never()).save(any());
	}

	@Test
	void removeOrderDeletesMatchingEntry() {
		User user = new User();
//		MenuOrder existing = createOrder(user, 1);
//		MenuOrder target = createOrder(user, 1);

		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder existing = new MenuOrder(entry, user);
		MenuOrder target = new MenuOrder(entry, user);

		when(repo.findByUser(user)).thenReturn(Streamable.of(existing));

		orderManagement.removeOrder(target);

		verify(repo).delete(existing);
	}

	@Test
	void removeOrderDoesNothingIfNotExisting() {
		User user = new User();
		MenuOrder target = createOrder(user, 1);
		MenuOrder other = createOrder(user, 2);

		when(repo.findByUser(user)).thenReturn(Streamable.of(other));

		orderManagement.removeOrder(target);

		verify(repo, never()).delete(any());
	}

	@Test
	void hasOrderedReturnsTrueIfMatch() {
		User user = new User();
		MenuOrder existing = createOrder(user, 1);

		when(repo.findByUser(user)).thenReturn(Streamable.of(existing));

		boolean result = orderManagement.hasOrdered(user, existing.getOrder());

		assertThat(result).isTrue();
	}

	@Test
	void hasOrderedReturnsFalseIfNoMatch() {
		User user = new User();
		MenuOrder existing = createOrder(user, 1);
		MenuOrder lookup = createOrder(user, 2);

		when(repo.findByUser(user)).thenReturn(Streamable.of(existing));

		boolean result = orderManagement.hasOrdered(user, lookup.getOrder());

		assertThat(result).isFalse();
	}
}
