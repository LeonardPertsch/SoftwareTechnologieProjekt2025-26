package canteen.user;

import canteen.menu.MenuEntry;
import canteen.menu.MenuManagement;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;
import canteen.time.TimeManagement;
import canteen.user.pin.UserPin;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.salespointframework.payment.Cash;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * handles the order view for the kitchen staff
 */
@Controller
@RequestMapping("kitchenstaff")
public class KitchenStaffController {

    private final MenuOrderManagement orderManagement;
    private final UserManagement userManagement;
    private final MenuManagement menuManagement;


	/**
	 * Creates a new KitchenStaffController with the specified management services.
	 *
	 * @param orderManagement {@link MenuOrderManagement} for managing orders
	 * @param userManagement {@link UserManagement} for managing users
	 * @param menuManagement {@link MenuManagement} for managing menu entries
	 */
    public KitchenStaffController(MenuOrderManagement orderManagement, UserManagement userManagement, MenuManagement menuManagement) {
        this.orderManagement = orderManagement;
        this.userManagement = userManagement;
        this.menuManagement = menuManagement;
    }

    /**
     * Shows the kitchen staff dashboard with navigation cards.
     *
     * @param model {@link Model} storing the current view's data
     * @return a {@link String} containing the view name
     */
    @GetMapping
    public String kitchenStaffDashboard(Model model) {
        model.addAttribute("view", "dashboard");
        return "kitchenstaff";
    }

	/**
	 * Represents a row in the order overview containing date, dish name, and count.
	 *
	 * @param serveDate The date the dish will be served
	 * @param dishName The name of the dish
	 * @param count The number of orders for this dish on this date
	 */
    public record OrderRow(LocalDate serveDate, String dishName, long count) { }

    /**
     * Shows all orders for the current week grouped by date and dish.
     *
     * @param model {@link Model} storing the current view's data
     * @return a {@link String} containing the view name
     */
    @GetMapping("/vieworders")
    public String showOrdersForCurrentWeek(Model model) {
        model.addAttribute("view", "vieworders");

        LocalDate today = TimeManagement.getCurrentDate();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate friday = today.with(DayOfWeek.FRIDAY);

        // group orders by date first, then sorted by dish
        List<OrderRow> orders = orderManagement.getRepository().findAll().stream()
                .filter(order -> order.getServeDate() != null)
                .filter(order -> !order.getServeDate().isBefore(monday) && !order.getServeDate().isAfter(friday))
                .collect(Collectors.groupingBy(
                        MenuOrder::getServeDate,
                        Collectors.groupingBy(MenuOrder::getDish, Collectors.counting())
                )).entrySet().stream().flatMap(dateEntry -> dateEntry.getValue().entrySet().stream()
                        .map(dishEntry -> new OrderRow(
                                dateEntry.getKey(),
                                dishEntry.getKey().getName(),
                                dishEntry.getValue()
                        ))
                )
                .sorted(Comparator.comparing(OrderRow::serveDate).thenComparing(OrderRow::dishName)).toList();

        model.addAttribute("orders", orders);
        model.addAttribute("monday", monday);
        model.addAttribute("friday", friday);

        return "kitchenstaff";
    }

	/**
	 * Exports the current week's orders as a PDF document.
	 *
	 * @return {@link ResponseEntity} containing the PDF as a downloadable resource
	 * @throws IOException if PDF generation fails
	 */
    @GetMapping("/vieworders/export")
    public ResponseEntity<Resource> exportOrdersForCurrentWeek() throws IOException {
        LocalDate today = TimeManagement.getCurrentDate();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate friday = today.with(DayOfWeek.FRIDAY);

        List<OrderRow> orders = orderManagement.getRepository().findAll().stream()
                .filter(order -> order.getServeDate() != null)
                .filter(order -> !order.getServeDate().isBefore(monday) && !order.getServeDate().isAfter(friday))
                .collect(Collectors.groupingBy(
                        MenuOrder::getServeDate,
                        Collectors.groupingBy(MenuOrder::getDish, Collectors.counting())
                )).entrySet().stream().flatMap(dateEntry -> dateEntry.getValue().entrySet().stream()
                        .map(dishEntry -> new OrderRow(
                                dateEntry.getKey(),
                                dishEntry.getKey().getName(),
                                dishEntry.getValue()
                        ))
                )
                .sorted(Comparator.comparing(OrderRow::serveDate).thenComparing(OrderRow::dishName)).toList();

        // ab hier pdf
        PDDocument document = new PDDocument();
        PDPage page = new PDPage();
        document.addPage(page);
        PDPageContentStream contentStream = new PDPageContentStream(document, page);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        float yPosition = 750;

        // Header
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
        contentStream.newLineAtOffset(50, yPosition);
        contentStream.showText("Weissbach-Küche");
        contentStream.endText();
        yPosition -= 30;

        // Titel
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
        contentStream.newLineAtOffset(50, yPosition);
        contentStream.showText("Bestellübersicht");
        contentStream.endText();
        yPosition -= 30;

        // Zeitraum
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
        contentStream.newLineAtOffset(50, yPosition);
        contentStream.showText("Zeitraum: " + monday.format(formatter) + " - " + friday.format(formatter));
        contentStream.endText();
        yPosition -= 30;

        // Trennlinie
        contentStream.moveTo(50, yPosition);
        contentStream.lineTo(550, yPosition);
        contentStream.stroke();
        yPosition -= 20;

        // Bestellungen
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

        if (orders.isEmpty()) {
            contentStream.beginText();
            contentStream.newLineAtOffset(50, yPosition);
            contentStream.showText("Keine Bestellungen für diese Woche vorhanden.");
            contentStream.endText();
        } else {
            LocalDate currentDate = null;

            for (OrderRow order : orders) {
                // neue Seite wenn benötigt
                if (yPosition < 50) {
                    contentStream.close();
                    page = new PDPage();
                    document.addPage(page);
                    contentStream = new PDPageContentStream(document, page);
                    contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                    yPosition = 750;
                }

                // Datum
                if (currentDate == null || !currentDate.equals(order.serveDate())) {
                    currentDate = order.serveDate();
                    yPosition -= 10;

                    contentStream.beginText();
                    contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.showText(currentDate.format(formatter));
                    contentStream.endText();
                    yPosition -= 15;

                    contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                }

                // Bestellzeile
                contentStream.beginText();
                contentStream.newLineAtOffset(70, yPosition);
                String line = String.format("%s: %d Mal", order.dishName(), order.count());
                contentStream.showText(line);
                contentStream.endText();
                yPosition -= 15;
            }
        }

        // Footer
        yPosition = 50;
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
        contentStream.newLineAtOffset(50, yPosition);
        contentStream.showText("Erstellt am: " + LocalDate.now().format(formatter));
        contentStream.endText();

        contentStream.close();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        document.save(baos);
        document.close();

        ByteArrayResource pdf = new ByteArrayResource(baos.toByteArray());

        String filename = "Bestellübersicht_KW_" + monday.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

	/**
	 * Searches for a specific order by card ID or pin and date.
	 *
	 * @param cardID the card ID to search for
	 * @param pin the pin to search for
	 * @param date the date to search for
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/searchorder")
	public String searchOrderByCardIDOrPin(
		@RequestParam(required = false) String cardID,
		@RequestParam(required = false) String pin,
		@RequestParam(required = false) String date,
		Model model) {

		date = date != null ? date : TimeManagement.getCurrentDate().toString();

		// Set default values for view
		model.addAttribute("searchCardID", cardID);
		model.addAttribute("searchPin", pin);
		int remainingUses = resolveUser(cardID, pin).map(
			user -> user.getUserPin().map(UserPin::getRemainingUses).orElse(-1)
		).orElse(-1);
		model.addAttribute("remainingPinUsages", remainingUses);
		model.addAttribute("searchDate", date);
		model.addAttribute("currentDate", TimeManagement.getCurrentDate());

		// Only process if required params are present
		if ((cardID != null && !cardID.isBlank()) || (pin != null && !pin.isBlank())) {
			processSearch(cardID, pin, date, model);
		}else{
			model.addAttribute("searchError", "CardID oder PIN angeben");
		}

		return "searchorder";
	}

	/**
	 * Processes the search request and updates the model with results or errors. HELPERMETHOD for searchorderByCardID
	 */
	private void processSearch(String cardID, String pin, String date, Model model) {
		try {
			LocalDate searchDate = LocalDate.parse(date);
			Optional<User> userOptional = resolveUser(cardID, pin);

			if (userOptional.isEmpty()) {
				model.addAttribute("searchError", "Ungültige CardID oder PIN");
				return;
			}

			User user = userOptional.get();

			if ((cardID == null || cardID.isBlank()) && validatePinAndSetError(pin, user, model)) {
				return;
			}

			processOrderSearch(user, searchDate, model);

		} catch (Exception e) {
			model.addAttribute("searchError", "Ungültiges Datum oder andere Fehler.");
		}
	}

	/**
	 * Validates the PIN if provided and sets error message if invalid. HELPER METHOD for searchOrderByCardID
	 *
	 * @return true if PIN is invalid (processing should stop), false otherwise
	 */
	private boolean validatePinAndSetError(String pin, User user, Model model) {
		if (pin != null && !pin.isBlank()) {
			Optional<UserPin> userPin = user.getUserPin();

			if (userPin.isEmpty() || !userPin.get().canBeUsed()) {
				model.addAttribute("searchError", "PIN wurde bereits 3-mal verwendet");
				return true;
			}
		}

		return false;
	}

	private Optional<User> resolveUser(String cardID, String pin) {

		if(pin != null && !pin.isBlank()) {
			return userManagement.getUserRepository().findByUserPin_Pin(pin.trim());
		}
		if(cardID != null && !cardID.isBlank()) {
			return userManagement.getUserRepository().findByCardID(cardID.trim());
		}

		return Optional.empty();
	}

	/**
	 * Processes the order search logic for a specific card ID and date.
	 *
	 * @param searchDate The date to search for
	 * @param model {@link Model} storing the current view's data
	 */
	private void processOrderSearch(User user, LocalDate searchDate, Model model) {

		Optional<MenuOrder> specificOrder = findOrderByUserAndDate(user, searchDate);

		if (specificOrder.isPresent()) {
			handleFoundOrder(specificOrder.get(), user, model);
		} else {
			handleMissingOrder(user.getCardID(), searchDate, model);
		}
	}

	/**
	 * Handles the case when an order is found during search.
	 *
	 * @param order The found {@link MenuOrder}
	 * @param user The {@link User} who placed the order
	 * @param model {@link Model} storing the current view's data
	 */
	private void handleFoundOrder(MenuOrder order, User user, Model model) {
		model.addAttribute("specificOrder", order);
		model.addAttribute("orderUser", user);
	}

	/**
	 * Handles the case when no order is found during search.
	 *
	 * @param cardID The card ID that was searched for
	 * @param searchDate The date that was searched for
	 * @param model {@link Model} storing the current view's data
	 */
	private void handleMissingOrder(String cardID, LocalDate searchDate, Model model) {
		model.addAttribute("searchError", "Keine Bestellung gefunden.");

		if (!searchDate.equals(LocalDate.now())) {
			return;
		}

		// Late order - provide today's menu
		addTodaysMenuForLateOrder(cardID, model);
	}

	/**
	 * Adds today's menu to the model for processing late orders.
	 *
	 * @param cardID The card ID for the late order
	 * @param model {@link Model} storing the current view's data
	 */
	private void addTodaysMenuForLateOrder(String cardID, Model model) {
		try {
			Iterable<MenuEntry> entries = menuManagement.findEntryByDate(LocalDate.now(), Sort.unsorted());
			ArrayList<MenuEntry> todaysMenu = new ArrayList<>();
			entries.forEach(todaysMenu::add);

			if (!todaysMenu.isEmpty()) {
				model.addAttribute("todaysMenuList", todaysMenu);
				model.addAttribute("cardID", cardID);
			}
		} catch (Exception e) {
			// Ignore errors in late order menu retrieval
		}
	}


	/**
	 * Processes a late order submission from the kitchen staff.
	 *
	 * @param cardID The card ID of the user placing the late order
	 * @param entryID The menu entry identifier for the dish being ordered
	 * @return a {@link String} containing the redirect path
	 */
    @PostMapping("/searchorder")
    public String lateOrder(
            @RequestParam String cardID,
            @RequestParam(required = false) MenuEntry.MenuEntryIdentifier entryID) {
        if(cardID != null && entryID != null){
            Optional<User> userOptional = userManagement.getUserRepository().findByCardID(cardID.trim());
            Optional<MenuEntry> entry = menuManagement.findEntryByID(entryID);

            if(userOptional.isPresent() && entry.isPresent()){
                MenuOrder lateOrder = new MenuOrder(userOptional.get().getUserAccount(), entry.get());
                orderManagement.save(lateOrder);


                LocalDate today = LocalDate.now();
                return "redirect:/kitchenstaff/searchorder?cardID=" + cardID.trim() + "&date=" + today;
            }

        }
        return "redirect:/kitchenstaff/searchorder";
    }

    /**
     * Helper method to find an order by card ID and date.
     *
     * @param cardID the card ID to search for
     * @param date the date to search for
     * @return an {@link Optional} containing the {@link MenuOrder} if found
     */
    private Optional<MenuOrder> findOrderByCardIDAndDate(String cardID, LocalDate date) {
        Optional<User> userOptional = userManagement.getUserRepository().findByCardID(cardID);

        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        User user = userOptional.get();

        return orderManagement.getRepository().findByUserAccountIdentifier(user.getUserAccount().getId()).stream()
                .filter(order -> order.getServeDate() != null && order.getServeDate().isEqual(date)).findFirst();
    }

	private Optional<MenuOrder> findOrderByUserAndDate(User user, LocalDate date) {
		return orderManagement.getRepository()
			.findByUserAccountIdentifier(user.getUserAccount().getId())
			.stream()
			.filter(order -> order.getServeDate() != null)
			.filter(order -> order.getServeDate().isEqual(date))
			.findFirst();
	}

	/**
	 * Completes an order by marking it as paid and received.
	 *
	 * @param orderId The order identifier
	 * @param cardID The card ID for redirect purposes
	 * @param pin The pin for updating pin usages
	 * @param date The date for redirect purposes
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
    @PreAuthorize("hasRole('KITCHEN_STAFF')")
	@Transactional
    @PostMapping("/completeorder/{orderId}")
    public String completeOrder(
            @PathVariable String orderId,
            @RequestParam String cardID,
            @RequestParam String pin,
            @RequestParam String date,
            Model model) {

        try {
            MenuOrder order = orderManagement.getOrderManagement()
                    .get(MenuOrder.OrderIdentifier.of(orderId))
                    .orElseThrow();
            if (order.isOpen()) {
                order.setPaymentMethod(Cash.CASH);
                orderManagement.getOrderManagement().payOrder(order);

                order.markAsReceived();

                orderManagement.getOrderManagement().completeOrder(order);

				if(resolveUser(cardID, null).isEmpty()){
					var optionalUser = resolveUser(null, pin);
					optionalUser.flatMap(User::getUserPin).ifPresent(UserPin::use);

					cardID = optionalUser.map(User::getCardID).orElse(null);
				}

				model.addAttribute("successMessage", "Bestellung erfolgreich ausgegeben!");
            }
		} catch (Exception e) {
            model.addAttribute("searchError", "Fehler beim Abschließen der Bestellung: ");
        }

		return "redirect:/kitchenstaff/searchorder?cardID=%s&date=%s".formatted(cardID, date);
    }
}