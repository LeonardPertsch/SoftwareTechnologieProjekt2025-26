package kickstart.orders;

import kickstart.common.MenuEntry;
import kickstart.common.Day;
import kickstart.user.User;
import kickstart.user.UserManagement;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;


import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderControllerTest {

	MenuOrderManagement orderManagement = mock(MenuOrderManagement.class);
	UserManagement userManagement = mock(UserManagement.class);


	OrderController controller = new OrderController(orderManagement, userManagement);


	@Test
	void orderDishCreatesOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getServeDay()).thenReturn(new Day(LocalDate.now().plusWeeks(3)));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		var result = controller.orderDish(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).save(any());
	}

	@Test
	void orderDishDoesntCreateOrderAfterDeadline() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getServeDay()).thenReturn(new Day(LocalDate.now()));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		var result = controller.orderDish(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).save(any());
	}

	@Test
	void cancelOrderRemovesOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getServeDay()).thenReturn(new Day(LocalDate.now().plusWeeks(3)));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		when(orderManagement.getOpenOrder(acc.getId(), entry)).thenReturn(mock(MenuOrder.class));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).delete(any());
	}

	@Test
	void cancelOrderDoesntRemoveOrderAfterDeadline() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getServeDay()).thenReturn(new Day(LocalDate.now()));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		when(orderManagement.getOpenOrder(acc.getId(), entry)).thenReturn(mock(MenuOrder.class));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).delete(any());
	}

	@Test
	void cancelOrderDoesntRemoveNonExistentOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getServeDay()).thenReturn(new Day(LocalDate.now().plusWeeks(3)));
		UserAccount acc = mock(UserAccount.class);
		when(acc.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement, never()).delete(any());
	}
}
