package canteen.menu;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

import javax.money.format.AmountFormatQueryBuilder;
import javax.money.format.MonetaryAmountFormat;
import javax.money.format.MonetaryFormats;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Entity
public class Dish extends Product {

	@NotBlank
	private String description;
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private List<Allergens> allergens = new ArrayList<>();
	private DishClassification classification;

	/**
	 * Creates a dish from the given parameters.
	 *
	 * @param name name of the dish. Must not be {@literal  null}
	 * @param description more detailed description of the dish. Must not be {@literal  null}
	 * @param price {@link Money} value representing the price of the dish. Must not be {@literal  null}
	 * @param allergens {@link ArrayList} of {@link Allergens} storing all allergens contained in the dish. Must not be {@literal  null}
	 * @param classification {@link DishClassification} decides if the dish is vegetarian, vegan or none of them.
	 */
	public Dish(
		String name,
		String description,
		Money price,
		ArrayList<Allergens> allergens,
		DishClassification classification
	) {
		super(name, price);

		if(name.isEmpty()) {
			throw new IllegalArgumentException("Failed to create dish. name must not be empty.");
		}
		if(description == null) {
			throw new NullPointerException("Failed to create dish. description must not be null.");
		}
		if(description.isEmpty()) {
			throw new IllegalArgumentException("Failed to create dish. description must not be empty.");
		}
		if(allergens == null) {
			throw new NullPointerException("Failed to create dish. allergens must not be null.");
		}
		if(allergens.size() > Allergens.values().length) {
			throw new IllegalArgumentException("Failed to create dish. to many allergens given");
		}

		this.description = description;
		this.allergens = allergens;
		this.classification = classification;
	}

	/*
	* Product() is deprecated in SalesPoint and shouldn't be used. Use constructor with
	* arguments instead.
	*/
	@Deprecated
	public Dish() {}

	/**
	 * Returns the description of the dish.
	 *
	 * @return the dish description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Converts the dish's price of type {@link Money} to a {@link String} and returns it.
	 *
	 * @return a {@link String} showing the price in the format of 1,234.56 €
	 */
	public String getPriceString() {
		MonetaryAmountFormat customFormat = MonetaryFormats.getAmountFormat(
			AmountFormatQueryBuilder.of(Locale.GERMANY).set("pattern", "#,##0.00 €").build()
		);

		return customFormat.format(getPrice());
	}
	/**
	 * Returns the list of allergens contained in the dish.
	 *
	 * @return list of allergens
	 */
	public List<Allergens> getAllergens() {
		return allergens;
	}


	/**
	 * Sets the allergens for this dish.
	 *
	 * @param allergens list of allergens to set
	 */
	public void setAllergens(List<Allergens> allergens) {
		this.allergens.clear();
		this.allergens.addAll(allergens);
	}


	/**
	 * Returns the classification of the dish.
	 *
	 * @return the dish classification (vegetarian, vegan, or not vegetarian)
	 */
	public DishClassification getClassification() {
		return classification;
	}


	/**
	 * Checks if the dish is vegetarian or vegan.
	 *
	 * @return true if the dish is vegetarian or vegan, false otherwise
	 */
	public boolean isVegetarian(){
		return classification == DishClassification.VEGETARIAN || classification == DishClassification.VEGAN;
	}


	/**
	 * Checks if the dish is vegan.
	 *
	 * @return true if the dish is vegan, false otherwise
	 */
	public boolean isVegan(){
		return classification == DishClassification.VEGAN;
	}

	/**
	 * Sets the dish's values with a given {@link MenuForm}.
	 *
	 * @param form a {@link MenuForm} containing the necessary data to create a dish
	 */
	public void fromForm(MenuForm form){
		if(form == null) {
			throw new NullPointerException("Failed to create dish from form. form must not be null.");
		}

		setName(form.getName());
		description = form.getDescription();
		setPrice(form.getPriceAsMoney());
		allergens = form.getAllergens().stream().map(Allergens::valueOf).collect(Collectors.toCollection(ArrayList::new));
		classification = form.getClassification();
	}

	public enum DishClassification {NOT_VEGETARIAN, VEGETARIAN, VEGAN}
}
