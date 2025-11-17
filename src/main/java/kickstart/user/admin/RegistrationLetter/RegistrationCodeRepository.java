package kickstart.user.admin.RegistrationLetter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistrationCodeRepository extends JpaRepository<RegistrationCode, Long> {
	boolean existsByCode(String code);
	void deleteByCode(String code);
}
