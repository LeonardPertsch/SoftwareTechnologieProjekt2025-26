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
import org.salespointframework.catalog.Product;
import org.salespointframework.time.BusinessTime;
import org.springframework.data.util.Streamable;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

	private static final BigDecimal PRICE = BigDecimal.ONE;
	private static final Dish.DishClassification CLASSIFICATION = Dish.DishClassification.NOT_VEGETARIAN;


	private MenuForm createForm(LocalDate serveDate) {
		return new MenuForm("name", "desc", PRICE, serveDate, CLASSIFICATION);
	}

	private Dish mockDish() {
		Dish dish = mock(Dish.class);
		when(dish.getId()).thenReturn(mock(Product.ProductIdentifier.class));
		return dish;
	}

	private MenuEntry mockEntry(Dish dish, LocalDate date) {
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getDish()).thenReturn(dish);
		when(entry.getDate()).thenReturn(date);
		when(entry.getId()).thenReturn(mock(MenuEntry.MenuEntryIdentifier.class));
		return entry;
	}

	private RedirectAttributes mockRedirectAttributes() {
		return mock(RedirectAttributes.class);
	}

	private Model model() {
		return new ConcurrentModel();
	}


	@BeforeEach
	void setUp() {
		when(businessTime.getTime()).thenReturn(LocalDateTime.now());
	}

	/**
	 * AT0200 SHOW MENU
	 */
	@Test
	void getMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));

		var result = controller.menu(week);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	/**
	 * AT0200 SHOW MENU
	 */
	@Test
	void postMenuRedirectsToCurrentWeek() {
		Week week = new Week(LocalDate.of(2025, 1, 1));

		var result = controller.enterMenu(week);

		assertThat(result).isEqualTo("redirect:/menu/" + week.toString());
	}

	/**
	 * AT0200 SHOW MENU
	 */
	@Test
	void menuInvalidWeekStringRedirects() {
		Model model = new ConcurrentModel();
		var result = controller.menu("invalid", model, Optional.empty());
		assertThat(result).isEqualTo("redirect:/menu");
	}

	/**
	 * AT0200 SHOW MENU
	 */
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

	/**
	 * AT0200 SHOW MENU
	 */
	@Test
	void menuNextRedirects() {

		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10_next", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu");
	}

	/**
	 * AT0200 SHOW MENU
	 */
	@Test
	void menuPrevRedirects() {
		Model model = new ConcurrentModel();
		var result = controller.menu("2025_10_prev", model, Optional.empty());

		assertThat(result).startsWith("redirect:/menu");
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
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

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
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

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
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

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void setDishSelectOnCreateSetsSelectedDishAndRedirects() {
		Week week = new Week(LocalDate.of(2025, 1, 6));
		Dish dish = mockDish();
		MenuForm form = createForm(LocalDate.now());

		when(request.getRequestURI()).thenReturn("/menu/create/set_dish/123");

		RedirectAttributes redirect = mockRedirectAttributes();
		Model model = model();

		String result = controller.setDish(
			week, null, null, dish, model, form,
			"select", request, redirect
		);

		assertThat(result).isEqualTo("redirect:/menu/create");
		assertThat(model.getAttribute("selectedDishID"))
			.isEqualTo(Optional.of(dish.getId()));
		verify(redirect).addFlashAttribute(eq("menuForm"), any(MenuForm.class));
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void setDishSelectWithDayIndexSetsServeDate() {
		Week week = new Week(LocalDate.of(2025, 1, 6));
		Dish dish = mockDish();
		MenuForm form = createForm(null);

		when(request.getRequestURI()).thenReturn("/menu/create/3/set_dish/123");

		RedirectAttributes redirect = mockRedirectAttributes();
		Model model = model();

		String result = controller.setDish(
			week, null, "3", dish, model, form,
			"select", request, redirect
		);

		assertThat(result).isEqualTo("redirect:/menu/create/3");
		assertThat(form.getServeDate())
			.isEqualTo(week.getDate().plusDays(2));
		verify(redirect).addFlashAttribute(eq("menuForm"), any(MenuForm.class));
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void setDishSelectOnEditUsesEntryDate() {
		Dish dish = mockDish();
		LocalDate serveDate = LocalDate.of(2025, 1, 8);
		MenuEntry entry = mockEntry(dish, serveDate);
		MenuForm form = createForm(null);

		when(request.getRequestURI()).thenReturn("/menu/edit/1/set_dish/2");

		RedirectAttributes redirect = mockRedirectAttributes();
		Model model = model();

		String result = controller.setDish(
			new Week(serveDate), entry, null, dish,
			model, form, "select", request, redirect
		);

		assertThat(result).isEqualTo("redirect:/menu/edit/1");
		assertThat(form.getServeDate()).isEqualTo(serveDate);
		verify(redirect).addFlashAttribute(eq("menuForm"), any(MenuForm.class));
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void setDishClearRemovesSelectedDish() {
		Dish dish = mockDish();
		MenuForm form = createForm(LocalDate.now());

		when(request.getRequestURI()).thenReturn("/menu/create/set_dish/123");

		Model model = model();
		RedirectAttributes redirect = mockRedirectAttributes();

		String result = controller.setDish(
			new Week(LocalDate.now()), null, null, dish,
			model, form, "clear", request, redirect
		);

		assertThat(result).isEqualTo("redirect:/menu/create");
		assertThat(model.getAttribute("selectedDishID"))
			.isEqualTo(Optional.empty());
		verifyNoInteractions(redirect);
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void setDishInvalidDayIndexRedirectsToMenu() {
		Dish dish = mockDish();
		MenuForm form = createForm(null);

		when(request.getRequestURI()).thenReturn("/menu/create/x/set_dish/123");

		String result = controller.setDish(
			new Week(LocalDate.now()), null, "x", dish,
			model(), form, "select", request, mockRedirectAttributes()
		);

		assertThat(result).isEqualTo("redirect:/menu");
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void editDishWithoutPreviouslySelectedDishInitializesForm() {
		Dish dish = mockDish();
		LocalDate serveDate = LocalDate.of(2025, 1, 8);
		MenuEntry entry = mockEntry(dish, serveDate);

		when(menuManagement.findDishById(dish.getId()))
			.thenReturn(Optional.of(dish));
		when(menuManagement.findAllDishes())
			.thenReturn(Streamable.empty());

		MenuForm form = createForm(serveDate);
		Model model = model();

		String result = controller.editDish(
			new MenuController.DishSearch(""),
			Optional.empty(),
			entry,
			model,
			form,
			request
		);

		assertThat(result).isEqualTo("menuForm");
		assertThat(model.getAttribute("editing")).isEqualTo(true);
		assertThat(model.getAttribute("editingDish")).isEqualTo(dish);
		assertThat(model.getAttribute("selectedDish")).isEqualTo(dish);
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void editDishWithPreviouslySelectedDishKeepsSelection() {
		Dish originalDish = mockDish();
		Dish selectedDish = mockDish();
		MenuEntry entry = mockEntry(originalDish, LocalDate.now());

		when(menuManagement.findDishById(selectedDish.getId()))
			.thenReturn(Optional.of(selectedDish));
		when(menuManagement.findAllDishes())
			.thenReturn(Streamable.empty());

		MenuForm form = createForm(LocalDate.now());
		Model model = model();

		String result = controller.editDish(
			new MenuController.DishSearch(""),
			Optional.of(selectedDish.getId()),
			entry,
			model,
			form,
			request
		);

		assertThat(result).isEqualTo("menuForm");
		assertThat(model.getAttribute("selectedDish")).isEqualTo(selectedDish);
		assertThat(model.getAttribute("editingDish")).isEqualTo(originalDish);
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void editDishFiltersDishesBySearchQuery() {
		Dish pasta = mockDish();
		Dish soup = mockDish();

		when(pasta.getName()).thenReturn("Pasta");
		when(pasta.getDescription()).thenReturn("Italian");
		when(soup.getName()).thenReturn("Soup");
		when(soup.getDescription()).thenReturn("Broth");

		when(menuManagement.findAllDishes()).thenReturn(Streamable.of(pasta, soup));

		MenuEntry entry = mockEntry(pasta, LocalDate.now());
		MenuForm form = createForm(LocalDate.now());
		Model model = model();

		controller.editDish(
			new MenuController.DishSearch("pasta"),
			Optional.empty(),
			entry,
			model,
			form,
			request
		);

		@SuppressWarnings("unchecked")
		List<Dish> dishes = (List<Dish>) model.getAttribute("dishes");

		assertThat(dishes).containsExactly(pasta);
	}

}
