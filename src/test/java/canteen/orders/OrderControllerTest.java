package canteen.orders;

import canteen.menu.MenuEntry;
import canteen.time.TimeManagement;
import canteen.user.UserManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderControllerTest {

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
}
