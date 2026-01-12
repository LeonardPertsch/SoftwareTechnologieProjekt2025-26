package canteen.user.pin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.YearMonth;

public interface PinSequenceRepository extends JpaRepository<PinSequence, YearMonth> {}