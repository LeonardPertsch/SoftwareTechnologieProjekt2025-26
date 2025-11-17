package kickstart.menu;

import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;


/**
 * A repository interface to manage {@link Dish} instances.
 */
interface DishRepository extends CrudRepository<Dish, Dish.DishIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Dish> findAll();

	/**
	 * Returns a {@link Streamable} of {@link Dish} objects with a certain name and a sorting order specified with a {@link Sort}
	 *
	 * @param name dish name for which all dishes with this name should be returned.
	 * @param sort {@link Sort} specifying the sorting order of the returned objects.
	 *
	 * @return a {@link Streamable} of {@link Dish} objects.
	 */
	Streamable<Dish> findByName(String name, Sort sort);
}
