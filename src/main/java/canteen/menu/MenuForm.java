package canteen.menu;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.javamoney.moneta.Money;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static org.salespointframework.core.Currencies.*;

/**
 * Stores the data that is inputted in the menu creation/editing form by the user and is used to create
 * {@link MenuEntry} and {@link Dish} objects
 */
public class MenuForm {
	@NotEmpty
	private String name, description;
	@NotNull
	@PositiveOrZero(message = "Please enter a positive value")
	@Digits(integer = 2, fraction = 2, message = "Please enter a number with at most 2 decimal places")
	private BigDecimal price;
	@NotNull
	@DateTimeFormat(pattern="yyyy-MM-dd")
	private LocalDate serveDate;
	@NotNull
	private ArrayList<String> allergens;
	@NotNull
	private Dish.DishClassification classification;

	/**
	 * Creates a menu form from the given parameters. The parameters can be null.
	 *
	 * @param name name of the dish.
	 * @param description more detailed description of the dish.
	 * @param price {@link BigDecimal} value representing the price of the dish.
	 * @param serveDate {@link LocalDate} date on which the food is served.
	 * @param classification {@link canteen.menu.Dish.DishClassification} decides if the dish is vegetarian, vegan or none of them.
	 */
	public MenuForm(
		String name,
		String description,
		BigDecimal price,
		LocalDate serveDate,
		Dish.DishClassification classification
	){
		this.name = name;
		this.description = description;
		if(price != null) {
			price = price.setScale(2, RoundingMode.HALF_EVEN);
		}
		this.price = price;
		this.serveDate = serveDate;
		this.allergens = new ArrayList<>();
		this.classification = classification;
	}

	/**
	 * Sets the allergens for this menu form.
	 *
	 * @param allergens list of allergen names as strings
	 */
	public void setAllergens(ArrayList<String> allergens) {
		this.allergens = allergens;
	}

	/**
	 * Returns the name of the dish.
	 *
	 * @return the dish name
	 */
	public String getName(){
		return name;
	}

	/**
	 * Sets the name of the dish.
	 *
	 * @param name the dish name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Returns the description of the dish.
	 *
	 * @return the dish description
	 */
	public String getDescription(){
		return description;
	}

	/**
	 * Returns the price as a BigDecimal.
	 *
	 * @return the price value
	 */
	public BigDecimal getPrice() { return price; }

	/**
	 * Converts the price stored as {@link BigDecimal} in the form into a {@link Money} object and returns it.
	 *
	 * @return {@link Money} object created from the {@link BigDecimal} price value using Euros as currency
	 */
	public Money getPriceAsMoney() { return Money.of(price, EURO); }


	/**
	 * Returns the serving date.
	 *
	 * @return the date on which the dish is served
	 */
	public LocalDate getServeDate(){
		return serveDate;
	}

	/**
	 * Sets the serving date.
	 *
	 * @param serveDate the serving date to set
	 */
	public void setServeDate(LocalDate serveDate){
		this.serveDate = serveDate;
	}

	/**
	 * Returns the list of allergen names.
	 *
	 * @return list of allergen names as strings
	 */
	public ArrayList<String> getAllergens(){
		return allergens;
	}


	/**
	 * Returns the classification of the dish.
	 *
	 * @return the dish classification
	 */
	public Dish.DishClassification getClassification(){
		return classification;
	}

	/**
	 * Creates a {@link Dish} from the parameters of the menu form.
	 * The {@link Dish} constructor throws an exception if any of the required values stored in the {@link MenuForm}
	 * object are null or otherwise invalid.
	 *
	 * @return {@link Dish} created from the form's values
	 */
	public Dish toDish(){
		ArrayList<Allergens> newAllergens = new ArrayList<>();

		if(!allergens.isEmpty()){
			for(String element : allergens){
				try {
					newAllergens.add(Allergens.valueOf(element));
				}catch(IllegalArgumentException ignored){
					System.err.println("Unrecognized allergen value found: " + element);
				}
			}
		}

		return new Dish(name, description, getPriceAsMoney(), newAllergens, classification);
	}

	/**
	 * Sets the form's values of empty fields to the values of a given {@link MenuEntry}
	 *
	 * @param entry {@link MenuEntry} which's values are used to set the menu form data
	 */
	public void fromEntry(MenuEntry entry) {
		fromDish(entry.getDish(), entry.getDate());
	}

	/**
	 * Sets the form's values of empty fields to the values of a given {@link Dish} and serve date
	 *
	 * @param dish {@link Dish} which's values are used to set the menu form data
	 * @param serveDate {@link LocalDate} on which the dish should be served
	 */
	public void fromDish(Dish dish, LocalDate serveDate) {
		if(name == null || name.isEmpty()) {
			name = dish.getName();
		}
		if(description == null || description.isEmpty()) {
			description = dish.getDescription();
		}
		if(price == null) {
			price = new BigDecimal(dish.getPrice().getNumber().doubleValueExact())
				.setScale(2, RoundingMode.HALF_EVEN);
		}
		if(this.serveDate == null) {
			this.serveDate = serveDate;
		}
		if(allergens == null || allergens.isEmpty()) {
			allergens = dish.getAllergens()
				.stream().map(Allergens::name).collect(Collectors.toCollection(ArrayList::new));
		}
		if(classification == null) {
			classification = dish.getClassification();
		}
	}
}
