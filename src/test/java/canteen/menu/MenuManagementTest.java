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

class MenuManagementTest {

	MenuEntryRepository entryRepo = mock(MenuEntryRepository.class);
	DishCatalog dishRepo = mock(DishCatalog.class);
	ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

	MenuManagement management = new MenuManagement(entryRepo, dishRepo, eventPublisher);

	@Test
	void addEntrySetsStatusEditing() {
		MenuEntry entry = mock(MenuEntry.class);
		Week week = new Week(LocalDate.now());
		when(entry.getServeDay()).thenReturn(new Day(1, week));

		management.saveEntry(entry);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.EDITING);
		verify(entryRepo).save(entry);
	}

	@Test
	void removeEntrySetsStatusEditing() {
		MenuEntry entry = mock(MenuEntry.class);
		Week week = new Week(LocalDate.now());
		when(entry.getServeDay()).thenReturn(new Day(1, week));

		management.removeEntry(entry);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.EDITING);
		verify(entryRepo).delete(entry);
	}

	@Test
	void postMenuSetsEmpty() {
		Week week = new Week(LocalDate.now());
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.empty());
		when(entryRepo.findAll()).thenReturn(Streamable.empty());

		management.postMenu(week);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.EMPTY);
	}

	@Test
	void postMenuSetsPosted() {
		Week week = new Week(LocalDate.now());
		MenuEntry entry = mock(MenuEntry.class);
		when(entryRepo.findByDate(any(), any())).thenReturn(Streamable.of(entry));
		when(entryRepo.findAll()).thenReturn(Streamable.of(entry));
		when(entry.getServeDay()).thenReturn(new Day(week.getDate()));

		management.postMenu(week);

		assertThat(management.getMenuStatus(week)).isEqualTo(MenuManagement.MenuStatus.POSTED);
	}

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
