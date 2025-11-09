package kickstart.menu;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;

@Service
@Transactional
public class MenuManagement {

	private final MenuEntryRepository entryRepository;
	private final DishRepository dishRepository;

	MenuManagement(MenuEntryRepository entryRepository, DishRepository dishRepository) {
		Assert.notNull(entryRepository, "MenuEntryRepository must not be null!");
		Assert.notNull(dishRepository, "DishRepository must not be null!");

		this.entryRepository = entryRepository;
		this.dishRepository = dishRepository;
	}

	public void addEntry(MenuEntry entry) {
		entryRepository.save(entry);
	}

	public void removeEntry(MenuEntry entry) {
		entryRepository.delete(entry);
	}

	public void addDish(Dish dish) {
		dishRepository.save(dish);
	}

	public void removeDish(Dish dish) {
		dishRepository.delete(dish);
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
}
