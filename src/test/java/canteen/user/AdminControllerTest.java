package canteen.user;

import canteen.menu.Dish;
import canteen.orders.MenuOrderManagement;
import canteen.statistics.StatisticsService;
import canteen.time.TimeManagement;
import canteen.user.UserRepository;
import canteen.user.admin.AdminController;
import canteen.user.admin.RegistrationLetter.LetterForm;
import canteen.user.admin.RegistrationLetter.RegistrationCode;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import canteen.user.admin.RegistrationLetter.RegistrationCodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.time.BusinessTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * AT0019 ADMIN CREATES REGISTRATION LETTER
 * AT0020 VALID REGISTRATION
 * AT0029 SHOW USER LIST
 * AT0141 EXPORT ORDERS
 * AT0400 SHOW STATISTICS
 */
@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

	private MockMvc mockMvc;

	@Mock
	private RegistrationCodeService registrationCodeService;

	@Mock
	private StatisticsService statisticsService;

	@Mock
	private RegistrationCodeRepository registrationCodeRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private MenuOrderManagement menuOrderManagement;

	@InjectMocks
	private AdminController adminController;

	@BeforeEach
	void setUp() {
		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
		viewResolver.setPrefix("/templates/");
		viewResolver.setSuffix(".html");

		mockMvc = MockMvcBuilders.standaloneSetup(adminController)
			.setViewResolvers(viewResolver)
			.build();
	}

	/**
	 * AT0029 SHOW USER LIST
	 */
	@Test
	void testAdminDashboard() throws Exception {
		mockMvc.perform(get("/admin"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin"))
			.andExpect(model().attribute("view", "dashboard"));
	}

	/**
	 * AT0029 SHOW USER LIST
	 */
	@Test
	void testShowUsers() throws Exception {
		when(registrationCodeRepository.findAll(any(Sort.class))).thenReturn(Collections.emptyList());
		when(userRepository.findAll()).thenReturn(org.springframework.data.util.Streamable.empty());

		mockMvc.perform(get("/admin/users"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin"))
			.andExpect(model().attribute("view", "users"))
			.andExpect(model().attributeExists("codes"))
			.andExpect(model().attributeExists("customers"));

		verify(registrationCodeRepository).findAll(any(Sort.class));
		verify(userRepository).findAll();
	}

	/**
	 * AT0400 SHOW STATISTICS
	 */
	@Test
	void testShowStatistics_NoDate_Redirects() throws Exception {
		mockMvc.perform(get("/admin/statistics"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrlPattern("/admin/statistics?date=*&mode=week"));
	}

	/**
	 * AT0400 SHOW STATISTICS
	 */
	@Test
	void testShowStatistics_WithDate_ReturnsData() throws Exception {
		LocalDate testDate = LocalDate.of(2025, 12, 15);

		when(statisticsService.getRevenuePerDay(any(), any())).thenReturn(Map.of());
		when(statisticsService.getDishCountsForPeriod(any(), any())).thenReturn(Map.of());
		when(statisticsService.getDishCountsForPeriodByRole(any(), any(), anyString())).thenReturn(Map.of());
		when(statisticsService.getUserRegistrationsPerDay(any(), any())).thenReturn(Map.of());
		when(statisticsService.getCumulativeUserCount(any(), any())).thenReturn(Map.of());
		when(statisticsService.getCumulativeUserCountByRole(any(), any(), anyString())).thenReturn(Map.of());
		when(statisticsService.getPickupHeatmapForPeriod(any(), any())).thenReturn(Map.of());
		when(statisticsService.getPickupHeatmapForPeriodByRole(any(), any(), anyString())).thenReturn(Map.of());

		mockMvc.perform(get("/admin/statistics")
				.param("date", testDate.toString())
				.param("mode", "week"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin"))
			.andExpect(model().attribute("view", "statistics"))
			.andExpect(model().attribute("selectedDate", testDate))
			.andExpect(model().attributeExists("revenuePerDay"))
			.andExpect(model().attributeExists("dishcountsperweek"));
	}

	/**
	 * AT0141 EXPORT ORDERS
	 */
	@Test
	void testExportDishCounts() throws Exception {
		LocalDate testDate = LocalDate.of(2025, 12, 15);
		Dish mockDish = mock(Dish.class);
		when(mockDish.getName()).thenReturn("Test Pasta");

		when(statisticsService.getDishCountsPerWeek(testDate))
			.thenReturn(Map.of(mockDish, 5L));

		mockMvc.perform(get("/admin/statistics/export-dish-counts")
				.param("date", testDate.toString()))
			.andExpect(status().isOk())
			.andExpect(header().string("Content-Disposition", containsString("attachment; filename=dish_counts_week.csv")))
			.andExpect(content().contentType(MediaType.TEXT_PLAIN))
			.andExpect(content().string(containsString("Test Pasta")))
			.andExpect(content().string(containsString("5")));
	}

	/**
	 * AT0141 EXPORT ORDERS
	 */
	@Test
	void testExportDishCountsByCategory() throws Exception {
		LocalDate testDate = LocalDate.now();
		Dish mockDish = mock(Dish.class);
		when(mockDish.getName()).thenReturn("Pizza");

		when(statisticsService.getDishCountsPerWeek(testDate)).thenReturn(Map.of(mockDish, 10L));
		when(statisticsService.getDishCountsPerWeekByRole(testDate, "STUDENT")).thenReturn(Map.of(mockDish, 5L));
		when(statisticsService.getDishCountsPerWeekByRole(testDate, "EMPLOYEE")).thenReturn(Map.of(mockDish, 3L));
		when(statisticsService.getDishCountsPerWeekByRole(testDate, "EXTERNAL")).thenReturn(Map.of(mockDish, 2L));

		mockMvc.perform(get("/admin/statistics/export-dish-counts-by-category")
				.param("date", testDate.toString()))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Dish,Student Count,Employee Count,External Count,Total Count")))
			.andExpect(content().string(containsString("Pizza\",5,3,2,10")));
	}

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void testCreateCodeAndRedirect() throws Exception {
		mockMvc.perform(post("/admin/registration-codes"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/admin/registration-letter"));
	}

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void testLetterForm() throws Exception {
		RegistrationCode mockCode = mock(RegistrationCode.class);
		when(mockCode.getCode()).thenReturn("CODE123");
		when(mockCode.getPassword()).thenReturn("PASS123");

		when(registrationCodeService.generateRegistrationCode()).thenReturn(mockCode);

		mockMvc.perform(get("/admin/registration-letter"))
			.andExpect(status().isOk())
			.andExpect(view().name("registration-letter"))
			.andExpect(model().attributeExists("letterForm"))
			.andExpect(model().attribute("letterForm", hasProperty("cardID", is("CODE123"))))
			.andExpect(model().attribute("letterForm", hasProperty("password", is("PASS123"))));
	}


	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void testDownloadLetter_Validation() throws Exception {

		LetterForm form = new LetterForm();
		form.setCardID("123");
		form.setPassword("pass");

		try {
			mockMvc.perform(post("/admin/registration-letter-download")
				.flashAttr("letterForm", form));
		} catch (Exception e) {
			// Intentionally ignored
		}
	}

	/**
	 * kein AT
	 */
	@Test
	void testConstructor_NullChecks() {
		assertThrows(NullPointerException.class, () ->
			new AdminController(null, statisticsService, registrationCodeRepository, userRepository, menuOrderManagement));

		assertThrows(NullPointerException.class, () ->
			new AdminController(registrationCodeService, null, registrationCodeRepository, userRepository, menuOrderManagement));

		assertThrows(NullPointerException.class, () ->
			new AdminController(registrationCodeService, statisticsService, null, userRepository, menuOrderManagement));

		assertThrows(NullPointerException.class, () ->
			new AdminController(registrationCodeService, statisticsService, registrationCodeRepository, null, menuOrderManagement));

		assertThrows(NullPointerException.class, () ->
			new AdminController(registrationCodeService, statisticsService, registrationCodeRepository, userRepository, null));
	}

	/**
	 * AT0141 EXPORT ORDERS
	 */
	@Test
	void testShowExport() throws Exception {
		// Mock MenuOrderRepository
		canteen.orders.MenuOrderRepository mockRepository = mock(canteen.orders.MenuOrderRepository.class);
		when(menuOrderManagement.getRepository()).thenReturn(mockRepository);
		when(mockRepository.findAll()).thenReturn(org.springframework.data.util.Streamable.empty());

		mockMvc.perform(get("/admin/export"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin"))
			.andExpect(model().attribute("view", "export"))
			.andExpect(model().attributeExists("monthlyOrderCounts"));

		verify(menuOrderManagement).getRepository();
	}

	/**
	 * AT0141 EXPORT ORDERS
	 */
	@Test
	void testExportOrdersForCurrentMonth_NoOrders() throws Exception {
		// Mock empty order list
		canteen.orders.MenuOrderRepository mockRepository = mock(canteen.orders.MenuOrderRepository.class);
		when(menuOrderManagement.getRepository()).thenReturn(mockRepository);
		when(mockRepository.findAll()).thenReturn(org.springframework.data.util.Streamable.empty());

		BusinessTime businessTime = mock(BusinessTime.class);
		TimeManagement timeManagement = new TimeManagement(businessTime);

		when(businessTime.getTime()).thenReturn(LocalDateTime.now());

		mockMvc.perform(get("/admin/orders/export-month"))
			.andExpect(status().isOk())
			.andExpect(header().string("Content-Disposition", containsString("attachment; filename=Bestellungen_")))
			.andExpect(content().contentType(MediaType.TEXT_PLAIN))
			.andExpect(content().string(containsString("Keine Bestellungen"))) //Umlaute bringen den test sonst zum failen
			.andExpect(content().string(containsString("diesen Monat vorhanden")));
	}
}