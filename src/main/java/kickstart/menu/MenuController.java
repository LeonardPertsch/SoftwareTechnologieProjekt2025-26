package kickstart.menu;

import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class MenuController {
	private final MenuManagement menuManagement;

	MenuController(MenuManagement menuManagement) {
		this.menuManagement = menuManagement;
	}

	@GetMapping("/menu/{weekString}")
	String menu(@PathVariable String weekString, Model model) {

		String[] subStrings = weekString.split("_");
		if(subStrings.length < 2) {
			return "redirect:/menu";
		}

		byte calendarWeek;
		int year;
		try {
			calendarWeek = Byte.parseByte(subStrings[1]);
			year = Integer.parseInt(subStrings[0]);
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

		Map<String, Streamable<MenuEntry>> menu = new LinkedHashMap<>();
		menu.put("monday",  menuManagement.findEntryByDay(new Day(week, 1), Sort.by(Sort.Direction.DESC, "date")));
		menu.put("tuesday",  menuManagement.findEntryByDay(new Day(week, 2), Sort.by(Sort.Direction.DESC, "date")));
		menu.put("wednesday",  menuManagement.findEntryByDay(new Day(week, 3), Sort.by(Sort.Direction.DESC, "date")));
		menu.put("thursday",  menuManagement.findEntryByDay(new Day(week, 4), Sort.by(Sort.Direction.DESC, "date")));
		menu.put("friday",  menuManagement.findEntryByDay(new Day(week, 5), Sort.by(Sort.Direction.DESC, "date")));

		model.addAttribute("week", week);
		model.addAttribute("menu", menu);

		return "menu";
	}
}
