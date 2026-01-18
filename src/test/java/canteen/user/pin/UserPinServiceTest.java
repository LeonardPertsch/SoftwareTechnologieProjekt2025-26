package canteen.user.pin;

import canteen.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
 */
@ExtendWith(MockitoExtension.class)
class UserPinServiceTest {

	@Mock private UserPinRepository repository;
	@Mock private User user;
	@InjectMocks private UserPinService userPinService;

	/**
	 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
	 */
	@Test
	void shouldRetryUpToTenTimesOnCollision() {

		when(repository.save(any(UserPin.class)))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenThrow(new DataIntegrityViolationException("Collision"))
			.thenAnswer(invocation -> invocation.getArgument(0));
		UserPin result = userPinService.createForUser(user);

		assertNotNull(result);
		verify(repository, times(10)).save(any(UserPin.class));
	}

	/**
	 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
	 */
	@Test
	void shouldThrowExceptionAfterTenFailedAttempts() {
		when(repository.save(any(UserPin.class)))
			.thenThrow(new DataIntegrityViolationException("Permanent Collision"));

		assertThrows(IllegalStateException.class, () -> userPinService.createForUser(user));

		verify(repository, times(10)).save(any(UserPin.class));
	}
}
