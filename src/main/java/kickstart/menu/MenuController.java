package kickstart.menu;

import jakarta.validation.Valid;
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
import java.util.stream.Collectors;

@Controller
public class MenuController {
	private final MenuManagement menuManagement;

	private final UserManagement userManagement;
	private final OrderManagement orderManagement;

	MenuController(MenuManagement menuManagement, UserManagement userManagement, OrderManagement orderManagement) {
		this.menuManagement = menuManagement;
		this.userManagement = userManagement;
		this.orderManagement = orderManagement;
	}

	@GetMapping("/menu")
	String menu(Model model){
		return "redirect:/menu/" + menuManagement.getCurrentWeek().toString();
	}

	@PostMapping("/menu")
	String enterMenu(Model model){
		return "redirect:/menu/" + menuManagement.getCurrentWeek().toString();
	}

	@GetMapping("/menu/{weekString}")
	String menu(@PathVariable String weekString, Model model, @LoggedIn Optional<UserAccount> userAccount) {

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
		menuManagement.setCurrentWeek(week);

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
			Optional<User> user = userManagement.findUser(userAccount.get());

			if(user.isPresent()) {
				for(int i = 0; i < days.length; i++){
					ArrayList<MenuEntry> entries = menuManagement.entryList(new Day(i + 1, week));

					for(MenuEntry entry : entries){
						if(orderManagement.hasOrdered(user.get(), entry)){
							orderedEntries.set(i, entry.getId());
						}
					}
				}
			}
		}

		model.addAttribute("week", week);
		model.addAttribute("menu", menu);
		model.addAttribute("editing", menuManagement.getMenuStatus(week) == MenuManagement.MenuStatus.EDITING);
		model.addAttribute("rowCount", rowCount);
		model.addAttribute("orderedEntries", orderedEntries);

		return "menu";
	}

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
				menuManagement.addEntry(new MenuEntry(dish, day));
				menuManagement.setCurrentWeek(day.getWeek());
			}
		}else if(action.equals("save")) {
			entry.getDish().fromForm(menuForm);
			menuManagement.saveDish(entry.getDish());
		}else if(action.equals("to_new")) {
			menuManagement.removeEntry(entry);

			Dish dish = menuForm.toDish();
			Day day = new Day(menuForm.getServeDate());
			menuManagement.saveDish(dish);
			menuManagement.addEntry(new MenuEntry(dish, day));
		}

		return "redirect:/menu";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/menu/delete/{entry}")
	public String deleteDish(@PathVariable MenuEntry entry){
		menuManagement.removeEntry(entry);

		return "redirect:/menu";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/post")
	public String postMenu(){
		menuManagement.postMenu(menuManagement.getCurrentWeek());
		return "redirect:/menu";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/edit")
	public String editMenu(){
		menuManagement.editMenu(menuManagement.getCurrentWeek());
		return "redirect:/menu";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/menu/edit/{entry}")
	public String editDish(@PathVariable MenuEntry entry, Model model, MenuForm menuForm){
		menuForm.fromEntry(entry);
		model.addAttribute("menuForm", menuForm);
		model.addAttribute("editing", true);
		model.addAttribute("entryId", entry.getId());
		return "menuForm";
	}

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/menu/order/{entry}")
	public String orderDish(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){

		userAccount.map(account -> {

			Optional<User> user = userManagement.findUser(userAccount.get());
			user.ifPresent(value -> {
				MenuOrder menuOrder = new MenuOrder(entry, value);
				try {
					orderManagement.addOrder(menuOrder);
				}catch(IllegalArgumentException ignored){}
			});
			return "redirect:/menu";
		});
		return "redirect:/menu";
	}

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/menu/order_cancel/{entry}")
	public String cancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){

		userAccount.map(account -> {
			Optional<User> user = userManagement.findUser(userAccount.get());
			user.ifPresent(value -> {
				MenuOrder menuOrder = new MenuOrder(entry, value);
				try {
					orderManagement.removeOrder(menuOrder);
				}catch(IllegalArgumentException ignored){}
			});
			return "redirect:/menu";
		});
		return "redirect:/menu";
	}
}
