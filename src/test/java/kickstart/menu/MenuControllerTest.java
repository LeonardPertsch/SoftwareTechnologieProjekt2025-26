package kickstart.menu;

import kickstart.orders.MenuOrder;
import kickstart.orders.MenuOrderManagement;
import kickstart.user.User;
import kickstart.user.UserManagement;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class MenuControllerTest {

	MenuManagement menuManagement = mock(MenuManagement.class);
	UserManagement userManagement = mock(UserManagement.class);
	MenuOrderManagement orderManagement = mock(MenuOrderManagement.class);

	MenuController controller = new MenuController(menuManagement, orderManagement);

	@Test
	void getMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));
		when(menuManagement.getCurrentWeek()).thenReturn(week);

		Model model = new ConcurrentModel();
		var result = controller.menu(model);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	@Test
	void postMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));
		when(menuManagement.getCurrentWeek()).thenReturn(week);

		Model model = new ConcurrentModel();
		var result = controller.enterMenu(model);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	@Test
	void menuInvalidWeekStringRedirects() {
		Model model = new ConcurrentModel();
		var result = controller.menu("invalid", model, Optional.empty());
		assertThat(result).isEqualTo("redirect:/menu");
	}

	@Test
	void menuWeekStringParsesCorrectly() {
		when(menuManagement.getMenuStatus(any())).thenReturn(MenuManagement.MenuStatus.EMPTY);
		when(menuManagement.entryList(any())).thenReturn(new ArrayList<>());

		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10", model, Optional.empty());

		assertThat(result).isEqualTo("menu");
		assertThat(model.getAttribute("week")).isInstanceOf(Week.class);
		assertThat(model.getAttribute("menu")).isInstanceOf(List.class);
	}

	@Test
	void menuNextRedirects() {
		Week w = new Week((byte) 10, 2025);
		when(menuManagement.getCurrentWeek()).thenReturn(w);

		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10_next", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu/");
	}

	@Test
	void menuPrevRedirects() {
		Week w = new Week((byte) 10, 2025);
		when(menuManagement.getCurrentWeek()).thenReturn(w);

		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10_prev", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu/");
	}

	@Test
	void getCreateDishRendersForm() {
		MenuForm form = new MenuForm("n", "d", BigDecimal.ONE,
			LocalDate.now(), false, false);

		Model model = new ConcurrentModel();
		var result = controller.createDish(null, model, form);

		assertThat(result).isEqualTo("menuForm");
		assertThat(model.getAttribute("menuForm")).isEqualTo(form);
	}

	@Test
	void postCreateDishValidCreatesDish() {
		MenuForm form = new MenuForm("Name", "Desc", BigDecimal.TEN,
			LocalDate.now(), false, false);

		BindingResult binding = mock(BindingResult.class);
		when(binding.hasErrors()).thenReturn(false);

		Model model = new ConcurrentModel();
		var result = controller.dishCreated(
			null, null, model, form, binding, "create");

		assertThat(result).isEqualTo("redirect:/menu");
		verify(menuManagement).saveDish(any());
		verify(menuManagement).saveEntry(any());
	}

	@Test
	void postCreateDishInvalidReturnsToForm() {
		MenuForm form = new MenuForm("Name", "Desc", BigDecimal.TEN,
			LocalDate.now(), false, false);

		BindingResult binding = mock(BindingResult.class);
		when(binding.hasErrors()).thenReturn(true);

		Model model = new ConcurrentModel();
		var result = controller.dishCreated(
			null, null, model, form, binding, "create");

		assertThat(result).isEqualTo("menuForm");
	}

	@Test
	void orderDishCreatesOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		UserAccount acc = mock(UserAccount.class);
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		var result = controller.orderDish(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).save(any());
	}

	@Test
	void cancelOrderRemovesOrder() {
		MenuEntry entry = mock(MenuEntry.class);
		UserAccount acc = mock(UserAccount.class);
		User user = mock(User.class);

		when(userManagement.findUser(acc)).thenReturn(Optional.of(user));

		controller.orderDish(entry, Optional.of(acc));
		var result = controller.cancelOrder(entry, Optional.of(acc));

		assertThat(result).isEqualTo("redirect:/menu");
		verify(orderManagement).delete(any());
	}
}
