package canteen.menu;

import canteen.orders.MenuOrderManagement;
import canteen.orders.OrderRequestRepository;
import canteen.orders.SubscriptionRepository;
import canteen.time.TimeManagement;
import canteen.time.Week;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.salespointframework.time.BusinessTime;
import org.springframework.data.util.Streamable;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * AT0200 SHOW MENU
 * AT0209 ADMIN: CREATE MENU (valid)
 * AT0211 ADMIN: EDIT MENU (valid)
 */
class MenuControllerTest {

	MenuManagement menuManagement = mock(MenuManagement.class);
	MenuOrderManagement orderManagement = mock(MenuOrderManagement.class);
	SubscriptionRepository subscriptionRepository = mock(SubscriptionRepository.class);
	HttpServletRequest request = mock(HttpServletRequest.class);

	MenuController controller = new MenuController(menuManagement, orderManagement, subscriptionRepository);

	BusinessTime businessTime = mock(BusinessTime.class);
	TimeManagement timeManagement = new TimeManagement(businessTime);

	@BeforeEach
	void setUp() {
		when(businessTime.getTime()).thenReturn(LocalDateTime.now());
	}

	@Test
	void getMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));

		var result = controller.menu(week);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	@Test
	void postMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));

		var result = controller.enterMenu(week);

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

		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10_next", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu");
	}

	@Test
	void menuPrevRedirects() {
		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10_prev", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu");
	}

	@Test
	void getCreateDishRendersForm() {
		MenuForm form = new MenuForm("n", "d", BigDecimal.ONE,
			LocalDate.now(), Dish.DishClassification.NOT_VEGETARIAN);

		when(menuManagement.findAllDishes()).thenReturn(Streamable.empty());

		Model model = new ConcurrentModel();
		var result = controller.createDish(new Week(LocalDate.now()), new MenuController.DishSearch(""), Optional.empty(), null, model, form, request);

		assertThat(result).isEqualTo("menuForm");
		assertThat(model.getAttribute("menuForm")).isEqualTo(form);
	}

	@Test
	void postCreateDishValidCreatesDish() {
		MenuForm form = new MenuForm("Name", "Desc", BigDecimal.TEN,
			LocalDate.now(), Dish.DishClassification.NOT_VEGETARIAN);

		BindingResult binding = mock(BindingResult.class);
		when(binding.hasErrors()).thenReturn(false);

		Model model = new ConcurrentModel();
		var result = controller.dishCreated(
			null, null, model, new Week(LocalDate.now()), Optional.empty(), new MenuController.DishSearch(""), form, binding, "create", request);

		assertThat(result).isEqualTo("redirect:/menu");
		verify(menuManagement).saveDish(any());
		verify(menuManagement).saveEntry(any());
	}

	@Test
	void postCreateDishInvalidReturnsToForm() {
		MenuForm form = new MenuForm("Name", "Desc", BigDecimal.TEN,
			LocalDate.now(), Dish.DishClassification.NOT_VEGETARIAN);

		BindingResult binding = mock(BindingResult.class);
		when(binding.hasErrors()).thenReturn(true);
		when(menuManagement.findAllDishes()).thenReturn(Streamable.empty());

		Model model = new ConcurrentModel();
		var result = controller.dishCreated(
			null, null, model, new Week(LocalDate.now()), Optional.empty(), new MenuController.DishSearch(""), form, binding, "create", request);

		assertThat(result).isEqualTo("menuForm");
	}
}
