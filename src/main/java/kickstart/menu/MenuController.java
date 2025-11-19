package kickstart.menu;

import jakarta.validation.Valid;
import kickstart.orders.MenuOrder;
import kickstart.orders.OrderManagement;
import kickstart.user.User;
import kickstart.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Controls the program flow of the menu system
 */
@Controller
public class MenuController {
	private final MenuManagement menuManagement;

	private final UserManagement userManagement;
	private final OrderManagement orderManagement;

	/**
	 * Creates a new MenuController with a given {@link MenuManagement}.
	 *
	 * @param menuManagement {@link MenuManagement} object that provides functionality for managing the menu including {@link MenuEntry} and {@link Dish} objects. Must not be {@literal  null}
	 */
	MenuController(MenuManagement menuManagement, UserManagement userManagement, OrderManagement orderManagement) {
		if(menuManagement == null) throw new NullPointerException("Failed to create MenuController. menuManagement must not be null");
		if(userManagement == null) throw new NullPointerException("Failed to create MenuController. userManagement must not be null");
		if(orderManagement == null) throw new NullPointerException("Failed to create MenuController. orderManagement must not be null");

		this.menuManagement = menuManagement;
		this.userManagement = userManagement;
		this.orderManagement = orderManagement;
	}

	/**
	 * Redirects the user to the current week's menu when arriving at the /menu url.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/menu")
	String menu(Model model){
		return "redirect:/menu/" + menuManagement.getCurrentWeek().toString();
	}

	/**
	 * Redirects the user to the current week's menu when arriving at the /menu url.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/menu")
	String enterMenu(Model model){
		return "redirect:/menu/" + menuManagement.getCurrentWeek().toString();
	}

	/**
	 * Adds the necessary data to the {@link Model} to display the current week's menu when the user arrives at a /menu/{weekString} url.
	 *
	 * @param weekString {@link String} path variable storing a string representation of the date from the week that should be displayed.
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/menu/{weekString}")
	String menu(@PathVariable String weekString, Model model, @LoggedIn Optional<UserAccount> userAccount) {

		String[] subStrings = weekString.split("_");

		// Early validation for basic structure
		if (!isValidWeekStructure(subStrings)) {
			return "redirect:/menu";
		}

		// Parse week data with validation
		Week week = parseAndValidateWeek(subStrings);
		if (week == null) {
			return "redirect:/menu";
		}

		menuManagement.setCurrentWeek(week);

		// Handle navigation commands
		String navigationResult = handleNavigation(subStrings, week);
		if (navigationResult != null) {
			return navigationResult;
		}

		// Build menu data
		String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday"};
		List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu = buildMenuData(days, week);
		int rowCount = calculateRowCount(menu);

		// Process user orders if user is present
		ArrayList<MenuEntry.MenuEntryIdentifier> orderedEntries = processUserOrders(userAccount, days, week, userManagement, orderManagement);

		model.addAttribute("week", week);
		model.addAttribute("menu", menu);
		model.addAttribute("editing", menuManagement.getMenuStatus(week) == MenuManagement.MenuStatus.EDITING);
		model.addAttribute("rowCount", rowCount);
		model.addAttribute("orderedEntries", orderedEntries);

		return "menu";
	}

	private boolean isValidWeekStructure(String[] subStrings) {
		return subStrings.length >= 2 && subStrings.length <= 3;
	}

	private Week parseAndValidateWeek(String[] subStrings) {
		try {
			int year = Integer.parseInt(subStrings[0]);
			byte calendarWeek = Byte.parseByte(subStrings[1]);
			return new Week(calendarWeek, year);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private String handleNavigation(String[] subStrings, Week week) {
		if (subStrings.length == 3) {
			if (subStrings[2].equals("next")) {
				week.increment();
			} else if (subStrings[2].equals("prev")) {
				week.decrement();
			} else {
				return "redirect:/menu";
			}
			return "redirect:/menu/" + week.toString();
		}
		return null;
	}

	private List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> buildMenuData(String[] days, Week week) {
		List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu = new ArrayList<>(5);
		for (int i = 0; i < days.length; i++) {
			menu.add(new AbstractMap.SimpleEntry<>(days[i], menuManagement.entryList(new Day(i + 1, week))));
		}
		return menu;
	}

	private int calculateRowCount(List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu) {
		int rowCount = 0;
		for (var day : menu) {
			rowCount = Math.max(rowCount, day.getValue().size());
		}
		return rowCount;
	}

	private ArrayList<MenuEntry.MenuEntryIdentifier> processUserOrders(Optional<UserAccount> userAccount,
																	   String[] days, Week week,
																	   UserManagement userManagement,
																	   OrderManagement orderManagement) {
		ArrayList<MenuEntry.MenuEntryIdentifier> orderedEntries = new ArrayList<>(Collections.nCopies(days.length, null));

		if (userAccount.isPresent()) {
			Optional<User> user = userManagement.findUser(userAccount.get());
			if (user.isPresent()) {
				for (int i = 0; i < days.length; i++) {
					ArrayList<MenuEntry> entries = menuManagement.entryList(new Day(i + 1, week));
					orderedEntries.set(i, findOrderedEntry(user.get(), entries, orderManagement));
				}
			}
		}
		return orderedEntries;
	}

	private MenuEntry.MenuEntryIdentifier findOrderedEntry(User user, ArrayList<MenuEntry> entries,
														   OrderManagement orderManagement) {
		for (MenuEntry entry : entries) {
			if (orderManagement.hasOrdered(user, entry)) {
				return entry.getId();
			}
		}
		return null;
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
	@GetMapping({"/menu/create", "/menu/create/{dayIndex}"})
	public String createDish(@PathVariable(required = false) String dayIndex, Model model, MenuForm menuForm){
		LocalDate date;
		int day = 0;
		if(dayIndex != null && !dayIndex.isEmpty()) {
			try {
				day = Integer.parseInt(dayIndex);
			} catch (NumberFormatException e) {
				return "redirect:/menu";
			}

			date = new Day(day, menuManagement.getCurrentWeek()).getDate();
		}else{
			date = LocalDate.now();
		}

		menuForm.setServeDate(date);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", false);
		model.addAttribute("dayIndex", day <= 0 ? "" : "/" + day);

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
		@Valid @ModelAttribute("menuForm") MenuForm menuForm,
		BindingResult bindingResult,
		@RequestParam(value="action", required=true) String action
	){
		if(bindingResult.hasErrors()) {
			if(entry == null) {
				return createDish(dayIndex, model, menuForm);
			}else{
				return editDish(entry, model, menuForm);
			}
		}

		if(entry == null) {
			if(action.equals("create")) {
				Dish dish = menuForm.toDish();
				Day day = new Day(menuForm.getServeDate());
				menuManagement.saveDish(dish);
				menuManagement.saveEntry(new MenuEntry(dish, day));
				menuManagement.setCurrentWeek(day.getWeek());
			}
		}else if(action.equals("save")) {
			entry.getDish().fromForm(menuForm);
			menuManagement.saveDish(entry.getDish());
		}else if(action.equals("to_new")) {
			orderManagement.findByOrder(entry).forEach(orderManagement::removeOrder);
			menuManagement.removeEntry(entry);

			Dish dish = menuForm.toDish();
			Day day = new Day(menuForm.getServeDate());
			menuManagement.saveDish(dish);
			menuManagement.saveEntry(new MenuEntry(dish, day));
		}

		return "redirect:/menu";
	}

	/**
	 * Removes a {@link MenuEntry} from the {@link MenuEntryRepository} and deletes all {@link MenuOrder} objects related to this entry from the {@link kickstart.orders.MenuOrderRepository}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's id that needs to be deleted
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/menu/delete/{entry}")
	public String deleteDish(@PathVariable MenuEntry entry){
		orderManagement.findByOrder(entry).forEach(orderManagement::removeOrder);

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
	public String postMenu(){
		menuManagement.postMenu(menuManagement.getCurrentWeek());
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
	public String editMenu(){
		menuManagement.editMenu(menuManagement.getCurrentWeek());
		return "redirect:/menu";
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
	public String editDish(@PathVariable MenuEntry entry, Model model, MenuForm menuForm){
		menuForm.fromEntry(entry);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", true);
		model.addAttribute("entryId", entry.getId());
		return "menuForm";
	}

	/**
	 * Orders a {@link Dish} for the current user.
	 * Can only be called for users that are logged in.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's id that should be ordered
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/menu/order/{entry}")
	public String orderDish(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount) {
		if (userAccount.isEmpty()) {
			return "redirect:/menu";
		}

		Optional<User> user = userManagement.findUser(userAccount.get());
		if (user.isEmpty()) {
			return "redirect:/menu";
		}

		try {
			MenuOrder menuOrder = new MenuOrder(entry, user.get());
			orderManagement.addOrder(menuOrder);
		} catch (IllegalArgumentException e) {
			// Ignore - order already exists or invalid state
		}

		return "redirect:/menu";
	}

	/**
	 * Cancels an existing {@link MenuOrder} for the current user.
	 * Can only be called for users that are logged in.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's for which the corresponding {@link MenuOrder} should be deleted
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/menu/order_cancel/{entry}")
	public String cancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount) {
		if (userAccount.isPresent()) {
			Optional<User> user = userManagement.findUser(userAccount.get());
			if (user.isPresent()) {
				try {
					MenuOrder menuOrder = new MenuOrder(entry, user.get());
					orderManagement.removeOrder(menuOrder);
				} catch (IllegalArgumentException e) {
					// Ignore: order doesn't exist / already cancelled
				}
			}
		}
		return "redirect:/menu";
	}
}
