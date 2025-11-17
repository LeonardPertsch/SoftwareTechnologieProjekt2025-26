package kickstart.user.admin.RegistrationLetter;
import org.springframework.stereotype.Service;

import java.util.Random;


@Service
public class RegistrationCodeService {
	private RegistrationCodeRepository registrationCodeRepository;
	private Random random = new Random();
	StringBuilder stringbuilder = new StringBuilder();

	public RegistrationCodeService(RegistrationCodeRepository registrationCodeRepository) {
		this.registrationCodeRepository = registrationCodeRepository;
	}
	public RegistrationCode generateRegistrationCode() {


		//muss String sein, da Integer keine führenden Nullen erlaubt 001234 --> 1234 (wenn Integer)
		String code;

		//loop bis einzigartiger Code gefunden
		do{
			 stringbuilder.setLength(0);
			for (int i = 0; i < 10; i++) {
				int digit = random.nextInt(10);
				// 0–9 gleichverteilt
				stringbuilder.append(digit);
			}

			code = stringbuilder.toString();
		} while (registrationCodeRepository.existsByCode(code));

		RegistrationCode registrationCode = new RegistrationCode(code);
		return registrationCodeRepository.save(registrationCode);
	}
}
