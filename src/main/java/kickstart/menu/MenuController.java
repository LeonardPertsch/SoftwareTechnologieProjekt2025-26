package kickstart.menu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Controller
public class MenuController {
	private final MenuManagement menuManagement;

	private static final Logger logger = LoggerFactory.getLogger(MenuController.class);

	MenuController(MenuManagement menuManagement) {
		this.menuManagement = menuManagement;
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
	String menu(@PathVariable String weekString, Model model) {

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

		List<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>> menu = new ArrayList<AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>>(5);
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("monday", menuManagement.entryList(new Day(1, week))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("tuesday", menuManagement.entryList(new Day(2, week))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("wednesday", menuManagement.entryList(new Day(3, week))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("thursday", menuManagement.entryList(new Day(4, week))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("friday", menuManagement.entryList(new Day(5, week))));

		int rowCount = 0;
		for(var day : menu){
			rowCount = Math.max(rowCount, day.getValue().size());
		}

		model.addAttribute("week", week);
		model.addAttribute("menu", menu);
		model.addAttribute("editing", menuManagement.getMenuStatus(week) == MenuManagement.MenuStatus.EDITING);
		model.addAttribute("rowCount", rowCount);

		return "menu";
	}

	@GetMapping("/menu/post")
	String postMenu(Model model){
		menuManagement.postMenu(menuManagement.getCurrentWeek());
		return "redirect:/menu";
	}

	@GetMapping("/menu/edit")
	String editMenu(Model model){
		menuManagement.editMenu(menuManagement.getCurrentWeek());
		return "redirect:/menu";
	}

	@GetMapping({"/menu/create/{dayIndex}", "/menu/create"})
	public String createDish(@PathVariable(required = false) String dayIndex, Model model, MenuForm menuForm){
		LocalDate date;
		if(dayIndex != null && !dayIndex.isEmpty()) {
			int day;
			try {
				day = Integer.parseInt(dayIndex) + 1;
			} catch (NumberFormatException e) {
				return "redirect:/menu";
			}

			date = new Day(day, menuManagement.getCurrentWeek()).getDate();
		}else{
			date = LocalDate.now();
		}

		menuForm.setServeDate(date);
		model.addAttribute("menuForm", menuForm);
		return "menuForm";
	}

	@PostMapping("/menu/create")
	public String dishCreated(@ModelAttribute("menuForm") MenuForm menuForm){
		Dish dish = menuForm.toDish();
		Day day = new Day(menuForm.getServeDate());
		menuManagement.addDish(dish);
		menuManagement.addEntry(new MenuEntry(dish, day));
		menuManagement.setCurrentWeek(day.getWeek());

		logger.info("Created new custom dish for week {} of year {}", day.getWeek().getCalendarWeek(), day.getWeek().getYear());
		return "redirect:menu";
	}

	@PostMapping("/menu/delete/{deleteInfo}")
	public String deleteDish(@PathVariable String deleteInfo){
		String[] subStrings = deleteInfo.split("_");
		if(subStrings.length == 4) {
			int year;
			byte calendarWeek;
			int col, row;
			try {
				year = Integer.parseInt(subStrings[0]);
				calendarWeek = Byte.parseByte(subStrings[1]);
				col = Integer.parseInt(subStrings[2]);
				row = Integer.parseInt(subStrings[3]);
			} catch (NumberFormatException e) {
				return "redirect:/menu";
			}

			byte weekDay = (byte)(col + 1);

			Day day = new Day(weekDay, new Week(calendarWeek, year));
			menuManagement.removeEntry(menuManagement.entryList(day).get(row));
		}

		return "redirect:/menu";
	}
}
