package kickstart.menu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Pair;
import org.springframework.data.util.Streamable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class MenuController {
	private final MenuManagement menuManagement;

	private static final Logger logger = LoggerFactory.getLogger(MenuController.class);

	private Week currentWeek = new Week(1, 2025);

	MenuController(MenuManagement menuManagement) {
		this.menuManagement = menuManagement;
	}

	@GetMapping("/menu")
	String menu(Model model){
		return "redirect:/menu/" + currentWeek.toString();
	}

	@PostMapping("/menu")
	String enterMenu(Model model){
		return "redirect:/menu/" + currentWeek.toString();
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
		currentWeek = week;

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
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("monday", menuManagement.entryList(new Day(week, 1))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("tuesday", menuManagement.entryList(new Day(week, 2))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("wednesday", menuManagement.entryList(new Day(week, 3))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("thursday", menuManagement.entryList(new Day(week, 4))));
		menu.add(new AbstractMap.SimpleEntry<String, ArrayList<MenuEntry>>("friday", menuManagement.entryList(new Day(week, 5))));

		int rowCount = 1;
		for(var day : menu){
			rowCount = Math.max(rowCount, day.getValue().size());
		}

		model.addAttribute("week", week);
		model.addAttribute("menu", menu);
		model.addAttribute("rowCount", rowCount);

		return "menu";
	}

	@GetMapping
	String findAllDishes(Model model){
		model.addAttribute("menu", menuManagement.findAllDishes());
		return "menu";
	}

	@PostMapping("/menu/add")
	public String startCreatingDish(){
		return "redirect:/menu/create";
	}

	@GetMapping("/menu/create")
	public String createDish(Model model, MenuForm menuForm){
		model.addAttribute("menuForm", menuForm);
		return "menuForm";
	}

	@PostMapping("/menu/create")
	public String dishCreated(@ModelAttribute("menuForm") MenuForm menuForm){
		var title = menuForm.getTitle();
		var description = menuForm.getDescription();
		var serveDate = menuForm.getServeDate();
		var allergens = menuForm.getAllergens();
		var vegan = menuForm.getVegan();
		var vegetarian = menuForm.getVegetarian();

		ArrayList<Allergens> newAllergens = new ArrayList<>();
		if(!allergens.isEmpty()){
			for(String element : allergens){
				newAllergens.add(Allergens.valueOf(element));
			}
		}

		Dish dish = new Dish(title, description, newAllergens, vegan, vegetarian);
		menuManagement.addDish(dish);
		menuManagement.addEntry(new MenuEntry(dish, new Day(serveDate)));

		logger.info("Created new custom dish");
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

			Day day = new Day(new Week(calendarWeek, year), weekDay);
			menuManagement.removeEntry(menuManagement.entryList(day).get(row));
		}

		return "redirect:/menu";
	}
}
