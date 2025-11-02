package kickstart.user;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

interface UserRepository extends CrudRepository<User, User.UserIdentifier> {

	@Override
	Streamable<User> findAll();
}
