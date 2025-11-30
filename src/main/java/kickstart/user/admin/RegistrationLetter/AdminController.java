package kickstart.user.admin.RegistrationLetter;

import jakarta.validation.Valid;
import kickstart.user.UserRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controls the program flow of admin-exclusive parts of the system.
 */
@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {

	private final RegistrationCodeService registrationCodeService;
	private final RegistrationCodeRepository repository;
	private final UserRepository userRepository;

	/**
	 * Creates a new AdminController with a given {@link RegistrationCodeService} and {@link RegistrationCodeRepository}.
	 *
	 * @param service {@link RegistrationCodeService} that provides functionality for managing {@link kickstart.user.admin.RegistrationLetter.RegistrationCode} objects. Must not be {@literal  null}
	 * @param repository {@link RegistrationCodeRepository} that stores {@link kickstart.user.admin.RegistrationLetter.RegistrationCode} objects. Must not be {@literal  null}
	 */
	public AdminController(RegistrationCodeService service, RegistrationCodeRepository repository, UserRepository userRepository) {
		this.userRepository = userRepository;
		if(service == null) throw new NullPointerException("Failed to create AdminController. service must not be null");
		if(repository == null) throw new NullPointerException("Failed to create AdminController. repository must not be null");

		this.registrationCodeService = service;
		this.repository = repository;
	}

	/**
	 * Adds all existing registration codes to the model when an admin accesses the admin page.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping
	public String adminPage(Model model) {
		var codes = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
		model.addAttribute("codes", codes);

		var customers = userRepository.findAll();
		model.addAttribute("customers", customers);
		return "admin";
	}

	/**
	 * Adds new registration code to the {@link RegistrationCodeRepository} when the admin creates a new one.
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/registration-codes")
	public String createCodeAndRedirect() {
		registrationCodeService.generateRegistrationCode();
		return "redirect:/admin";
	}

	@GetMapping("/registration-letter")
	public String letterForm(Model model, LetterForm letterForm){
		return "registration-letter";
	}

	@PostMapping("/registration-letter")
	public String newLetter(@ModelAttribute("letterForm") @Valid LetterForm form, Errors result) {
		Assert.notNull(form, "Registration letter form must not be null!");
		result.hasErrors();
		if (form.cardIdExists(repository)){
			return "registration-letter";
		}

		return "redirect:/admin/registration-letter";
	}

	@GetMapping("registration-letter-download")
	public ResponseEntity<Resource> downloadLetter(@ModelAttribute("letterForm") LetterForm form) throws IOException {
		ClassPathResource resource = new ClassPathResource("Registration_Letter_template.pdf");

		File temp = File.createTempFile("template", ".pdf");
		try (InputStream is = resource.getInputStream()) {
			Files.copy(is, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}

		PDDocument doc = Loader.loadPDF(temp);

		PDDocumentCatalog catalog = doc.getDocumentCatalog();
		PDAcroForm acroForm = catalog.getAcroForm();
		acroForm.getField("Name").setValue(form.getName());
		acroForm.getField("Vorname").setValue(form.getFirstName());
		acroForm.getField("Datum").setValue(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
		acroForm.getField("Karten-Nr").setValue(form.getCardID());
		acroForm.getField("Passwort").setValue(form.getPassword());

		Path tempPath = Files.createTempFile("letter_filled_", ".pdf");
		doc.save(tempPath.toFile());
		doc.close();

		ByteArrayResource pdf = new ByteArrayResource(Files.readAllBytes(tempPath));

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION,
				"attachment; filename=Registration_Letter.pdf")
			.contentType(MediaType.APPLICATION_PDF)
			.body(pdf);
	}

}
