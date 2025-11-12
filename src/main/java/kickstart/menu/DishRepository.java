package kickstart.menu;

import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

interface DishRepository extends CrudRepository<Dish, Dish.DishIdentifier> {

	@Override
	Streamable<Dish> findAll();

	Streamable<Dish> findByName(String name, Sort sort);
}
