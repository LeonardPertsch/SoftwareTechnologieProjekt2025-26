package kickstart.orders;

import kickstart.common.Day;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.common.TimeManagement;
import kickstart.user.User;
import kickstart.user.UserManagement;
import kickstart.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderControllerTest {

	@Mock
	MenuOrderRepository orderRepository = mock(MenuOrderRepository.class);
	@InjectMocks
	MenuOrderManagement orderManagement = mock(MenuOrderManagement.class);

	BusinessTime businessTime = mock(BusinessTime.class);
	TimeManagement timeManagement = new TimeManagement(businessTime);
	UserManagement userManagement = mock(UserManagement.class);

	OrderController controller = new OrderController(orderManagement, timeManagement, userManagement);

	@BeforeEach
	void setup() {
		when(businessTime.getTime()).thenReturn(LocalDateTime.now());
	}

	@Test
	void orderDishCreatesOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getDate()).thenReturn(LocalDate.now().plusWeeks(3));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		var result = controller.orderDish(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).save(any());
	}

	@Test
	void orderDishDoesntCreateOrderAfterDeadline() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getDate()).thenReturn(LocalDate.now());
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		var result = controller.orderDish(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).save(any());
	}

	@Test
	void cancelOrderRemovesOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getDate()).thenReturn(LocalDate.now().plusWeeks(3));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		when(orderManagement.getOpenOrder(acc.getId(), entry)).thenReturn(mock(MenuOrder.class));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).delete(any());
	}

	@Test
	void cancelOrderDoesntRemoveOrderAfterDeadline() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getDate()).thenReturn(LocalDate.now());
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		when(orderManagement.getOpenOrder(acc.getId(), entry)).thenReturn(mock(MenuOrder.class));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).delete(any());
	}

	@Test
	void cancelOrderDoesntRemoveNonExistentOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getDate()).thenReturn(LocalDate.now().plusWeeks(3));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).delete(any());
	}

	@Test
	void showOrdersForCurrentWeekShowsOrders(){
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		LocalDate date = TimeManagement.weekStart(LocalDate.now());
		LocalDate date2 = TimeManagement.weekStart(LocalDate.now().plusWeeks(1));

		// create dishes
		Dish dish1 = mock(Dish.class);
		when(dish1.getName()).thenReturn("dish1");
		Dish dish2 = mock(Dish.class);
		when(dish2.getName()).thenReturn("dish2");
		Dish dish3 = mock(Dish.class);
		when(dish3.getName()).thenReturn("dish3");

		// create entries
		MenuEntry entry1 = new MenuEntry(dish1, new Day(date.with(DayOfWeek.MONDAY)));
		MenuEntry entry2 = new MenuEntry(dish2, new Day(date.with(DayOfWeek.THURSDAY)));
		MenuEntry entry3 = new MenuEntry(dish3, new Day(date.with(DayOfWeek.FRIDAY)));
		// this entry shouldn't be shown because it is in the next week
		MenuEntry entry4 = new MenuEntry(dish3, new Day(date2));

		// create orders
		Streamable<MenuOrder> orders = Streamable.of(
			new MenuOrder(acc, entry1),
			new MenuOrder(acc, entry2),
			new MenuOrder(acc, entry2),
			new MenuOrder(acc, entry3),
			new MenuOrder(acc, entry3),
			new MenuOrder(acc, entry3),
			new MenuOrder(acc, entry4)
		);

		when(orderManagement.getRepository()).thenReturn(orderRepository);
		when(orderRepository.findAll()).thenReturn(orders);

		// expected model content
		List<OrderController.OrderRow> orderRows = List.of(
			new OrderController.OrderRow(entry1.getDate(), dish1.getName(), 1),
			new OrderController.OrderRow(entry2.getDate(), dish2.getName(), 2),
			new OrderController.OrderRow(entry3.getDate(), dish3.getName(), 3)
		);

		Model model = new ConcurrentModel();
		var result = controller.showOrdersForCurrentWeek(model);

		assertThat(result).isEqualTo("kitchenstaff");
		assertThat(model.getAttribute("orders")).isEqualTo(orderRows);
	}

	@Test
	void showOrdersForCurrentWeekDoesntShowOrdersForOtherWeeks(){
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

		LocalDate date = LocalDate.now();
		LocalDate saturday = date.with(DayOfWeek.SATURDAY);
		LocalDate sunday = date.with(DayOfWeek.SUNDAY);
		LocalDate lastSunday = date.minusWeeks(1).with(DayOfWeek.SUNDAY);
		LocalDate nextMonday = date.plusWeeks(1).with(DayOfWeek.MONDAY);

		// create dishes
		Dish dish1 = mock(Dish.class);
		when(dish1.getName()).thenReturn("dish1");

		// create entries
		MenuEntry entry1 = new MenuEntry(dish1, new Day(saturday));
		MenuEntry entry2 = new MenuEntry(dish1, new Day(sunday));
		MenuEntry entry3 = new MenuEntry(dish1, new Day(lastSunday));
		MenuEntry entry4 = new MenuEntry(dish1, new Day(nextMonday));

		// create orders
		Streamable<MenuOrder> orders = Streamable.of(
			new MenuOrder(acc, entry1),
			new MenuOrder(acc, entry2),
			new MenuOrder(acc, entry3),
			new MenuOrder(acc, entry4)
		);

		when(orderManagement.getRepository()).thenReturn(orderRepository);
		when(orderRepository.findAll()).thenReturn(orders);

		// expected model content
		// list should be empty because all entries are in other weeks or on saturday and sunday
		List<OrderController.OrderRow> orderRows = List.of();

		Model model = new ConcurrentModel();
		var result = controller.showOrdersForCurrentWeek(model);

		assertThat(result).isEqualTo("kitchenstaff");
		assertThat(model.getAttribute("orders")).isEqualTo(orderRows);
	}

	@Test
	void searchOrderByCardIDReturnsOrder(){
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		UserRepository userRepository = mock(UserRepository.class);
		User user = mock(User.class);
		when(user.getUserAccount()).thenReturn(acc);

		String cardId = "0123456789";

		LocalDate date = TimeManagement.weekStart(LocalDate.now());

		Dish dish = mock(Dish.class);
		when(dish.getName()).thenReturn("dish1");
		MenuEntry entry = new MenuEntry(dish, new Day(date));
		MenuOrder order = new MenuOrder(acc, entry);
		Streamable<MenuOrder> orders = Streamable.of(order);

		when(orderManagement.getRepository()).thenReturn(orderRepository);
		when(orderRepository.findByUserAccountIdentifier(any())).thenReturn(orders);

		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(userRepository.findByCardID(cardId)).thenReturn(Optional.of(user));

		Model model = new ConcurrentModel();

		var result = controller.searchOrderByCardID(cardId, date.toString(), model);

		assertThat(result).isEqualTo("searchorder");
		assertThat(model.getAttribute("specificOrder")).isEqualTo(order);
	}

	@Test
	void searchOrderByCardIDReturnsSearchErrorWhenNoOrder(){
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		UserRepository userRepository = mock(UserRepository.class);
		User user = mock(User.class);
		when(user.getUserAccount()).thenReturn(acc);

		String cardId = "0123456789";

		LocalDate date = TimeManagement.weekStart(LocalDate.now());

		Streamable<MenuOrder> orders = Streamable.of();

		when(orderManagement.getRepository()).thenReturn(orderRepository);
		when(orderRepository.findByUserAccountIdentifier(any())).thenReturn(orders);

		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(userRepository.findByCardID(cardId)).thenReturn(Optional.of(user));

		Model model = new ConcurrentModel();

		var result = controller.searchOrderByCardID(cardId, date.toString(), model);

		assertThat(result).isEqualTo("searchorder");
		assertThat(model.getAttribute("searchError")).isEqualTo("Keine Bestellung gefunden.");
	}
}
