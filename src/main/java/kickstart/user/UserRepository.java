package kickstart.user;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

//für [UC0031]
import org.salespointframework.useraccount.UserAccount;
import java.util.Optional;

interface UserRepository extends CrudRepository<User, User.UserIdentifier> {

	@Override
	Streamable<User> findAll();

	Optional<User> findByUserAccount(UserAccount userAccount);
}
