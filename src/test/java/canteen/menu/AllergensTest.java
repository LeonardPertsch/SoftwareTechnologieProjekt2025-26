package canteen.menu;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * kein AT
 */
public class AllergensTest {
	@ParameterizedTest
	@CsvSource({"GLUTEN, A", "CRUSTACEANS,B", "EGGS,C", "FISH,D", "PEANUTS,E", "SOY,F", "MILK,G", "NUTS,H", "CELERY,L", "MUSTARD,M", "SESAME,N", "SULPHUR,O", "LUPIN,P", "MOLLUSCS,R"})
	void AlergensSymbolTest(Allergens allergen, String expectedSymbol){
		assertEquals(allergen.symbol(), expectedSymbol);
	}
}
