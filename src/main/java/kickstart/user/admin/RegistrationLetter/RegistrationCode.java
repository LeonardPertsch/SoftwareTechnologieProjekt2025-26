package kickstart.user.admin.RegistrationLetter;



import jakarta.persistence.*;

@Entity
@Table(name = "REGISTRATION_CODES")
public class RegistrationCode {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true)
	private String code;

	protected RegistrationCode() {}

	public RegistrationCode(String code) {
		this.code = code;
	}

	public Long getId() { return id; }
	public String getCode() { return code; }
}
