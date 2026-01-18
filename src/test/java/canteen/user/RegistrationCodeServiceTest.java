package canteen.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import canteen.user.admin.RegistrationLetter.RegistrationCodeService;
import canteen.user.admin.RegistrationLetter.RegistrationCode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AT0019 ADMIN CREATES REGISTRATION LETTER
 */
@ExtendWith(MockitoExtension.class)
class RegistrationCodeServiceTest {

	@Mock
	private RegistrationCodeRepository registrationCodeRepository;

	@InjectMocks
	private RegistrationCodeService registrationCodeService;

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void generateRegistrationCode_generatesUniqueCodeAndSaves() {
		when(registrationCodeRepository.existsByCode(any(String.class)))
			.thenReturn(true)
			.thenReturn(false);

		when(registrationCodeRepository.save(any(RegistrationCode.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		RegistrationCode result = registrationCodeService.generateRegistrationCode();

		verify(registrationCodeRepository, times(2)).existsByCode(any(String.class));
		verify(registrationCodeRepository, times(1)).save(any(RegistrationCode.class));

		assertNotNull(result);
		assertEquals(10, result.getCode().length());
		assertTrue(result.getCode().matches("\\d{10}"));
		assertEquals(6, result.getPassword().length());
		assertTrue(result.getPassword().matches("[a-zA-Z]{6}"));
	}

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void generateRegistrationCode_firstAttemptIsUnique() {
		when(registrationCodeRepository.existsByCode(any(String.class)))
			.thenReturn(false);

		when(registrationCodeRepository.save(any(RegistrationCode.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		registrationCodeService.generateRegistrationCode();

		verify(registrationCodeRepository, times(1)).existsByCode(any(String.class));
		verify(registrationCodeRepository, times(1)).save(any(RegistrationCode.class));
	}
}