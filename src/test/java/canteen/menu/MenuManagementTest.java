package canteen.menu;

import canteen.time.Day;
import canteen.time.Week;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.util.Streamable;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * AT0200 SHOW MENU
 * AT0209 ADMIN: CREATE MENU (valid)
 * AT0210 ADMIN: CREATE MENU (invalid - no veg. option)
 * AT0211 ADMIN: EDIT MENU (valid)
 * AT0212 ADMIN: EDIT MENU (invalid)
 * AT0213 ADMIN: CREATE MENU (invalid - to many or little dish)
 */
class MenuManagementTest {

	MenuEntryRepository entryRepo = mock(MenuEntryRepository.class);
	DishCatalog dishRepo = mock(DishCatalog.class);
	ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

	MenuManagement management = new MenuManagement(entryRepo, dishRepo, eventPublisher);

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void addEntrySetsStatusEditing() {
		MenuEntry entry = mock(MenuEntry.class);
		Week week = new Week(LocalDate.now());
		when(entry.getServeDay()).thenReturn(new Day(1, week));

		management.saveEntry(entry);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.EDITING);
		verify(entryRepo).save(entry);
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void removeEntrySetsStatusEditing() {
		MenuEntry entry = mock(MenuEntry.class);
		Week week = new Week(LocalDate.now());
		when(entry.getServeDay()).thenReturn(new Day(1, week));
		when(entry.getId()).thenReturn(new MenuEntry.MenuEntryIdentifier());
		when(entryRepo.existsById(entry.getId())).thenReturn(true);

		management.removeEntry(entry);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.EDITING);
		verify(entryRepo).delete(entry);
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void removeEntryPublishesEvent() {
		MenuEntry entry = mock(MenuEntry.class);
		Week week = new Week(LocalDate.now());
		when(entry.getServeDay()).thenReturn(new Day(1, week));
		when(entry.getId()).thenReturn(new MenuEntry.MenuEntryIdentifier());
		when(entryRepo.existsById(entry.getId())).thenReturn(true);

		management.removeEntry(entry);

		verify(eventPublisher).publishEvent(any(MenuManagement.EntryDeletedEvent.class));
	}

	/**
	 * AT0211 ADMIN: EDIT MENU (valid)
	 */
	@Test
	void removeNonExistingEntryDoesntPublishEvent() {
		MenuEntry entry = mock(MenuEntry.class);
		Week week = new Week(LocalDate.now());
		when(entry.getServeDay()).thenReturn(new Day(1, week));
		when(entry.getId()).thenReturn(new MenuEntry.MenuEntryIdentifier());
		when(entryRepo.existsById(any())).thenReturn(false);

		management.removeEntry(entry);

		verify(eventPublisher, never()).publishEvent(any(MenuManagement.EntryDeletedEvent.class));
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void postMenuSetsEmpty() {
		Week week = new Week(LocalDate.now());
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.empty());
		when(entryRepo.findAll()).thenReturn(Streamable.empty());

		management.postMenu(week);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.EMPTY);
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void postMenuSetsPosted() {
		Week week = new Week(LocalDate.now());
		MenuEntry entry = mock(MenuEntry.class);
		Dish dish = mock(Dish.class);
		when(entry.getDish()).thenReturn(dish);
		when(dish.isVegetarian()).thenReturn(true);
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.of(entry, entry));
		when(entryRepo.findAll()).thenReturn(Streamable.of(entry));
		when(entry.getServeDay()).thenReturn(new Day(week.getDate()));

		String result = management.postMenu(week);

		assertThat(result).isEqualTo("");
		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.POSTED);
	}

	/**
	 * AT0209 ADMIN: CREATE MENU (valid)
	 */
	@Test
	void postMenuPublishesEvent() {
		Week week = new Week(LocalDate.now());
		MenuEntry entry = mock(MenuEntry.class);
		Dish dish = mock(Dish.class);
		when(entry.getDish()).thenReturn(dish);
		when(dish.isVegetarian()).thenReturn(true);
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.of(entry, entry));
		when(entryRepo.findAll()).thenReturn(Streamable.of(entry));
		when(entry.getServeDay()).thenReturn(new Day(week.getDate()));

		management.postMenu(week);

		verify(eventPublisher).publishEvent(any(MenuManagement.MenuPostEvent.class));
	}

	/**
	 * AT0210 ADMIN: CREATE MENU (invalid - no veg. option)
	 */
	@Test
	void postMenuDoesntPostWhenNoVegetarian() {
		Week week = new Week(LocalDate.now());
		MenuEntry entry = mock(MenuEntry.class);
		Dish dish = mock(Dish.class);
		when(entry.getDish()).thenReturn(dish);
		// set vegetarian to false
		when(dish.isVegetarian()).thenReturn(false);

		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.of(entry, entry));
		when(entryRepo.findAll()).thenReturn(Streamable.of(entry));
		when(entry.getServeDay()).thenReturn(new Day(week.getDate()));

		String result = management.postMenu(week);

		assertThat(result).isEqualTo("menu.post.error.vegetarianNeeded");
		assertThat(management.getMenuStatus(week)).isNotEqualByComparingTo(MenuManagement.MenuStatus.POSTED);
	}

	/**
	 * AT0213 ADMIN: CREATE MENU (invalid - to many or little dish)
	 */
	@Test
	void postMenuDoesntPostWhenNotEnoughEntries() {
		Week week = new Week(LocalDate.now());
		MenuEntry entry = mock(MenuEntry.class);
		Dish dish = mock(Dish.class);
		when(entry.getDish()).thenReturn(dish);
		when(dish.isVegetarian()).thenReturn(true);

		// only return one entry per day
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.of(entry));

		when(entryRepo.findAll()).thenReturn(Streamable.of(entry));
		when(entry.getServeDay()).thenReturn(new Day(week.getDate()));

		String result = management.postMenu(week);

		assertThat(result).isEqualTo("menu.post.error.invalidEntryAmount");
		assertThat(management.getMenuStatus(week)).isNotEqualByComparingTo(MenuManagement.MenuStatus.POSTED);
	}

	/**
	 * AT0213 ADMIN: CREATE MENU (invalid - to many or little dish)
	 */
	@Test
	void postMenuDoesntPostWhenTooManyEntries() {
		Week week = new Week(LocalDate.now());
		MenuEntry entry = mock(MenuEntry.class);
		Dish dish = mock(Dish.class);
		when(entry.getDish()).thenReturn(dish);
		when(dish.isVegetarian()).thenReturn(true);

		// return five entries per day which is more than the maximum of four
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.of(entry, entry, entry, entry, entry));

		when(entryRepo.findAll()).thenReturn(Streamable.of(entry));
		when(entry.getServeDay()).thenReturn(new Day(week.getDate()));

		String result = management.postMenu(week);

		assertThat(result).isEqualTo("menu.post.error.invalidEntryAmount");
		assertThat(management.getMenuStatus(week)).isNotEqualByComparingTo(MenuManagement.MenuStatus.POSTED);
	}

	/**
	 * AT0200 SHOW MENU
	 */
	@Test
	void entryListReturnsSortedList() {
		MenuEntry e1 = mock(MenuEntry.class);
		MenuEntry e2 = mock(MenuEntry.class);

		when(entryRepo.findByDate(any(), any()))
			.thenReturn(Streamable.of(e1, e2));

		ArrayList<MenuEntry> list = management.entryList(new Day(1, new Week(LocalDate.now())));

		assertThat(list).containsExactly(e1, e2);
	}
}
