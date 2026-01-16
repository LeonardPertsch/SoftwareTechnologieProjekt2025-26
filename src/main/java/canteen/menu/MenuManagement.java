package canteen.menu;

import canteen.time.Day;
import canteen.time.Week;
import jakarta.transaction.Transactional;
import org.salespointframework.catalog.Product;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * Manages the menu's {@link MenuEntry} and {@link Dish} objects providing functionality to add, save and delete them
 * as well as retrieve them from their repositories.
 * Also keeps track of the status of each week's menu e.g. if it is currently being edited or posted to be visible for
 * all users.
 */
@Service
@Transactional
public class MenuManagement {

	private final MenuEntryRepository entryRepository;
	private final DishCatalog dishRepository;

	private final ApplicationEventPublisher eventPublisher;

	private final HashMap<Week, MenuStatus> menuStatuses = new HashMap<>();

	/**
	 * Creates a MenuManagement object with a {@link MenuEntryRepository} and {@link DishCatalog} as parameters.
	 *
	 * @param entryRepository {@link MenuEntryRepository} persistently storing {@link MenuEntry} objects. Must not be
	 * {@literal  null}
	 * @param dishRepository {@link DishCatalog} persistently storing {@link Dish} objects. Must not be {@literal  null}
	 * @param eventPublisher {@link ApplicationEventPublisher} for publishing events. Must not be {@literal  null}
	 */
	MenuManagement(
		MenuEntryRepository entryRepository,
		DishCatalog dishRepository,
		ApplicationEventPublisher eventPublisher
	) {
		Assert.notNull(entryRepository, "MenuEntryRepository must not be null!");
		Assert.notNull(dishRepository, "DishRepository must not be null!");
		Assert.notNull(eventPublisher, "eventPublisher must not be null!");

		this.entryRepository = entryRepository;
		this.dishRepository = dishRepository;
		this.eventPublisher = eventPublisher;
	}

	/**
	 * Adds a new {@link MenuEntry} to the {@link MenuEntryRepository} or replaces an existing one with the same
	 * {@link MenuEntry.MenuEntryIdentifier}.
	 *
	 * @param entry {@link MenuEntry} that should be saved. Must not be {@literal  null}
	 */
	public void saveEntry(MenuEntry entry) {
		if(entry == null) {
			throw new NullPointerException("entry must not be null!");
		}

		if(entry.getServeDay().getWeekDay() > 5){
			throw new IllegalArgumentException("entry serve date must not be not be on Saturday or Sunday");
		}

		entryRepository.save(entry);

		menuStatuses.put(entry.getServeDay().getWeek(), MenuStatus.EDITING);
	}

	/**
	 * Removes a {@link MenuEntry} from the {@link MenuEntryRepository} if a menu entry with the same
	 * {@link MenuEntry.MenuEntryIdentifier} exists in there.
	 *
	 * @param entry {@link MenuEntry} that should be removed. Can be {@literal  null} in which case nothing happens.
	 */
	public void removeEntry(MenuEntry entry) {
		if(entry != null && entry.getId() != null && entryRepository.existsById(entry.getId())) {
			eventPublisher.publishEvent(new EntryDeletedEvent(entry));

			entryRepository.delete(entry);

			menuStatuses.put(entry.getServeDay().getWeek(), MenuStatus.EDITING);
		}
	}

	/**
	 * Event that gets published when an entry got deleted
	 */
	public static class EntryDeletedEvent {

		/**
		 * Constructs an EntryDeletedEvent for the given menu entry.
		 *
		 * @param entry the menu entry that was deleted
		 */

		public EntryDeletedEvent(MenuEntry entry) {
			this.entry = entry;
		}

		private final MenuEntry entry;

		/**
		 * Returns the deleted menu entry.
		 *
		 * @return the menu entry that was deleted
		 */
		public MenuEntry getEntry() {
			return entry;
		}
	}

	/**
	 * Posts the menu on the given {@link Week} allowing it to be publicly visible and interactable by users and making
	 * it uneditable until it is put into editing mode again with {@link #editMenu(Week)}.
	 *
	 * @param week {@link Week} in which the menu should be posted. Must not be {@literal  null}
	 *
	 * @return String error code when there are less than two dishes or no vegetarian/vegan dishes on a day
	 * or empty string when no error occurred
	 */
	public String postMenu(Week week){
		if(week == null) {
			throw new NullPointerException("Failed to post menu. week must not be null!");
		}

		boolean empty = true;
		for(int i = 1; i <= 5; i++) {
			var entries = findEntryByDate(new Day(i, week).getDate(), Sort.by(Sort.Direction.ASC, "date"));
			if(!entries.isEmpty()){
				if(entries.stream().count() < 2 || entries.stream().count() > 4){
					return "menu.post.error.invalidEntryAmount";
				}

				if(entries.filter(entry -> entry.getDish().isVegetarian()).isEmpty()){
					return "menu.post.error.vegetarianNeeded";
				}

				empty = false;
			}
		}

		if(empty){
			menuStatuses.remove(week);
		}else{
			menuStatuses.put(week, MenuStatus.POSTED);
		}

		eventPublisher.publishEvent(new MenuPostEvent(
			week.getDate(),
			entryRepository.findAll().stream().filter(
				entry -> entry.getServeDay().getWeek().equals(week)
			).toList()
		));

		return "";
	}

	/**
	 * Event that gets published when a menu gets posted.
	 * Stores the date of the first week day for which the menu got posted retrievable with getWeekStart().
	 */
	public static class MenuPostEvent {

		/**
		 * Constructs a MenuPostEvent for the given week and entries.
		 *
		 * @param weekStart the start date of the week for which the menu was posted
		 * @param entries the list of menu entries that were posted
		 */
		public MenuPostEvent(LocalDate weekStart, List<MenuEntry> entries) {
			this.weekStart = weekStart;
			this.entries = entries;
		}

		private final LocalDate weekStart;
		private final List<MenuEntry> entries;

		public LocalDate getWeekStart() {
			return weekStart;
		}

		/**
		 * Returns the list of menu entries that were posted.
		 *
		 * @return list of posted menu entries
		 */
		public List<MenuEntry> getEntries() {
			return entries;
		}
	}

	/**
	 * Puts the menu on the given {@link Week} into editing mode which makes it not visible and interactable by users
	 * and allowing Admins to edit it.
	 * To make it visible for other users again it needs to be posted with {@link #postMenu(Week)}.
	 *
	 * @param week {@link Week} in which the menu should be edited. Must not be {@literal  null}
	 */
	public void editMenu(Week week){
		if(week == null) {
			throw new NullPointerException("Failed to edit menu. week must not be null!");
		}

		menuStatuses.put(week, MenuStatus.EDITING);
	}

	/**
	 * Returns the {@link MenuStatus} of the menu in the given {@link Week}.
	 *
	 * @param week {@link Week} of which the menu status should be returned. Must not be {@literal  null}
	 * @return {@link MenuStatus} showing if the given week's menu is empty, being edited or posted.
	 */
	public MenuStatus getMenuStatus(Week week){
		if(week == null) {
			throw new NullPointerException("Failed to get menu status. week must not be null!");
		}

		return menuStatuses.getOrDefault(week, MenuStatus.EMPTY);
	}

	/**
	 * Returns the map of all menu statuses by week.
	 *
	 * @return HashMap mapping weeks to their menu status
	 */
	public HashMap<Week, MenuStatus> getMenuStatuses() {
		return menuStatuses;
	}

	/**
	 * Adds a new {@link Dish} to the {@link DishCatalog} or replaces an existing one with the same identifier.
	 *
	 * @param dish {@link Dish} that should be saved. Must not be {@literal  null}
	 */
	public void saveDish(Dish dish) {
		if(dish == null) {
			throw new NullPointerException("Failed to save dish. entry must not be null!");
		}

		dishRepository.save(dish);
	}

	/**
	 * Removes a {@link Dish} from the {@link DishCatalog} if a dish with the same identifier exists in there.
	 * Also removes all {@link MenuEntry} objects that reference this dish
	 *
	 * @param dish {@link Dish} that should be removed. Can be {@literal  null} in which case nothing happens.
	 */
	public void removeDish(Dish dish) {
		if(dish != null) {
			for(MenuEntry entry : entryRepository.findByDish(dish, Sort.unsorted())) {
				removeEntry(entry);
			}

			dishRepository.delete(dish);
		}
	}

	/**
	 * Returns a {@link Streamable} of {@link MenuEntry} containing all menu entries in the {@link MenuEntryRepository}
	 * with the given {@link LocalDate} as serve date with a sorting order specified by a {@link Sort} parameter.
	 *
	 * @param date {@link LocalDate} serve date for which all entries should be found
	 * @param sort {@link Sort} for specifying the sorting order of the returned elements
	 * @return {@link Streamable} of {@link MenuEntry} containing all matching menu entries
	 */
	public Streamable<MenuEntry> findEntryByDate(LocalDate date, Sort sort){
		return entryRepository.findByDate(date, sort);
	}

	/**
	 * Returns a {@link Optional} of {@link MenuEntry} containing either the menu entry in the {@link MenuEntryRepository} with the corresponding {@link canteen.menu.MenuEntry.MenuEntryIdentifier} or null.
	 *
	 * @param id {@link canteen.menu.MenuEntry.MenuEntryIdentifier} unique entry identifier
	 * @return {@link Optional} of {@link MenuEntry} containing either null or the entry with the provided id
	 */
	public Optional<MenuEntry> findEntryByID(MenuEntry.MenuEntryIdentifier id){
		return entryRepository.findById(id);
	}

	/**
	 * Returns an {@link ArrayList} of {@link MenuEntry} containing all menu entries with the given {@link Day} as serve
	 * date in the {@link MenuEntryRepository}.
	 *
	 * @param day {@link Day} serve date for which all entries should be found
	 * @return {@link ArrayList} of {@link MenuEntry} containing all matching menu entries
	 */
	public ArrayList<MenuEntry> entryList(Day day){
		return new ArrayList<MenuEntry>(
			findEntryByDate(day.getDate(), Sort.by(Sort.Direction.DESC, "date")).stream().toList()
		);
	}

	/**
	 * Returns a {@link Streamable} of all {@link Dish} objects in the {@link DishCatalog}.
	 *
	 * @return {@link Streamable} of all {@link Dish} objects
	 */
	public Streamable<Dish> findAllDishes(){
		return dishRepository.findAll();
	}

	/**
	 * Returns a {@link Streamable} of all {@link Dish} objects with the specified name in the {@link DishCatalog} with
	 * a sorting order specified by a {@link Sort} parameter.
	 *
	 * @param name {@link String} name for which all dishes should be found
	 * @param sort {@link Sort} for specifying the sorting order of the returned elements
	 * @return {@link Streamable} of all {@link Dish} objects with the given name
	 */
	public Streamable<Dish> findDishByName(String name, Sort sort){
		return dishRepository.findByName(name);
	}

	/**
	 * Returns an Optional containing the dish with the given identifier.
	 *
	 * @param id the product identifier to search for
	 * @return an Optional containing the dish if found, empty otherwise
	 */
	public Optional<Dish> findDishById(Product.ProductIdentifier id){
		return dishRepository.findById(id);
	}

	/**
	 * status of the menu in a certain week to determine if it is empty, being edited or posted.
	 */
	public enum MenuStatus {
		EMPTY,
		EDITING,
		POSTED
	}
}