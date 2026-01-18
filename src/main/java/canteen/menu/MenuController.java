package canteen.menu;

import canteen.orders.Subscription;
import canteen.orders.SubscriptionRepository;
import canteen.time.Day;
import canteen.time.TimeManagement;
import canteen.time.Week;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;
import canteen.user.UserManagement;
import org.salespointframework.catalog.Product;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;

import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/**
 * Controls the program flow of the menu system
 */
@Controller
@SessionAttributes({"week", "selectedDishID", "dishSearch", "postError"})
public class MenuController {
	private final MenuManagement menuManagement;

	private final MenuOrderManagement menuOrderManagement;
	private final SubscriptionRepository subscriptionRepository;

	/**
	 * Creates a new MenuController with a given {@link MenuManagement}.
	 *
	 * @param menuManagement {@link MenuManagement} object that provides functionality for managing the menu
	 * including {@link MenuEntry} and {@link Dish} objects. Must not be {@literal  null}
	 */
	MenuController(MenuManagement menuManagement, MenuOrderManagement menuOrderManagement, SubscriptionRepository subscriptionRepository) {
		if(menuManagement == null) {
			throw new NullPointerException("Failed to create MenuController. menuManagement must not be null");
		}
		if(menuOrderManagement == null) {
			throw new NullPointerException("Failed to create MenuController. menuOrderManagement must not be null");
		}

		this.menuManagement = menuManagement;
		this.menuOrderManagement = menuOrderManagement;
		this.subscriptionRepository = subscriptionRepository;
	}

	/**
	 * Creates a new Week model attribute initialized with the current date.
	 *
	 * @return a new Week object for the current date
	 */
	@ModelAttribute("week")
	public Week createWeek() {
		return new Week(LocalDate.now());
	}


	/**
	 * Creates an empty Optional for the selected dish ID model attribute.
	 *
	 * @return an empty Optional for the selected dish ID
	 */
	@ModelAttribute("selectedDishID")
	public Optional<Product.ProductIdentifier> createSelectedDishID() {
		return Optional.empty();
	}


	/**
	 * Creates a new DishSearch model attribute with an empty query.
	 *
	 * @return a new DishSearch object with empty search query
	 */
	@ModelAttribute("dishSearch")
	public DishSearch createDishSearch() {
		return new DishSearch("");
	}

	@ModelAttribute("postError")
	public String createPostError() {
		return "";
	}

	/**
	 * Redirects the user to the current week's menu when arriving at the /menu url.
	 *
	 * @param currentWeek currently selected {@link Week} selected in menu. Stored per session
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/menu")
	String menu(@ModelAttribute("week") Week currentWeek){
		return "redirect:/menu/" + currentWeek.toString();
	}

	/**
	 * Redirects the user to the current week's menu when arriving at the /menu url.
	 *
	 * @param currentWeek currently selected {@link Week} selected in menu. Stored per session
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/menu")
	String enterMenu(@ModelAttribute("week") Week currentWeek){
		return "redirect:/menu/" + currentWeek.toString();
	}

	/**
	 * Adds the necessary data to the {@link Model} to display the current week's menu when the user arrives at a
	 * /menu/{weekString} url.
	 *
	 * @param weekString {@link String} path variable storing a string representation of the date from the week that
	 * should be displayed.
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/menu/{weekString}")
	String menu(@PathVariable String weekString, Model model, @LoggedIn Optional<UserAccount> userAccount) {

		String[] subStrings = weekString.split("_");
		Week currentWeek = null;

		if(subStrings.length == 2 || subStrings.length == 3){
			currentWeek = parseWeek(subStrings[0], subStrings[1]);
		}

		if (currentWeek == null) {
			return "redirect:/menu";
		}

		model.addAttribute("week", currentWeek);

		if(subStrings.length == 3) {
			handleWeekNavigation(currentWeek, subStrings[2]);
			model.addAttribute("postError", "");
			return "redirect:/menu";
		}

		prepareMenuData(model, currentWeek, userAccount);

		return "menu";
	}

	/**
	 * Helper Method
	 * @param currentWeek
	 * @param action
	 */
	private void handleWeekNavigation(Week currentWeek, String action) {
		switch (action) {
			case "next" -> currentWeek.increment();
			case "prev" -> currentWeek.decrement();
			case "now" -> {
				Week now = new Week(TimeManagement.getCurrentDate());
				currentWeek.setYear(now.getYear());
				currentWeek.setCalendarWeek(now.getCalendarWeek());
			}
			default -> {
				// Invalid action
			}
		}
	}

	/**
	 * Helper method
	 * @param model
	 * @param currentWeek
	 * @param userAccount
	 */
	private void prepareMenuData(Model model, Week currentWeek, Optional<UserAccount> userAccount) {
		String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday"};
		boolean[] canRequest = new boolean[days.length];
		boolean[] canOrder = new boolean[days.length];
		boolean[] canEdit = new boolean[days.length];

		int rowCount = 0;
		List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu = new ArrayList<>(5);
		for(int i = 0; i < days.length; i++) {
			Day day = new Day(i + 1, currentWeek);
			menu.add(new AbstractMap.SimpleEntry<>(days[i], menuManagement.entryList(day)));

			canRequest[i] =
				!day.getDate().isBefore(TimeManagement.getCurrentDate()) &&
					!TimeManagement.inOrderDeadline(day.getDate());

			canOrder[i] = TimeManagement.inOrderDeadline(day.getDate());

			canEdit[i] = !day.getDate().isBefore(TimeManagement.getCurrentDate());

			rowCount = Math.max(rowCount, menu.get(i).getValue().size());
		}

		var orderedEntries = new ArrayList<MenuEntry.MenuEntryIdentifier>(Collections.nCopies(days.length, null));
		var requestedEntries = new ArrayList<MenuEntry.MenuEntryIdentifier>(Collections.nCopies(days.length, null));

		if(userAccount.isPresent()) {
			fillOrdersAndRequests(userAccount.get(), currentWeek, orderedEntries, requestedEntries);

			var account = userAccount.get();

			Day currentDay = new Day(TimeManagement.getCurrentDate());
			if(
				currentDay.getWeek().equals(currentWeek) &&
					menuOrderManagement.findBy(account.getId()).stream().anyMatch(order ->
						order.getServeDate().equals(TimeManagement.getCurrentDate()) &&
							order.isCompleted()
					)
			){
				canRequest[currentDay.getWeekDay() - 1] = false;
			}

			boolean needsProfileCompletion = account.hasRole(UserManagement.USER_ROLE) &&
				!account.hasRole(UserManagement.STUDENT) &&
				!account.hasRole(UserManagement.EMPLOYEE) &&
				!account.hasRole(UserManagement.EXTERNAL);

			model.addAttribute("needsProfileCompletion", needsProfileCompletion);
			model.addAttribute("isSubscribed", menuOrderManagement.isSubscribed(userAccount.get()));

			Subscription subscription = subscriptionRepository.findByUserAccount(account).orElse(null);
			model.addAttribute("vegetarian",
				subscription != null && subscription.isVegetarian());
		}else{
			model.addAttribute("needsProfileCompletion", false);
			model.addAttribute("isSubscribed", false);
			model.addAttribute("vegetarian", false);
		}

		model.addAttribute("week", currentWeek);
		model.addAttribute("today",
			TimeManagement.dateString(LocalDate.from(TimeManagement.getBusinessTime().getTime())));
		model.addAttribute("menu", menu);
		model.addAttribute("editing",
			menuManagement.getMenuStatus(currentWeek) == MenuManagement.MenuStatus.EDITING);
		model.addAttribute("rowCount", rowCount);
		model.addAttribute("orderedEntries", orderedEntries);
		model.addAttribute("requestedEntries", requestedEntries);
		model.addAttribute("canOrder", canOrder);
		model.addAttribute("canRequest", canRequest);
		model.addAttribute("canEdit", canEdit);
	}

	/**
	 * creates a {@link Week} from a given week based year and calendar week given as strings
	 *
	 * @param yearStr week based year number as string
	 * @param weekStr calendar week number as string
	 * @return created {@link Week} or null if the given Strings have an invalid format
	 */
	private Week parseWeek(String yearStr, String weekStr) {
		try {
			int year = Integer.parseInt(yearStr);
			byte calendarWeek = Byte.parseByte(weekStr);
			return new Week(calendarWeek, year);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * fills lists of all orders and requests for the given {@link UserAccount} in the given {@link Week}
	 *
	 * @param userAccount {@link UserAccount} for whom orders and requests are filled
	 * @param currentWeek {@link Week} in which orders and requests are filled
	 * @param orderedEntries list for ordered {@link MenuEntry}
	 * @param requestedEntries list for requested {@link MenuEntry}
	 */
	private void fillOrdersAndRequests(
		UserAccount userAccount,
		Week currentWeek,
		ArrayList<MenuEntry.MenuEntryIdentifier> orderedEntries,
		ArrayList<MenuEntry.MenuEntryIdentifier> requestedEntries
	){
		for(int i = 0; i < 5; i++){
			ArrayList<MenuEntry> entries = menuManagement.entryList(new Day(i + 1, currentWeek));

			for(MenuEntry entry : entries){
				if(menuOrderManagement.hasOrdered(userAccount.getId(), entry)){
					orderedEntries.set(i, entry.getId());
				}

				if(
					menuOrderManagement.hasRequested(userAccount.getId(), entry) ||
					menuOrderManagement.hasCancelRequest(userAccount.getId(), entry)
				){
					requestedEntries.set(i, entry.getId());
				}
			}
		}
	}

	/**
	 * Initializes a {@link MenuForm} for creating a dish.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param dayIndex {@link String} path variable storing a string representation of the index of the day in the
	 * current week when a dish should be created (1 = Monday, 5 = Friday)
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm {@link MenuForm} that gets initialized
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping({ "/menu/create", "/menu/create/{dayIndex}"})
	public String createDish(
		@ModelAttribute("week") Week currentWeek,
		@ModelAttribute("dishSearch") DishSearch dishSearch,
		@ModelAttribute("selectedDishID") Optional<Product.ProductIdentifier> selectedDishId,
		@PathVariable(required = false) String dayIndex,
		Model model,
		MenuForm menuForm,
		HttpServletRequest request
	){
		LocalDate date = createEntryServeDate(currentWeek, dayIndex);

		if(date == null){
			return "redirect:/menu";
		}

		if(selectedDishId.isPresent()){
			selectedDishId.flatMap(menuManagement::findDishById).ifPresent(
				selectedDish -> menuForm.fromDish(selectedDish, date)
			);
		}

		menuForm.setServeDate(date);

		model.addAttribute("request", request);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", false);
		model.addAttribute("dayIndex",
			(dayIndex == null || dayIndex.isEmpty()) ? "" : "/" + date.getDayOfWeek().getValue());
		model.addAttribute("dishes", menuManagement.findAllDishes().stream().filter(dish ->
			dish.getName().toLowerCase().contains(dishSearch.query.toLowerCase()) ||
			dish.getDescription().toLowerCase().contains(dishSearch.query.toLowerCase()))
		);
		model.addAttribute("selectedDish",
			selectedDishId.flatMap(menuManagement::findDishById).orElse(null));

		return "menuForm";
	}

	/**
	 * returns the initial serve date when creating a new entry
	 *
	 * @param currentWeek the week of the menu that is currently being looked at
	 * @param dayIndex index of the week day as a String ("1" is monday, "5" is friday)
	 * @return the serve date as a {@link LocalDate}. Returns {@literal null} if the dayIndex String couldn't be parsed
	 */
	private LocalDate createEntryServeDate(Week currentWeek, String dayIndex){
		LocalDate date;
		int day = 0;
		if(dayIndex != null && !dayIndex.isEmpty()) {
			try {
				day = Integer.parseInt(dayIndex);
			} catch (NumberFormatException e) {
				return null;
			}

			date = new Day(day, currentWeek).getDate();
		}else {
			if (currentWeek.getDate().isBefore(TimeManagement.getCurrentDate())) {
				if (new Day(TimeManagement.getCurrentDate()).getWeekDay() > 5) {
					date = new Week(TimeManagement.getCurrentDate()).getDate().plusWeeks(1);
				} else {
					date = TimeManagement.getCurrentDate();
				}
			} else {
				date = currentWeek.getDate();
			}
		}

		return date;
	}

	/**
	 * Initialize a {@link MenuForm} for editing an existing {@link MenuEntry} and the corresponding {@link Dish}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu
	 *                                                      entry's id that should be edited
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm {@link MenuForm} that gets initialized
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/edit/{entry}")
	public String editDish(
		@ModelAttribute("dishSearch") DishSearch dishSearch,
		@ModelAttribute("selectedDishID") Optional<Product.ProductIdentifier> selectedDishId,
		@PathVariable MenuEntry entry,
		Model model,
		MenuForm menuForm,
		HttpServletRequest request
	) {
		if(selectedDishId.isPresent()){
			selectedDishId.flatMap(menuManagement::findDishById).ifPresent(
				selectedDish -> menuForm.fromDish(selectedDish, entry.getDate())
			);
		}

		menuForm.fromEntry(entry);

		if(selectedDishId.equals(Optional.empty())){
			selectedDishId = Optional.of(entry.getDish().getId());
		}

		model.addAttribute("request", request);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", true);
		model.addAttribute("entryId", entry.getId());
		model.addAttribute("dishes", menuManagement.findAllDishes().stream().filter(dish ->
			dish.getName().toLowerCase().contains(dishSearch.query.toLowerCase()) ||
				dish.getDescription().toLowerCase().contains(dishSearch.query.toLowerCase())
		).toList());
		model.addAttribute("selectedDishID", selectedDishId);
		model.addAttribute("selectedDish", selectedDishId.flatMap(menuManagement::findDishById).orElse(null));
		model.addAttribute("editingDish", entry.getDish());

		return "menuForm";
	}

	/**
	 * Creates or updates a {@link MenuEntry} and the corresponding {@link Dish} when a {@link MenuForm} has been
	 * submitted.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry optional {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of
	 * the menu entry's id when an existing entry is edited
	 * @param dayIndex optional {@link String} path variable storing a string representation of the index of the day
	 * in the current week when a dish should be created (1 = Monday, 5 = Friday)
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm the submitted {@link MenuForm} containing the data to create or edit an entry
	 * @param bindingResult {@link BindingResult} containing the result and potential errors of binding the user input
	 * to the {@link MenuForm}
	 * @param action {@link String} specifying with which action ("create", "save" or "to_new") the form has been
	 * submitted to determine if a new entry needs to be created or an exiting entry edited
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({"/menu/create", "/menu/create/{dayIndex}", "/menu/edit/{entry}"})
	public String dishCreated(
		@PathVariable(required = false) MenuEntry entry,
		@PathVariable(required = false) String dayIndex,
		Model model,
		@ModelAttribute("week") Week currentWeek,
		@ModelAttribute("selectedDishID") Optional<Product.ProductIdentifier> selectedDishId,
		@ModelAttribute("dishSearch") DishSearch dishSearch,
		@Valid @ModelAttribute("menuForm") MenuForm menuForm,
		BindingResult bindingResult,
		@RequestParam(value="action") String action,
		HttpServletRequest request
	){
		Dish selectedDish = selectedDishId.flatMap(menuManagement::findDishById).orElse(null);

		if(
			selectedDish != null &&
			!action.equals("to_new") &&
			!menuManagement.findEntryByDate(menuForm.getServeDate(), Sort.unsorted()).filter(
				e -> e.getDish().equals(selectedDish) && !e.equals(entry)
			).isEmpty()
		){
			bindingResult.reject("menu.form.error.entryWithSameDishExists");
		}

		if(
			menuForm.getServeDate() != null &&
			(menuForm.getServeDate().isBefore(TimeManagement.getCurrentDate()) ||
			menuForm.getServeDate().getDayOfWeek().equals(DayOfWeek.SATURDAY) ||
			menuForm.getServeDate().getDayOfWeek().equals(DayOfWeek.SUNDAY))
		){
			bindingResult.rejectValue("serveDate", "menu.form.date", "menu.form.date.invalid");
		}

		if(!action.equals("cancel") && bindingResult.hasErrors()) {
			if(entry == null) {
				return createDish(currentWeek, dishSearch, selectedDishId, dayIndex, model, menuForm, request);
			}
			return editDish(dishSearch, selectedDishId, entry, model, menuForm, request);
		}

		model.addAttribute("selectedDishID", Optional.empty());
		model.addAttribute("dishSearch", new DishSearch(""));

		createEntry(entry, selectedDish, menuForm, model, action);

		return "redirect:/menu";
	}

	/**
	 * handles entry creation/modification to reduce complexity of dishCreated method
	 *
	 * @param entry {@link MenuEntry} that gets modified. Can be {@literal null} if a new entry should be created.
	 * @param selectedDish currently selected {@link Dish} in the entry editing/creation view.
	 * Can be {@literal null} if a no dish is selected.
	 * @param menuForm {@link MenuForm} containing the dish/entry creation info entered by the admin
	 * @param model {@link Model} storing the current view's data
	 * @param action {@link String} specifying with which action ("create", "save" or "to_new") the form has been
	 * submitted to determine if a new entry needs to be created or an exiting entry edited
	 */
	private void createEntry(MenuEntry entry, Dish selectedDish, MenuForm menuForm, Model model, String action){
		if(entry == null) {
			if(!action.equals("create")){
				return;
			}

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
		} else if(action.equals("save")) {
			if(selectedDish != null) {
				selectedDish.fromForm(menuForm);
				entry.setDish(selectedDish);
				menuManagement.saveEntry(entry);
			}else {
				entry.getDish().fromForm(menuForm);
			}
			menuManagement.saveDish(entry.getDish());
		} else if(action.equals("to_new")) {
			Dish dish = menuForm.toDish();
			menuManagement.saveDish(dish);
			Day day = new Day(menuForm.getServeDate());
			entry.setDish(dish);
			entry.setServeDay(day);
			menuManagement.saveEntry(entry);
		}
	}

	/**
	 * sets the currently selected dish
	 *
	 * @param currentWeek the week of the menu that is currently being looked at
	 * @param entry optional {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of
	 * the menu entry's id when an existing entry is edited
	 * @param dayIndex optional {@link String} path variable storing a string representation of the index of the day
	 * in the current week when a dish should be created (1 = Monday, 5 = Friday)
	 * @param dish {@link Dish} that got selected
	 * @param model {@link Model} storing the current view's data
	 * @param menuForm the {@link MenuForm} containing the data to create or edit an entry
	 * @param action {@link String} specifying with which action ("select", "clear") the form has been
	 * submitted to determine if a dish has been selected or if the selection has been cleared
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({
		"/menu/create/set_dish/{dish}",
		"/menu/create/{dayIndex}/set_dish/{dish}",
		"/menu/edit/{entry}/set_dish/{dish}"
	})
	public String setDish(
		@ModelAttribute("week") Week currentWeek,
		@PathVariable(required = false) MenuEntry entry,
		@PathVariable(required = false) String dayIndex,
		@PathVariable Dish dish,
		Model model,
		MenuForm menuForm,
		@RequestParam(value="action") String action,
		HttpServletRequest request,
		RedirectAttributes redirectAttributes
	){
		if(action.equals("clear")) {
			model.addAttribute("selectedDishID", Optional.empty());
		} else if(action.equals("select")) {
			LocalDate serveDate = LocalDate.now();

			if (entry != null) {
				serveDate = entry.getDate();
			} else if (dayIndex != null && !dayIndex.isEmpty()) {
				int day = 0;

				try {
					day = Integer.parseInt(dayIndex);
				} catch (NumberFormatException e) {
					return "redirect:/menu";
				}

				serveDate = currentWeek.getDate().plusDays(day - 1L);
			}

			menuForm.fromDish(dish, serveDate);

			model.addAttribute("selectedDishID", Optional.of(dish.getId()));

			redirectAttributes.addFlashAttribute("menuForm", menuForm);
		}

		return "redirect:" + request.getRequestURI().substring(0, request.getRequestURI().lastIndexOf("/set_dish"));
	}

	/**
	 * Helper class for storing dish search queries.
	 */
	public static class DishSearch{
		private String query;

		/**
		 * Constructs a DishSearch with the given query string.
		 *
		 * @param query the search query string
		 */
		public DishSearch(String query){
			this.query = query;
		}

		/**
		 * Returns the current search query.
		 *
		 * @return the search query string
		 */
		public String getQuery(){
			return query;
		}

		/**
		 * Sets the search query.
		 *
		 * @param query the search query string to set
		 */
		public void setQuery(String query){
			this.query = query;
		}
	}

	/**
	 * handles searching for a dish in the menu entry creation/editing view
	 *
	 * @param search {@link DishSearch} containing the search query
	 * @param action {@link String} specifying with which action ("clear") the form has been
	 * submitted to determine if the search should be cleared or kept (any other action other than "clear")
	 * @param model {@link Model} storing the current view's data
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({"/menu/create/search_dish", "/menu/create/*/search_dish", "/menu/edit/*/search_dish"})
	public String searchDish(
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
	 * Removes a {@link MenuEntry} from the {@link MenuEntryRepository} and deletes all {@link MenuOrder} objects
	 * related to this entry from the {@link canteen.orders.MenuOrderRepository}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu
	 * entry's id that needs to be deleted
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/menu/delete/{entry}")
	public String deleteEntry(@PathVariable MenuEntry entry){
		menuManagement.removeEntry(entry);
		return "redirect:/menu";
	}

	/**
	 * Removes a {@link Dish}
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param selectedDishId {@link Optional} of {@link org.salespointframework.catalog.Product.ProductIdentifier}
	 * containing the currently selected dish's identifier or empty if no dish is selected
	 * @param dish {@link Dish} that needs to be deleted
	 * @param model {@link Model} storing the current view's data
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({
		"/menu/create/delete_dish/{dish}",
		"/menu/create/*/delete_dish/{dish}",
		"/menu/edit/*/delete_dish/{dish}"
	})
	public String deleteDish(
		@ModelAttribute("selectedDishID") Optional<Product.ProductIdentifier> selectedDishId,
		@PathVariable Dish dish,
		Model model,
		HttpServletRequest request
	){
		if(selectedDishId.isPresent() && dish.getId().equals(selectedDishId.get())) {
			model.addAttribute("selectedDishID", Optional.empty());
		}

		menuManagement.removeDish(dish);

		return "redirect:" + request.getRequestURI().substring(0, request.getRequestURI().lastIndexOf("/delete_dish"));
	}

	/**
	 * Posts the current week's menu so it isn't in editing mode and can be seen by non Admin users.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @param currentWeek the week of the menu that is currently being looked at
	 * @param bindingResult {@link BindingResult} containing potential errors when posting the menu
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/post")
	public String postMenu(Model model, @ModelAttribute("week") Week currentWeek, BindingResult bindingResult){
		String result = menuManagement.postMenu(currentWeek);

		if(!result.isEmpty()){
			bindingResult.reject(result);
			model.addAttribute("postError", result);
		}else{
			model.addAttribute("postError", "");
		}

		return "redirect:/menu";
	}

	/**
	 * Sets the current week's menu into editing mode so it can be edited and not be seen by non Admin users.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param currentWeek the week of the menu that is currently being looked at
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
