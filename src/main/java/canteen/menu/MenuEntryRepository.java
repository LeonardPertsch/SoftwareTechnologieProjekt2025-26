package canteen.menu;

import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.time.LocalDate;

/**
 * A repository interface to manage {@link MenuEntry} instances.
 */
public interface MenuEntryRepository extends CrudRepository<MenuEntry, MenuEntry.MenuEntryIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<MenuEntry> findAll();

	/**
	 * Returns a {@link Streamable} of {@link MenuEntry} objects with a certain date and a sorting order specified with a {@link Sort}
	 *
	 * @param date {@link LocalDate} for which all menu entries with this serve date should be returned.
	 * @param sort {@link Sort} specifying the sorting order of the returned objects.
	 *
	 * @return a {@link Streamable} of {@link MenuEntry} objects.
	 */
	Streamable<MenuEntry> findByDate(LocalDate date, Sort sort);

	/**
	 * Returns a {@link Streamable} of {@link MenuEntry} objects with a certain {@link Dish} and a sorting order specified with a {@link Sort}
	 *
	 * @param dish {@link Dish} for which all menu entries with this dish should be returned.
	 * @param sort {@link Sort} specifying the sorting order of the returned objects.
	 *
	 * @return a {@link Streamable} of {@link MenuEntry} objects.
	 */
	Streamable<MenuEntry> findByDish(Dish dish, Sort sort);
}
