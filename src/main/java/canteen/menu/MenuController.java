package canteen.menu;

import canteen.time.Day;
import canteen.time.TimeManagement;
import canteen.time.Week;
import jakarta.validation.Valid;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;
import canteen.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

/**
 * Controls the program flow of the menu system
 */
@Controller
@SessionAttributes("week")
public class MenuController {
	private final MenuManagement menuManagement;

	private final MenuOrderManagement menuOrderManagement;

	/**
	 * Creates a new MenuController with a given {@link MenuManagement}.
	 *
	 * @param menuManagement {@link MenuManagement} object that provides functionality for managing the menu
	 * including {@link MenuEntry} and {@link Dish} objects. Must not be {@literal  null}
	 */
	MenuController(MenuManagement menuManagement, MenuOrderManagement menuOrderManagement) {
		if(menuManagement == null) {
			throw new NullPointerException("Failed to create MenuController. menuManagement must not be null");
		}
		if(menuOrderManagement == null) {
			throw new NullPointerException("Failed to create MenuController. menuOrderManagement must not be null");
		}

		this.menuManagement = menuManagement;
		this.menuOrderManagement = menuOrderManagement;
	}

	@ModelAttribute("week")
	public Week createWeek() {
		return new Week(LocalDate.now());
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
			if(subStrings[2].equals("next")) {
				currentWeek.increment();
			}else if(subStrings[2].equals("prev")) {
				currentWeek.decrement();
			}

			return "redirect:/menu";
		}

		String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday"};
		boolean[] canRequest = new boolean[days.length];
		boolean[] canOrder = new boolean[days.length];

		int rowCount = 0;
		List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu = new ArrayList<>(5);
		for(int i = 0; i < days.length; i++) {
			Day day = new Day(i + 1, currentWeek);
			menu.add(new AbstractMap.SimpleEntry<>(days[i], menuManagement.entryList(day)));

			canRequest[i] =
				!day.getDate().isBefore(TimeManagement.getCurrentDate()) &&
				!TimeManagement.inOrderDeadline(day.getDate());

			canOrder[i] = TimeManagement.inOrderDeadline(day.getDate());

			rowCount = Math.max(rowCount, menu.get(i).getValue().size());
		}

		var orderedEntries = new ArrayList<MenuEntry.MenuEntryIdentifier>(Collections.nCopies(days.length, null));
		var requestedEntries = new ArrayList<MenuEntry.MenuEntryIdentifier>(Collections.nCopies(days.length, null));

		if(userAccount.isPresent()) {
			fillOrdersAndRequests(userAccount.get(), currentWeek, orderedEntries, requestedEntries);

			var account = userAccount.get();

			boolean needsProfileCompletion = account.hasRole(UserManagement.USER_ROLE) &&
				!account.hasRole(UserManagement.STUDENT) &&
				!account.hasRole(UserManagement.EMPLOYEE) &&
				!account.hasRole(UserManagement.EXTERNAL);

			model.addAttribute("needsProfileCompletion", needsProfileCompletion);
			model.addAttribute("isSubscribed", menuOrderManagement.isSubscribed(userAccount.get()));
		}else{
			model.addAttribute("needsProfileCompletion", false);
			model.addAttribute("isSubscribed", false);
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

		return "menu";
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
	@GetMapping({"/menu/create", "/menu/create/{dayIndex}"})
	public String createDish(
		@ModelAttribute("week") Week currentWeek,
		@PathVariable(required = false) String dayIndex,
		Model model,
		MenuForm menuForm
	){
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
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", false);
		model.addAttribute("dayIndex", day <= 0 ? "" : "/" + day);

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
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping({"/menu/create", "/menu/create/{dayIndex}", "/menu/edit/{entry}"})
	public String dishCreated(
		@PathVariable(required = false) MenuEntry entry,
		@PathVariable(required = false) String dayIndex,
		Model model,
		@ModelAttribute("week") Week currentWeek,
		@Valid @ModelAttribute("menuForm") MenuForm menuForm,
		BindingResult bindingResult,
		@RequestParam(value="action") String action
	){
		if(bindingResult.hasErrors()) {
			if(entry == null) {
				return createDish(currentWeek, dayIndex, model, menuForm);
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

				model.addAttribute("week", day.getWeek());
			}
		}else if(action.equals("save")) {
			entry.getDish().fromForm(menuForm);
			menuManagement.saveDish(entry.getDish());
		}else if(action.equals("to_new")) {
			Dish dish = menuForm.toDish();
			menuManagement.saveDish(dish);

			Day day = new Day(menuForm.getServeDate());
			entry.setDish(dish);
			entry.setServeDay(day);
			menuManagement.saveEntry(entry);
		}

		return "redirect:/menu";
	}

	/**
	 * Removes a {@link MenuEntry} from the {@link MenuEntryRepository} and deletes all {@link MenuOrder} objects
	 * related to this entry from the {@link canteen.orders.MenuOrderRepository}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu
	 * entry's id that needs to be deleted
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/menu/delete/{entry}")
	public String deleteDish(@PathVariable MenuEntry entry){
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

	/**
	 * Initialize a {@link MenuForm} for editing an existing {@link MenuEntry} and the corresponding {@link Dish}.
	 * Can only be called for users with the role ADMIN.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu
	 * entry's id that should be edited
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
}
