package canteen.user.admin.RegistrationLetter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * A repository interface to manage {@link RegistrationCode} instances.
 */
@Repository
public interface RegistrationCodeRepository extends JpaRepository<RegistrationCode, Long> {

	/**
	 * Checks if a certain code exists in the repository
	 *
	 * @param code {@link String} that should contain the 10-digit code which's existence should be checked
	 * @return true, if the code already exists. false, if the code doesn't exist yet in the repository
	 */
	boolean existsByCode(String code);


	/**
	 * Finds a registration code by its code string
	 *
	 * @param code {@link String} that should contain the 10-digit code
	 * @return {@link Optional} containing the {@link RegistrationCode} if found
	 */
	Optional<RegistrationCode> findByCode(String code);

	/**
	 * Deletes a certain code from the repository
	 *
	 * @param code {@link String} that should contain the 10-digit code which should be deleted
	 */
	void deleteByCode(String code);
}
