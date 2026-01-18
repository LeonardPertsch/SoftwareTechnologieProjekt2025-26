package canteen.user.admin;

import canteen.menu.Dish;
import canteen.statistics.StatisticsService;
import canteen.time.TimeManagement;
import canteen.user.admin.RegistrationLetter.LetterForm;
import canteen.user.admin.RegistrationLetter.RegistrationCode;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import canteen.user.admin.RegistrationLetter.RegistrationCodeService;
import jakarta.validation.Valid;
import canteen.user.User;
import canteen.user.UserRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;


// imports for the export order thingy

import java.util.List;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collectors;

import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;


/**
 * Controls the program flow of admin-exclusive parts of the system.
 */
@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {

	private final RegistrationCodeService registrationCodeService;
	private final StatisticsService statisticsService;
	private final RegistrationCodeRepository registrationRepository;
	private final UserRepository userRepository;

	private final MenuOrderManagement menuOrderManagement;

	/**
	 * Creates a new AdminController with a given {@link RegistrationCodeService} and
	 * {@link RegistrationCodeRepository}.
	 *
	 * @param registrationCodeService {@link RegistrationCodeService} that provides functionality for managing
	 * {@link RegistrationCode} objects. Must not be {@literal  null}
	 * @param statisticsService {@link StatisticsService} that provides statistics functionality.
	 * Must not be {@literal  null}
	 * @param repository {@link RegistrationCodeRepository} that stores {@link RegistrationCode} objects.
	 * Must not be {@literal  null}
	 * @param userRepository {@link UserRepository} that stores {@link User} objects. Must not be {@literal  null}
	 */
	public AdminController(
		RegistrationCodeService registrationCodeService,
		StatisticsService statisticsService,
		RegistrationCodeRepository repository,
		UserRepository userRepository, MenuOrderManagement menuOrderManagement
	) {
		this.menuOrderManagement = menuOrderManagement;
		if(registrationCodeService == null) {
			throw new NullPointerException(
				"Failed to create AdminController. registrationCodeService must not be null"
			);
		}
		if(statisticsService == null) {
			throw new NullPointerException("Failed to create AdminController. statisticsService must not be null");
		}
		if(repository == null) {
			throw new NullPointerException("Failed to create AdminController. repository must not be null");
		}
		if(userRepository == null) {
			throw new NullPointerException("Failed to create AdminController. userRepository must not be null");
		}
		if(menuOrderManagement == null) {
			throw new NullPointerException("Failed to create AdminController. menuOrderManagement must not be null");
		}

		this.registrationCodeService = registrationCodeService;
		this.statisticsService = statisticsService;
		this.registrationRepository = repository;
		this.userRepository = userRepository;
	}

	/**
	 * Shows the admin dashboard with navigation cards.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping
	public String adminDashboard(Model model) {
		model.addAttribute("view", "dashboard");
		return "admin";
	}

	/**
	 * Shows the user management page with all users and registration codes.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/users")
	public String showUsers(Model model) {
		model.addAttribute("view", "users");

		var codes = registrationRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
		model.addAttribute("codes", codes);

		var customers = userRepository.findAll();
		model.addAttribute("customers", customers);

		return "admin";
	}

	/**
	 * Shows the statistics page with revenue, dish counts, and user growth.
	 *
	 * @param date selected date for the statistics view
	 * @param mode view mode (week or month)
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/statistics")
	public String showStatistics(
		@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
		@RequestParam(value = "mode", required = false, defaultValue = "week") String mode,
		Model model
	) {
		if (date == null) {
			return "redirect:/admin/statistics?date=" + LocalDate.now() + "&mode=" + mode;
		}

		model.addAttribute("selectedDate", date);
		model.addAttribute("mode", mode);
		model.addAttribute("view", "statistics");

		String dateRangeDisplay = formatDateRangeForStatistics(date, mode);
		model.addAttribute("dateRangeDisplay", dateRangeDisplay);

		var codes = registrationRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
		model.addAttribute("codes", codes);

		var customers = userRepository.findAll();
		model.addAttribute("customers", customers);

		// Calculate date range based on mode
		LocalDate start, end;
		if ("month".equals(mode)) {
			start = date.withDayOfMonth(1);
			end = date.withDayOfMonth(date.lengthOfMonth());
		} else {
			// Default: week mode
			start = date.with(java.time.DayOfWeek.MONDAY);
			end = date.with(java.time.DayOfWeek.SUNDAY);
		}

		// Revenue per day
		Map<LocalDate, Double> revenuePerDay = statisticsService.getRevenuePerDay(start, end);
		model.addAttribute("revenuePerDay", revenuePerDay);

		// Dish counts per week/month
		Map<Dish, Long> dishCountsPerWeek = statisticsService.getDishCountsForPeriod(start, end);
		model.addAttribute("dishcountsperweek", dishCountsPerWeek);

		Map<Dish, Long> studentDishCountsPerWeek = statisticsService.getDishCountsForPeriodByRole(start, end, "STUDENT");
		model.addAttribute("studentdishcountsperweek", studentDishCountsPerWeek);

		Map<Dish, Long> employeeDishCountsPerWeek = statisticsService.getDishCountsForPeriodByRole(start, end, "EMPLOYEE");
		model.addAttribute("employeedishcountsperweek", employeeDishCountsPerWeek);

		Map<Dish, Long> externalDishCountsPerWeek = statisticsService.getDishCountsForPeriodByRole(start, end, "EXTERNAL");
		model.addAttribute("externaldishcountsperweek", externalDishCountsPerWeek);

		// User Statistics
		Map<LocalDate, Long> userRegistrationsPerDay = statisticsService.getUserRegistrationsPerDay(start, end);
		model.addAttribute("userRegistrationsPerDay", userRegistrationsPerDay);

		Map<LocalDate, Long> cumulativeUserCount = statisticsService.getCumulativeUserCount(start, end);
		model.addAttribute("cumulativeUserCount", cumulativeUserCount);

		// User Statistics by Role
		Map<LocalDate, Long> studentCount = statisticsService.getCumulativeUserCountByRole(start, end, "STUDENT");
		model.addAttribute("studentCount", studentCount);

		Map<LocalDate, Long> employeeCount = statisticsService.getCumulativeUserCountByRole(start, end, "EMPLOYEE");
		model.addAttribute("employeeCount", employeeCount);

		Map<LocalDate, Long> externalCount = statisticsService.getCumulativeUserCountByRole(start, end, "EXTERNAL");
		model.addAttribute("externalCount", externalCount);

		// Pickup Heatmap
		model.addAttribute("pickupHeatmapTotal", statisticsService.getPickupHeatmapForPeriod(start, end));
		model.addAttribute("pickupHeatmapStudents", statisticsService.getPickupHeatmapForPeriodByRole(start, end, "STUDENT"));
		model.addAttribute("pickupHeatmapEmployees", statisticsService.getPickupHeatmapForPeriodByRole(start, end, "EMPLOYEE"));
		model.addAttribute("pickupHeatmapExternal", statisticsService.getPickupHeatmapForPeriodByRole(start, end, "EXTERNAL"));
		return "admin";
	}

	/**
	 * Exports dish count statistics for a specific week as a CSV file.
	 *
	 * @param date Any date within the desired week (defaults to current date if null)
	 * @return {@link ResponseEntity} containing the CSV file as a downloadable resource
	 */
	@GetMapping("/statistics/export-dish-counts")
	public ResponseEntity<Resource> exportDishCounts(
		@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
	) {
		if (date == null) {
			date = LocalDate.now();
		}

		// Get the dish counts for the week
		Map<Dish, Long> dishCountsPerWeek = statisticsService.getDishCountsPerWeek(date);

		// Build CSV content
		StringBuilder csvBuilder = new StringBuilder();
		csvBuilder.append("Dish,Count\n"); // header
		for (Map.Entry<Dish, Long> entry : dishCountsPerWeek.entrySet()) {
			String dishName = entry.getKey().getName();
			Long count = entry.getValue();
			csvBuilder.append("\"").append(dishName).append("\",").append(count).append("\n");
		}

		// Convert to resource
		ByteArrayResource resource = new ByteArrayResource(csvBuilder.toString().getBytes());

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dish_counts_week.csv")
			.contentType(MediaType.TEXT_PLAIN)
			.body(resource);
	}

	/**
	 * Exports dish count statistics broken down by user category (student, employee, external) as a CSV file.
	 *
	 * @param date Any date within the desired week (defaults to current date if null)
	 * @return {@link ResponseEntity} containing the CSV file as a downloadable resource
	 */
	@GetMapping("/statistics/export-dish-counts-by-category")
	public ResponseEntity<Resource> exportDishCountsByCategory(
		@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
	) {
		if (date == null) {
			date = LocalDate.now();
		}
		Map<Dish, Long> dishCountsPerWeek = statisticsService.getDishCountsPerWeek(date);
		Map<Dish, Long> studentDishCountsPerWeek = statisticsService.getDishCountsPerWeekByRole(date, "STUDENT");
		Map<Dish, Long> employeeDishCountsPerWeek = statisticsService.getDishCountsPerWeekByRole(date, "EMPLOYEE");
		Map<Dish, Long> externalDishCountsPerWeek = statisticsService.getDishCountsPerWeekByRole(date, "EXTERNAL");

		StringBuilder csvBuilder = new StringBuilder();
		csvBuilder.append("Dish,Student Count,Employee Count,External Count,Total Count\n");
		for (Map.Entry<Dish, Long> entry : dishCountsPerWeek.entrySet()) {
			String dishName = entry.getKey().getName();
			Long countStudent = studentDishCountsPerWeek.get(entry.getKey());
			Long countEmployee = employeeDishCountsPerWeek.get(entry.getKey());
			Long countExternal = externalDishCountsPerWeek.get(entry.getKey());
			Long countTotal = entry.getValue();

			csvBuilder
				.append("\"").append(dishName).append("\",")
				.append(countStudent).append(",")
				.append(countEmployee).append(",")
				.append(countExternal).append(",")
				.append(countTotal)
				.append("\n");
		}

		// Convert to resource
		ByteArrayResource resource = new ByteArrayResource(csvBuilder.toString().getBytes());

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export_dish_counts_by_category.csv")
			.contentType(MediaType.TEXT_PLAIN)
			.body(resource);
	}

	/**
	 * Formats the date range for display in the statistics view header.
	 * @param date the reference date within the desired week or month
	 * @param mode the view mode - either "week" or "month"
	 * @return a formatted string, e.g., "14.12.2000 - 20.12.2000" for week mode
	 *         or "Dezember 2025" for month mode
	 */
	public static String formatDateRangeForStatistics(LocalDate date, String mode) {
		DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
		DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");

		if ("month".equals(mode)) {
			return date.format(monthFormatter);
		} else {
			LocalDate monday = date.with(DayOfWeek.MONDAY);
			LocalDate sunday = date.with(DayOfWeek.SUNDAY);
			return monday.format(dayFormatter) + " - " + sunday.format(dayFormatter);
		}
	}

	/**
	 * Redirects to the registration letter form and generates a new code.
	 * This replaces the old "Create Code" button functionality.
	 *
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/registration-codes")
	public String createCodeAndRedirect() {
		return "redirect:/admin/registration-letter";
	}

	/**
	 * Shows the registration letter form with a pre-generated registration code.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/registration-letter")
	public String letterForm(Model model){
		// Generate a new registration code (with password)
		RegistrationCode generatedCode = registrationCodeService.generateRegistrationCode();

		// Create form with pre-filled code AND password from the generated code
		LetterForm letterForm = new LetterForm();
		letterForm.setCardID(generatedCode.getCode());
		letterForm.setPassword(generatedCode.getPassword());

		model.addAttribute("letterForm", letterForm);
		return "registration-letter";
	}

	/**
	 * Generates and downloads a registration letter PDF with the provided form data.
	 *
	 * @param form {@link LetterForm} containing the registration letter data
	 * @return {@link ResponseEntity} containing the PDF as a downloadable resource
	 * @throws IOException if PDF generation fails
	 */
	@PostMapping("/registration-letter-download")
	public ResponseEntity<Resource> downloadLetter(
		@ModelAttribute("letterForm") @Valid LetterForm form)
		throws IOException {
		Assert.notNull(form, "Registration letter form must not be null!");

		ClassPathResource resource = new ClassPathResource("Weißbach-Registration_Letter_template_new.pdf");

		File temp = File.createTempFile("template", ".pdf");
		try (InputStream is = resource.getInputStream()) {
			Files.copy(is, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}

		PDDocument doc = Loader.loadPDF(temp);

		PDDocumentCatalog catalog = doc.getDocumentCatalog();
		PDAcroForm acroForm = catalog.getAcroForm();
		acroForm.getField("Datum")
			.setValue(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
		acroForm.getField("Karten-Nr").setValue(form.getCardID());
		acroForm.getField("Passwort").setValue(form.getPassword());

		Path tempPath = Files.createTempFile("letter_filled", ".pdf");

		acroForm.getFields().forEach(field -> field.setReadOnly(true));

		doc.save(tempPath.toFile());
		doc.close();

		ByteArrayResource pdf = new ByteArrayResource(Files.readAllBytes(tempPath));

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION,
				"attachment; filename=Registration_Letter.pdf")
			.contentType(MediaType.APPLICATION_PDF)
			.body(pdf);
	}



	/**
	 * Exports all orders from a specific month as a TXT file.
	 * Each line contains one order with username and user role.
	 *
	 * @param year The year (optional, defaults to current year)
	 * @param month The month (optional, defaults to current month)
	 * @return {@link ResponseEntity} containing the TXT file as a downloadable resource
	 */
	@GetMapping("/orders/export-month")
	public ResponseEntity<Resource> exportOrdersForCurrentMonth(
		@RequestParam(required = false) Integer year,
		@RequestParam(required = false) Integer month
	) {
		LocalDate today = TimeManagement.getCurrentDate();

		int targetYear = (year != null) ? year : today.getYear();
		int targetMonth = (month != null) ? month : today.getMonthValue();

		LocalDate targetDate = LocalDate.of(targetYear, targetMonth, 1);
		LocalDate firstDayOfMonth = targetDate.withDayOfMonth(1);
		LocalDate lastDayOfMonth = targetDate.withDayOfMonth(targetDate.lengthOfMonth());

		StringBuilder txtBuilder = buildExportContent(targetDate, firstDayOfMonth, lastDayOfMonth, today);

		ByteArrayResource resource = new ByteArrayResource(txtBuilder.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
		DateTimeFormatter fileNameFormatter = DateTimeFormatter.ofPattern("yyyy-MM");
		String filename = "Bestellungen_" + targetDate.format(fileNameFormatter) + ".txt";

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
			.contentType(MediaType.TEXT_PLAIN)
			.body(resource);
	}

	/**
	 * Helper Method
	 * @param targetDate
	 * @param firstDay
	 * @param lastDay
	 * @param today
	 * @return
	 */
	private StringBuilder buildExportContent(LocalDate targetDate, LocalDate firstDay, LocalDate lastDay, LocalDate today) {
		StringBuilder txtBuilder = new StringBuilder();
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

		// Header
		txtBuilder.append("Bestellübersicht - ").append(targetDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))).append("\n");
		txtBuilder.append("Zeitraum: ").append(firstDay.format(dateFormatter))
			.append(" - ").append(lastDay.format(dateFormatter)).append("\n");
		txtBuilder.append("Erstellt am: ").append(today.format(dateFormatter)).append("\n");

		// Get orders
		List<MenuOrder> monthOrders = menuOrderManagement.getRepository().findAll().stream()
			.filter(order -> order.getServeDate() != null)
			.filter(order -> !order.getServeDate().isBefore(firstDay) && !order.getServeDate().isAfter(lastDay))
			.sorted(Comparator.comparing(MenuOrder::getServeDate))
			.toList();

		// Build order list
		if (monthOrders.isEmpty()) {
			txtBuilder.append("Keine Bestellungen für diesen Monat vorhanden.\n");
		} else {
			appendOrderList(txtBuilder, monthOrders, dateFormatter);
		}

		return txtBuilder;
	}

	/**
	 * Helper Method
	 * @param txtBuilder
	 * @param monthOrders
	 * @param dateFormatter
	 */
	private void appendOrderList(StringBuilder txtBuilder, List<MenuOrder> monthOrders, DateTimeFormatter dateFormatter) {
		LocalDate currentDate = null;

		for (MenuOrder order : monthOrders) {
			if (currentDate == null || !currentDate.equals(order.getServeDate())) {
				currentDate = order.getServeDate();
				txtBuilder.append("\n").append(currentDate.format(dateFormatter)).append("\n");
			}

			String username = "Unbekannt";
			String role = getUserRole(order);

			txtBuilder.append(String.format("%-30s | %-25s | %s\n",
				order.getDish().getName(),
				username,
				role));
		}

		txtBuilder.append("\n");
		txtBuilder.append("Gesamt: ").append(monthOrders.size()).append(" Bestellungen\n");
	}

	/**
	 * Helper Method
	 * @param order
	 * @return
	 */
	private String getUserRole(MenuOrder order) {
		String role = "UNKNOWN";

		try {
			User user = userRepository.findByUserAccountId(order.getUserAccountIdentifier());
			if (user != null) {
				boolean isStudent = user.getUserAccount().getRoles().stream().anyMatch(r -> r.getName().equals("STUDENT"));
				boolean isEmployee = user.getUserAccount().getRoles().stream().anyMatch(r -> r.getName().equals("EMPLOYEE"));
				boolean isExternal = user.getUserAccount().getRoles().stream().anyMatch(r -> r.getName().equals("EXTERNAL"));
				boolean isKitchen = user.getUserAccount().getRoles().stream().anyMatch(r -> r.getName().equals("KITCHEN_STAFF"));
				boolean isAdmin = user.getUserAccount().getRoles().stream().anyMatch(r -> r.getName().equals("ADMIN"));

				if (isStudent) {
					role = "STUDENT";
				} else if (isEmployee) {
					role = "EMPLOYEE";
				} else if (isExternal) {
					role = "EXTERNAL";
				} else if (isKitchen) {
					role = "KITCHEN_STAFF";
				} else if (isAdmin) {
					role = "ADMIN";
				} else {
					role = "USER";
				}
			}
		} catch (Exception e) {
			// Fallback to "UNKNOWN"
		}

		return role;
	}

	/**
	 * Shows the export orders page with all months that have orders.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/export")
	public String showExport(Model model) {
		model.addAttribute("view", "export");

		// Gruppiere alle Bestellungen nach Monat
		Map<LocalDate, Long> ordersByMonth = menuOrderManagement.getRepository().findAll().stream()
			.filter(order -> order.getServeDate() != null)
			.collect(Collectors.groupingBy(
				order -> order.getServeDate().withDayOfMonth(1), // Ersten Tag des Monats als Schlüssel
				Collectors.counting()
			));

		// Konvertiere zu MonthlyOrderData und sortiere absteigend
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
		List<MonthlyOrderData> monthlyOrderCounts = ordersByMonth.entrySet().stream()
			.filter(entry -> entry.getValue() > 0)
			.map(entry -> new MonthlyOrderData(
				entry.getKey().getYear(),
				entry.getKey().getMonthValue(),
				entry.getValue(),
				entry.getKey().format(formatter)
			))
			.sorted(Comparator.comparing((MonthlyOrderData m) -> LocalDate.of(m.getYear(), m.getMonth(), 1)).reversed())
			.toList();

		model.addAttribute("monthlyOrderCounts", monthlyOrderCounts);

		return "admin";
	}


	/**
	 * Helper class for monthly order count data.
	 */
	public static class MonthlyOrderData {
		private final int year;
		private final int month;
		private final long count;
		private final String displayName;

		public MonthlyOrderData(int year, int month, long count, String displayName) {
			this.year = year;
			this.month = month;
			this.count = count;
			this.displayName = displayName;
		}

		public int getYear() { return year; }
		public int getMonth() { return month; }
		public long getCount() { return count; }
		public String getDisplayName() { return displayName; }
	}
}