package kickstart.common;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.javamoney.moneta.Money;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static org.salespointframework.core.Currencies.*;

/**
 * Stores the data that is inputted in the menu creation/editing form by the user and is used to create {@link MenuEntry} and {@link Dish} objects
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
	private Boolean vegetarian, vegan;

	/**
	 * Creates a menu form from the given parameters. The parameters can be null.
	 *
	 * @param name name of the dish.
	 * @param description more detailed description of the dish.
	 * @param price {@link BigDecimal} value representing the price of the dish.
	 * @param serveDate {@link LocalDate} date on which the food is served.
	 * @param vegetarian decides if the dish is vegetarian.
	 * @param vegan decides if the dish is vegan. If the dish is vegan it is automatically vegetarian.
	 */
	public MenuForm(String name, String description, BigDecimal price, LocalDate serveDate, Boolean vegetarian, Boolean vegan) {
		this.name = name;
		this.description = description;
		this.price = price;
		this.serveDate = serveDate;
		this.allergens = new ArrayList<>();
		this.vegetarian = vegetarian;
		this.vegan = vegan;

		if(vegan != null && vegan){
			this.vegetarian = true;
		}
	}

	public void setAllergens(ArrayList<String> allergens) {
		this.allergens = allergens;
	}

	public String getName(){
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription(){
		return description;
	}

	public BigDecimal getPrice() { return price; }

	/**
	 * Converts the price stored as {@link BigDecimal} in the form into a {@link Money} object and returns it.
	 *
	 * @return {@link Money} object created from the {@link BigDecimal} price value using Euros as currency
	 */
	public Money getPriceAsMoney() { return Money.of(price, EURO); }

	public LocalDate getServeDate(){
		return serveDate;
	}

	public void setServeDate(LocalDate serveDate){
		this.serveDate = serveDate;
	}

	public ArrayList<String> getAllergens(){
		return allergens;
	}

	public Boolean getVegan(){
		return vegan;
	}

	public Boolean getVegetarian(){
		return vegetarian;
	}

	/**
	 * Creates a {@link Dish} from the parameters of the menu form.
	 * The {@link Dish} constructor throws an exception if any of the required values stored in the {@link MenuForm} object are null or otherwise invalid.
	 *
	 * @return {@link Dish} created from the form's values
	 */
	public Dish toDish(){
		ArrayList<Allergens> newAllergens = new ArrayList<>();

		if(!allergens.isEmpty()){
			for(String element : allergens){
				try {
					newAllergens.add(Allergens.valueOf(element));
				}catch(IllegalArgumentException ignored){}
			}
		}

		return new Dish(name, description, getPriceAsMoney(), newAllergens, vegetarian, vegan);
	}

	/**
	 * Sets the form's values to the values of a given {@link MenuEntry}
	 *
	 * @param entry {@link MenuEntry} which's values are used to set the menu form data
	 */
	public void fromEntry(MenuEntry entry) {
		Dish dish = entry.getDish();
		this.name = dish.getName();
		this.description = dish.getDescription();
		this.price = new BigDecimal(dish.getPrice().getNumber().doubleValueExact());
		this.serveDate = entry.getDate();
		this.allergens = dish.getAllergens().stream().map(Allergens::name).collect(Collectors.toCollection(ArrayList::new));
		this.vegetarian = dish.isVegetarian();
		this.vegan = dish.isVegan();
	}
}
