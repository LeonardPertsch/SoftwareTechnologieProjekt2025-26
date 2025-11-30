package kickstart.orders;

import kickstart.common.Day;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.common.TimeManagement;
import kickstart.user.UserManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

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

//	@Test
//	void showOrdersForCurrentWeekShowsOrders(){
//		UserAccount acc = mock(UserAccount.class);
//		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
//
//		LocalDate date = LocalDate.now();
//		Day day = new Day(date);
//		Dish dish1 = mock(Dish.class);
//		dish1.setName("dish1");
//		Dish dish2 = mock(Dish.class);
//		dish2.setName("dish1");
//		Dish dish3 = mock(Dish.class);
//		dish3.setName("dish1");
//
//		MenuEntry entry1 = new MenuEntry(dish1, day);
//		MenuEntry entry2 = new MenuEntry(dish2, day);
//		MenuEntry entry3 = new MenuEntry(dish3, day);
//
//		Streamable<MenuOrder> orders = Streamable.of(
//			new MenuOrder(acc, entry1),
//			new MenuOrder(acc, entry2),
//			new MenuOrder(acc, entry2),
//			new MenuOrder(acc, entry3),
//			new MenuOrder(acc, entry3),
//			new MenuOrder(acc, entry3)
//		);
//
//		when(orderRepository.findAll()).thenReturn(orders);
//		when(orderManagement.getRepository().findAll()).thenReturn(orders);
//
//		List<OrderController.OrderRow> orderRows = List.of(
//			new OrderController.OrderRow(date, dish1.getName(), 1),
//			new OrderController.OrderRow(date, dish2.getName(), 2),
//			new OrderController.OrderRow(date, dish3.getName(), 3)
//		);
//
//		Model model = new ConcurrentModel();
//		var result = controller.showOrdersForCurrentWeek(model);
//
//		assertThat(result).isEqualTo("kitchenstaff");
//		assertThat(model.getAttribute("orders")).isEqualTo(orderRows);
//	}
}
