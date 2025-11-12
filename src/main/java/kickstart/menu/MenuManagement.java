package kickstart.menu;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

@Service
@Transactional
public class MenuManagement {

	private final MenuEntryRepository entryRepository;
	private final DishRepository dishRepository;

	private Week currentWeek = new Week(LocalDate.now());

	private HashMap<Week, MenuStatus> menuStatuses = new HashMap<>();

	MenuManagement(MenuEntryRepository entryRepository, DishRepository dishRepository) {
		Assert.notNull(entryRepository, "MenuEntryRepository must not be null!");
		Assert.notNull(dishRepository, "DishRepository must not be null!");

		this.entryRepository = entryRepository;
		this.dishRepository = dishRepository;
	}

	public Week getCurrentWeek() {
		return currentWeek;
	}

	public void setCurrentWeek(Week currentWeek) {
		this.currentWeek = currentWeek;
	}

	public void addEntry(MenuEntry entry) {
		entryRepository.save(entry);

		menuStatuses.put(entry.getServeDay().getWeek(), MenuStatus.EDITING);
	}

	public void removeEntry(MenuEntry entry) {
		entryRepository.delete(entry);

		menuStatuses.put(entry.getServeDay().getWeek(), MenuStatus.EDITING);
	}

	public void postMenu(Week week){
		boolean empty = true;
		for(int i = 1; i <= 5; i++) {
			if(!findEntryByDay(new Day(i, week), Sort.by(Sort.Direction.ASC, "date")).isEmpty()){
				empty = false;
				break;
			}
		}

		if(empty){
			menuStatuses.remove(week);
		}else{
			menuStatuses.put(week, MenuStatus.POSTED);
		}

		//TODO: update subscriptions and orders. It is probably necessary to keep track of changed menu entries
	}

	public void editMenu(Week week){
		menuStatuses.put(week, MenuStatus.EDITING);
	}

	public MenuStatus getMenuStatus(Week week){
		return menuStatuses.getOrDefault(week, MenuStatus.EMPTY);
	}

	public void saveDish(Dish dish) {
		dishRepository.save(dish);
	}

	public void removeDish(Dish dish) {
		dishRepository.delete(dish);
	}

	public void removeDishById(Dish.DishIdentifier id) {
		dishRepository.deleteById(id);
	}

	public Streamable<MenuEntry> findEntryByDate(LocalDate date, Sort sort){
		return entryRepository.findByDate(date, sort);
	}

	public Streamable<MenuEntry> findEntryByDay(Day day, Sort sort){
		return entryRepository.findByDate(day.getDate(), sort);
	}

	public ArrayList<MenuEntry> entryList(Day day){
		return new ArrayList<MenuEntry>(findEntryByDay(day, Sort.by(Sort.Direction.DESC, "date")).stream().toList());
	}

	public Streamable<Dish> findAllDishes(){
		return dishRepository.findAll();
	}

	public Streamable<Dish> findDishByName(String name, Sort sort){
		return dishRepository.findByName(name, sort);
	}

	public enum MenuStatus {
		EMPTY,
		EDITING,
		POSTED
	}
}
