package canteen.user.pin;

import canteen.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserPinRepository extends JpaRepository<UserPin, Long> {
	Optional<UserPin> findByUser(User user);
	Optional<UserPin> findByPin(String pin);
}
