package canteen.menu;

import canteen.orders.MenuOrderManagement;
import canteen.orders.OrderRequestRepository;
import canteen.time.Week;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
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
	MenuOrderManagement orderManagement = mock(MenuOrderManagement.class);
	OrderRequestRepository orderRequestRepository = mock(OrderRequestRepository.class);
	HttpServletRequest request = mock(HttpServletRequest.class);

	MenuController controller = new MenuController(menuManagement, orderManagement, orderRequestRepository);

	@Test
	void getMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));

		Model model = new ConcurrentModel();
		var result = controller.menu(week, model);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	@Test
	void postMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));

		Model model = new ConcurrentModel();
		var result = controller.enterMenu(week, model);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	@Test
	void menuInvalidWeekStringRedirects() {
		Model model = new ConcurrentModel();
		var result = controller.menu(new Week(LocalDate.now()), "invalid", model, Optional.empty());
		assertThat(result).isEqualTo("redirect:/menu");
	}

	@Test
	void menuWeekStringParsesCorrectly() {
		when(menuManagement.getMenuStatus(any())).thenReturn(MenuManagement.MenuStatus.EMPTY);
		when(menuManagement.entryList(any())).thenReturn(new ArrayList<>());

		Model model = new ConcurrentModel();
		var result = controller.menu(new Week(10, 2025), "2025_10", model, Optional.empty());

		assertThat(result).isEqualTo("menu");
		assertThat(model.getAttribute("week")).isInstanceOf(Week.class);
		assertThat(model.getAttribute("menu")).isInstanceOf(List.class);
	}

	@Test
	void menuNextRedirects() {
		Week w = new Week((byte) 10, 2025);

		Model model = new ConcurrentModel();
		var result = controller.menu(w, "2025_10_next", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu/");
	}

	@Test
	void menuPrevRedirects() {
		Week w = new Week((byte) 10, 2025);

		Model model = new ConcurrentModel();
		var result = controller.menu(w, "2025_10_prev", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu/");
	}

	@Test
	void getCreateDishRendersForm() {
		MenuForm form = new MenuForm("n", "d", BigDecimal.ONE,
			LocalDate.now(), false, false);

		Model model = new ConcurrentModel();
		var result = controller.createDish(new Week(LocalDate.now()), new MenuController.DishSearch(""), null, model, form, request);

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
			null, null, model, new Week(LocalDate.now()), null, new MenuController.DishSearch(""), form, binding, "create", request);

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
			null, null, model, new Week(LocalDate.now()), null, new MenuController.DishSearch(""), form, binding, "create", request);

		assertThat(result).isEqualTo("menuForm");
	}




}
