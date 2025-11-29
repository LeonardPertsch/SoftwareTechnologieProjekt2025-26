package kickstart.menu;

import kickstart.common.Dish;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

/**
 * A repository interface to manage {@link Dish} instances.
 */
interface DishCatalog extends Catalog<Dish> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Dish> findAll();
}
