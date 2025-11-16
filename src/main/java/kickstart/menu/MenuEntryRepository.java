package kickstart.menu;

import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.time.LocalDate;

interface MenuEntryRepository extends CrudRepository<MenuEntry, MenuEntry.MenuEntryIdentifier> {

	@Override
	Streamable<MenuEntry> findAll();

	Streamable<MenuEntry> findByDate(LocalDate date, Sort sort);
}
