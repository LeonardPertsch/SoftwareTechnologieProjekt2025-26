package canteen.card;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/admin/card")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminCardController {

	private final CardService cardService;
	private final UserAccountManagement userAccountManagement;
	private final NewCardRequestRepository newCardRequestRepository;

	public AdminCardController(
		CardService cardService,
		UserAccountManagement userAccountManagement,
		NewCardRequestRepository newCardRequestRepository
	) {
		this.cardService = cardService;
		this.userAccountManagement = userAccountManagement;
		this.newCardRequestRepository = newCardRequestRepository;
	}

	/**
	 * Zeigt die Liste aller ausstehenden (PENDING) Chipkarten-Anfragen an.
	 */
	@GetMapping("/requests")
	public String showPendingRequests(Model model) {

		List<NewCardRequest> pendingRequests = cardService.findPendingRequests();

		model.addAttribute("requests", pendingRequests);
		model.addAttribute("view", "card requests"); // WICHTIG: Setzt den view-Parameter

		// 🛑 KORREKTUR des View-Namens, um die Tests zu erfüllen:
		// Wenn admin.html als Layout-Template verwendet wird, aber die Content-View
		// als admin/card/requests liegen soll, muss der korrekte View-Pfad zurückgegeben werden.
		// Wenn alle Admin-Views durch eine Layout-Struktur über das "admin" Template
		// gerendert werden, muss der return-Wert den Pfad der eigentlichen View-Datei sein.
		// Basierend auf Ihren Test-Erwartungen:
		return "admin/card/requests"; // <--- HIER KORRIGIERT!
	}

	/**
	 * Verarbeitet die Genehmigung und den Tausch des Chipkarten-Codes.
	 */
	@PostMapping("/approve")
	public String approveRequest(@RequestParam("requestId") String requestIdString,
								 @LoggedIn Optional<UserAccount> adminAccount,
								 RedirectAttributes redirectAttributes) {

		UserAccount admin = adminAccount.orElseThrow(
			() -> new IllegalStateException("Administrator nicht eingeloggt.")
		);

		try {
			// Konvertiere String UUID zurück zu UUID
			UUID requestId = UUID.fromString(requestIdString);
			cardService.approveAndProcessRequestByUUID(requestId, admin);

			redirectAttributes.addFlashAttribute("successMessage",
				"Anfrage erfolgreich genehmigt und Chipkarte getauscht."
			);

		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Ungültige Anfrage-ID: " + e.getMessage()
			);
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Fehler bei der Genehmigung: " + e.getMessage()
			);
		}

		return "redirect:/admin/card/requests";
	}

	/**
	 * TEMPORÄR: Erstellt einen NewCardRequest zum Testen der Admin-Funktionalität.
	 * MUSS NACH ERFOLGREICHEM TEST ENTFERNT WERDEN!
	 */
	@GetMapping("/test-create-request")
	public String createTestRequest(RedirectAttributes redirectAttributes) {
		// Wir verwenden userAccountManagement, um den UserAccount zu finden,
		// da dies die unter der Haube verwendete Methode ist.
		UserAccount testUserAccount = userAccountManagement.findByUsername("admin@weissbachkueche.de")
			.orElseThrow(() -> new IllegalStateException("Test-User (admin@weissbachkueche.de) nicht gefunden!"));

		try {
			// 1. Hole den neuen, eindeutigen Code vom Service
			String uniqueNewCode = cardService.generateNewCardId();

			// 2. Erstelle das Request-Objekt (muss den UserAccount übergeben)
			NewCardRequest testRequest = new NewCardRequest(testUserAccount, uniqueNewCode);

			// 3. Speichere es in der DB
			newCardRequestRepository.save(testRequest);

			redirectAttributes.addFlashAttribute("successMessage",
				"Test-Anfrage für " + testUserAccount.getEmail() + " mit neuem Code " + uniqueNewCode + " erfolgreich erstellt."
			);
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Fehler beim Erstellen der Testanfrage: " + e.getMessage()
			);
		}

		// 🛑 VERVOLLSTÄNDIGT: Die Methode braucht eine return-Anweisung
		return "redirect:/admin/card/requests";
	}
}