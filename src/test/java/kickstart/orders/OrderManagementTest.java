package kickstart.orders;

import kickstart.common.Day;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.common.Week;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderManagementTest {

	@Mock
	private MenuOrderRepository repo;
	@Mock
	private OrderManagement<MenuOrder> orderManagement;
	@InjectMocks
	private MenuOrderManagement menuOrderManagement;

//	@BeforeEach
//	void setup() {
//
//		menuOrderManagement = mock(MenuOrderManagement.class);
////		repo = orderManagement.getRepository();
//
//		repo = mock(MenuOrderRepository.class);
//		when(menuOrderManagement.getRepository()).thenReturn(repo);
//	}

	private Dish createDish() {
		return new Dish("x", "y", Money.of(BigDecimal.ONE, "EUR"), new ArrayList<>(), false, false);
	}

	private MenuOrder createOrder(UserAccount account, int dayIndex) {
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(dayIndex, new Week(LocalDate.now())));
		return new MenuOrder(account, entry);
	}

	@Test
	void addOrderStoresOrderIfNoConflict() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		MenuOrder order = createOrder(acc, 1);

		when(menuOrderManagement.findBy(acc.getId())).thenReturn(Streamable.empty());

		menuOrderManagement.save(order);

		verify(repo).save(order);
	}

	@Test
	void addOrderThrowsIfSameMenuEntryId() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder newOrder = new MenuOrder(acc, entry);
		MenuOrder existing = new MenuOrder(acc, entry);

		when(menuOrderManagement.findBy(acc.getId())).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> menuOrderManagement.save(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("already exists");

		verify(repo, never()).save(any());
	}

	@Test
	void addOrderThrowsIfSameServeDate() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		MenuOrder newOrder = createOrder(acc, 1);
		MenuOrder existing = createOrder(acc, 1);

		when(menuOrderManagement.findBy(acc.getId())).thenReturn(Streamable.of(existing));

		assertThatThrownBy(() -> menuOrderManagement.save(newOrder))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("date");

		verify(repo, never()).save(any());
	}

	@Test
	void removeOrderDeletesMatchingEntry() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		Dish dish = createDish();
		MenuEntry entry = new MenuEntry(dish, new Day(1, new Week(LocalDate.now())));

		MenuOrder existing = new MenuOrder(acc, entry);

		when(repo.findById(any())).thenReturn(Optional.of(existing));

		menuOrderManagement.delete(existing);

		verify(repo).delete(existing);
	}

	@Test
	void removeOrderDoesNothingIfNotExisting() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		MenuOrder target = createOrder(acc, 1);

		menuOrderManagement.delete(target);

		verify(repo, never()).delete(any());
	}

	@Test
	void hasOrderedReturnsTrueIfMatch() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		MenuOrder existing = createOrder(acc, 1);

		when(menuOrderManagement.findBy(acc.getId())).thenReturn(Streamable.of(existing));

		boolean result = menuOrderManagement.hasOrdered(acc.getId(), existing.getDish(), existing.getServeDate());

		assertThat(result).isTrue();
	}

	@Test
	void hasOrderedReturnsFalseIfNoMatch() {
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		MenuOrder existing = createOrder(acc, 1);
		MenuOrder lookup = createOrder(acc, 2);

		when(menuOrderManagement.findBy(acc.getId())).thenReturn(Streamable.of(existing));

		boolean result = menuOrderManagement.hasOrdered(acc.getId(), lookup.getDish(), lookup.getServeDate());

		assertThat(result).isFalse();
	}
}
