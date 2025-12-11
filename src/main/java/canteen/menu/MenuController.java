package canteen.menu;

import canteen.time.Day;
import canteen.time.Week;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;
import canteen.orders.OrderRequestRepository;
import canteen.user.UserManagement;
import org.salespointframework.catalog.Product;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;

/**
 * Controls the program flow of the menu system
 */
@Controller
@SessionAttributes({"week", "selectedDishId", "dishSearch"})
public class MenuController {
	private final MenuManagement menuManagement;

	private final MenuOrderManagement menuOrderManagement;
	private final OrderRequestRepository orderRequestRepository;

	/**
	 * Creates a new MenuController with a given {@link MenuManagement}.
	 *
	 * @param menuManagement {@link MenuManagement} object that provides functionality for managing the menu including {@link MenuEntry} and {@link Dish} objects. Must not be {@literal  null}
	 */
	MenuController(MenuManagement menuManagement, MenuOrderManagement menuOrderManagement, OrderRequestRepository orderRequestRepository) {
		if(menuManagement == null) throw new NullPointerException("Failed to create MenuController. menuManagement must not be null");
		if(menuOrderManagement == null) throw new NullPointerException("Failed to create MenuController. menuOrderManagement must not be null");
		if(orderRequestRepository == null) throw new NullPointerException("Failed to create MenuController. orderRequestRepository must not be null");

		this.menuManagement = menuManagement;
		this.menuOrderManagement = menuOrderManagement;
		this.orderRequestRepository = orderRequestRepository;
	}

	@ModelAttribute("week")
	public Week createWeek() {
		return new Week(LocalDate.now());
	}

	@ModelAttribute("selectedDishId")
	public Product.ProductIdentifier createSelectedDishId() {
		return null;
	}

	@ModelAttribute("dishSearch")
	public DishSearch createDishSearch() {
		return new DishSearch("");
	}

	/**
	 * Redirects the user to the current week's menu when arriving at the /menu url.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/menu")
	String menu(@ModelAttribute("week") Week currentWeek, Model model){
		return "redirect:/menu/" + currentWeek.toString();
	}

	/**
	 * Redirects the user to the current week's menu when arriving at the /menu url.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/menu")
	String enterMenu(@ModelAttribute("week") Week currentWeek, Model model){
		return "redirect:/menu/" + currentWeek.toString();
	}

	/**
	 * Adds the necessary data to the {@link Model} to display the current week's menu when the user arrives at a /menu/{weekString} url.
	 *
	 * @param weekString {@link String} path variable storing a string representation of the date from the week that should be displayed.
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/menu/{weekString}")
	String menu(@ModelAttribute("week") Week currentWeek, @PathVariable String weekString, Model model, @LoggedIn Optional<UserAccount> userAccount) {

		String[] subStrings = weekString.split("_");
		if(subStrings.length < 2) {
			return "redirect:/menu";
		}

		int year;
		byte calendarWeek;
		try {
			year = Integer.parseInt(subStrings[0]);
			calendarWeek = Byte.parseByte(subStrings[1]);
		} catch (NumberFormatException e) {
			return "redirect:/menu";
		}

		Week week = new Week(calendarWeek, year);

		if(subStrings.length == 3) {
			if(subStrings[2].equals("next")) {
				week.increment();
			}else if(subStrings[2].equals("prev")) {
				week.decrement();
			}else{
				return "redirect:/menu";
			}

			return "redirect:/menu/" + week.toString();
		}else if(subStrings.length > 3){
			return "redirect:/menu";
		}

		String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday"};

		List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu = new ArrayList<>(5);
		for(int i = 0; i < days.length; i++) {
			menu.add(new AbstractMap.SimpleEntry<>(days[i], menuManagement.entryList(new Day(i + 1, week))));
		}

		int rowCount = 0;
		for(var day : menu){
			rowCount = Math.max(rowCount, day.getValue().size());
		}

		ArrayList<MenuEntry.MenuEntryIdentifier> orderedEntries = new ArrayList<>(Collections.nCopies(days.length, null));

		if(userAccount.isPresent()) {
			for(int i = 0; i < days.length; i++){
				ArrayList<MenuEntry> entries = menuManagement.entryList(new Day(i + 1, week));

				for(MenuEntry entry : entries){
					if(menuOrderManagement.hasOrdered(userAccount.get().getId(), entry)){
						orderedEntries.set(i, entry.getId());
					}
				}
			}

			var account = userAccount.get();

			boolean needsProfileCompletion = account.hasRole(UserManagement.USER_ROLE) &&
				!account.hasRole(UserManagement.STUDENT) &&
				!account.hasRole(UserManagement.EMPLOYEE) &&
				!account.hasRole(UserManagement.EXTERNAL);

			model.addAttribute("needsProfileCompletion", needsProfileCompletion);
		}

		model.addAttribute("week", week);
		model.addAttribute("menu", menu);
		model.addAttribute("editing", menuManagement.getMenuStatus(week) == MenuManagement.MenuStatus.EDITING);
		model.addAttribute("canOrder", week.getDate().isAfter(LocalDate.now().plusWeeks(2)));
		model.addAttribute("rowCount", rowCount);
		model.addAttribute("orderedEntries", orderedEntries);

		return "menu";
	}

	/**
	 * Initializes a {@link MenuForm} for creating a dish.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param dayIndex {@link String} path variable storing a string representation of the index of the day in the current week when a dish should be created (1 = Monday, 5 = Friday)
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm {@link MenuForm} that gets initialized
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping({ "/menu/create", "/menu/create/{dayIndex}"})
	public String createDish(
		@ModelAttribute("week") Week currentWeek,
		@ModelAttribute("dishSearch") DishSearch dishSearch,
		@PathVariable(required = false) String dayIndex,
		Model model,
		MenuForm menuForm,
		HttpServletRequest request
	){
		MenuForm prefilledForm = (MenuForm)model.getAttribute("menuForm");

		if(prefilledForm != null){
			menuForm = prefilledForm;
		}

		LocalDate date;
		int day = 0;
		if(dayIndex != null && !dayIndex.isEmpty()) {
			try {
				day = Integer.parseInt(dayIndex);
			} catch (NumberFormatException e) {
				return "redirect:/menu";
			}

			date = new Day(day, currentWeek).getDate();
		}else{
			date = LocalDate.now();
		}

		menuForm.setServeDate(date);

		model.addAttribute("request", request);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", false);
		model.addAttribute("dayIndex", day <= 0 ? "" : "/" + day);
		model.addAttribute("dishes", menuManagement.findAllDishes().stream().filter(dish -> {
			return dish.getName().toLowerCase().contains(dishSearch.query.toLowerCase()) || dish.getDescription().toLowerCase().contains(dishSearch.query.toLowerCase());
		}));

		return "menuForm";
	}

	/**
	 * Initialize a {@link MenuForm} for editing an existing {@link MenuEntry} and the corresponding {@link Dish}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's id that should be edited
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm {@link MenuForm} that gets initialized
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/edit/{entry}")
	public String editDish(
		@ModelAttribute("dishSearch") DishSearch dishSearch,
		@PathVariable MenuEntry entry,
		Model model,
		MenuForm menuForm,
		HttpServletRequest request)
	{
		MenuForm prefilledForm = (MenuForm)model.getAttribute("menuForm");

		if(prefilledForm != null){
			menuForm = prefilledForm;
		}

		menuForm.fromEntry(entry);

		model.addAttribute("request", request);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", true);
		model.addAttribute("entryId", entry.getId());
		model.addAttribute("dishes", menuManagement.findAllDishes().stream().filter(dish -> {
			return dish.getName().toLowerCase().contains(dishSearch.query.toLowerCase()) || dish.getDescription().toLowerCase().contains(dishSearch.query.toLowerCase());
		}));

		if(model.getAttribute("selectedDishId") == null) {
			model.addAttribute("selectedDishId", entry.getDish().getId());
		}

		return "menuForm";
	}

	/**
	 * Creates or updates a {@link MenuEntry} and the corresponding {@link Dish} when a {@link MenuForm} has been submitted.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry optional {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's id when an existing entry is edited
	 * @param dayIndex optional {@link String} path variable storing a string representation of the index of the day in the current week when a dish should be created (1 = Monday, 5 = Friday)
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm the submitted {@link MenuForm} containing the data to create or edit an entry
	 * @param bindingResult {@link BindingResult} containing the result and potential errors of binding the user input to the {@link MenuForm}
	 * @param action {@link String} specifying with which action ("create", "save" or "to_new") the form has been submitted to determine if a new entry needs to be created or an exiting entry edited
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({"/menu/create", "/menu/create/{dayIndex}", "/menu/edit/{entry}"})
	public String dishCreated(
		@PathVariable(required = false) MenuEntry entry,
		@PathVariable(required = false) String dayIndex,
		Model model,
		@ModelAttribute("week") Week currentWeek,
		@ModelAttribute("selectedDishId") Product.ProductIdentifier selectedDishId,
		@ModelAttribute("dishSearch") DishSearch dishSearch,
		@Valid @ModelAttribute("menuForm") MenuForm menuForm,
		BindingResult bindingResult,
		@RequestParam(value="action") String action,
		HttpServletRequest request
	){
		Dish selectedDish = menuManagement.findDishById(selectedDishId).orElse(null);

		if(bindingResult.hasErrors()) {
			if(entry == null) {
				return createDish(currentWeek, dishSearch, dayIndex, model, menuForm, request);
			}else{
				return editDish(dishSearch, entry, model, menuForm, request);
			}
		}

		model.addAttribute("selectedDishId", null);
		model.addAttribute("dishSearch", new DishSearch(""));

		if(entry == null) {
			if(action.equals("create")) {
				Dish dish;
				if(selectedDish != null) {
					selectedDish.fromForm(menuForm);
					dish = selectedDish;
				}else{
					dish = menuForm.toDish();
				}
				menuManagement.saveDish(dish);
				Day day = new Day(menuForm.getServeDate());
				menuManagement.saveEntry(new MenuEntry(dish, day));

				model.addAttribute("week", day.getWeek());
			}
		}else if(action.equals("save")) {
			if(selectedDish != null) {
				selectedDish.fromForm(menuForm);
				entry.setDish(selectedDish);
				menuManagement.saveEntry(entry);
			}else {
				entry.getDish().fromForm(menuForm);
			}
			menuManagement.saveDish(entry.getDish());
		}else if(action.equals("to_new")) {
			// TODO: also delete requests
			menuOrderManagement.findBy(entry).forEach(menuOrderManagement::delete);

			Dish dish = menuForm.toDish();
			menuManagement.saveDish(dish);

			Day day = new Day(menuForm.getServeDate());
			entry.setDish(dish);
			entry.setServeDay(day);
			menuManagement.saveEntry(entry);
		}

		return "redirect:/menu";
	}

	//TODO: JavaDoc
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({"/menu/create/set_dish/{dish}", "/menu/create/{dayIndex}/set_dish/{dish}", "/menu/edit/{entry}/set_dish/{dish}"})
	public String setDish(
		@ModelAttribute("week") Week currentWeek,
		@ModelAttribute("selectedDish") Dish selectedDish,
		@PathVariable(required = false) MenuEntry entry,
		@PathVariable(required = false) String dayIndex,
		@PathVariable Dish dish,
		Model model,
		MenuForm menuForm,
		HttpServletRequest request,
		RedirectAttributes redirectAttributes
	){
		LocalDate serveDate = LocalDate.now();

		if(entry != null) {
			serveDate = entry.getDate();
		} else if (dayIndex != null && !dayIndex.isEmpty()) {
			int day = 0;

			try {
				day = Integer.parseInt(dayIndex);
			} catch (NumberFormatException e) {
				return "redirect:/menu";
			}

			serveDate = currentWeek.getDate().plusDays(day - 1);
		}

		menuForm.fromDish(dish, serveDate);

		model.addAttribute("selectedDishId", dish.getId());

		redirectAttributes.addFlashAttribute("menuForm", menuForm);

		return "redirect:" + request.getRequestURI().substring(0, request.getRequestURI().lastIndexOf("/set_dish"));
	}

	public static class DishSearch{
		private String query;

		public DishSearch(String query){
			this.query = query;
		}

		public String getQuery(){
			return query;
		}

		public void setQuery(String query){
			this.query = query;
		}
	}

	//TODO: JavaDoc
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({"/menu/create/search_dish", "/menu/create/{dayIndex}/search_dish", "/menu/edit/{entry}/search_dish"})
	public String searchDish(
		@ModelAttribute("week") Week currentWeek,
		@ModelAttribute("selectedDish") Dish selectedDish,
		@ModelAttribute("dishSearch") DishSearch search,
		@RequestParam(value="action") String action,
		Model model,
		HttpServletRequest request
	){
		if(action.equals("clear")){
			model.addAttribute("dishSearch", new DishSearch(""));
		}

		return "redirect:" + request.getRequestURI().substring(0, request.getRequestURI().lastIndexOf("/search_dish"));
	}

	/**
	 * Removes a {@link MenuEntry} from the {@link MenuEntryRepository} and deletes all {@link MenuOrder} objects related to this entry from the {@link canteen.orders.MenuOrderRepository}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's id that needs to be deleted
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/menu/delete/{entry}")
	public String deleteDish(@PathVariable MenuEntry entry){
		// delete orders for this entry
		menuOrderManagement.findBy(entry).forEach(menuOrderManagement::delete);
		// delete order requests for this entry
		orderRequestRepository.findAll().forEach(orderRequest -> {
			if(orderRequest.getDish().equals(entry.getDish()) && orderRequest.getServeDate().equals(entry.getDate())){
				orderRequestRepository.delete(orderRequest);
			}
		});

		menuManagement.removeEntry(entry);

		return "redirect:/menu";
	}

	/**
	 * Posts the current week's menu so it isn't in editing mode and can be seen by non Admin users.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/post")
	public String postMenu(@ModelAttribute("week") Week currentWeek){
		menuManagement.postMenu(currentWeek);
		return "redirect:/menu";
	}

	/**
	 * Sets the current week's menu into editing mode so it can be edited and not be seen by non Admin users.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/edit")
	public String editMenu(@ModelAttribute("week") Week currentWeek){
		menuManagement.editMenu(currentWeek);
		return "redirect:/menu";
	}
}
