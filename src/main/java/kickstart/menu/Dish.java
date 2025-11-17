package kickstart.menu;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.javamoney.moneta.Money;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;

import javax.money.format.AmountFormatQueryBuilder;
import javax.money.format.MonetaryAmountFormat;
import javax.money.format.MonetaryFormats;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Represents a dish that is offered by the canteen. Each dish gets stored persistently in a {@link DishRepository} with a unique {@link DishIdentifier} as the key.
 */
@Entity
public class Dish extends AbstractAggregateRoot<Dish.DishIdentifier> {

	private @EmbeddedId DishIdentifier id = new DishIdentifier();
	@NotBlank
	private String name, description;
	@NotNull
	private Money price;
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private List<Allergens> allergens = new ArrayList<>();
	private boolean vegetarian, vegan;

	/**
	 * Creates a dish from the given parameters.
	 *
	 * @param name name of the dish. Must not be {@literal  null}
	 * @param description more detailed description of the dish. Must not be {@literal  null}
	 * @param price {@link Money} value representing the price of the dish. Must not be {@literal  null}
	 * @param allergens {@link ArrayList} of {@link Allergens} storing all allergens contained in the dish. Must not be {@literal  null}
	 * @param vegetarian decides if the dish is vegetarian.
	 * @param vegan decides if the dish is vegan. If the dish is vegan it is automatically vegetarian.
	 */
	public Dish(String name, String description, Money price, ArrayList<Allergens> allergens, boolean vegetarian, boolean vegan) {
		if(name == null) throw new NullPointerException("Failed to create dish. name must not be null.");
		if(name.isEmpty()) throw new NullPointerException("Failed to create dish. name must not be empty.");
		if(description == null) throw new NullPointerException("Failed to create dish. description must not be null.");
		if(description.isEmpty()) throw new NullPointerException("Failed to create dish. description must not be empty.");
		if(price == null) throw new NullPointerException("Failed to create dish. price must not be null.");
		if(allergens == null) throw new NullPointerException("Failed to create dish. allergens must not be null.");
		if(allergens.size() > Allergens.values().length) throw new IllegalArgumentException("Failed to create dish. to many allergens given");

		this.name = name;
		this.description = description;
		this.price = price;
		this.allergens = allergens;
		this.vegetarian = vegetarian;
		this.vegan = vegan;

		if(vegan){
			this.vegetarian = true;
		}
	}

	public Dish() {

	}

	public DishIdentifier getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Money getPrice() { return price; }

	/**
	 * Converts the dish's price of type {@link Money} to a {@link String} and returns it.
	 *
	 * @return a {@link String} showing the price in the format of 1,234.56 €
	 */
	public String getPriceString() {
		MonetaryAmountFormat customFormat = MonetaryFormats.getAmountFormat(
			AmountFormatQueryBuilder.of(Locale.GERMANY).set("pattern", "#,##0.00 €").build()
		);

		return customFormat.format(price);
	}

	public List<Allergens> getAllergens() {
		return allergens;
	}

	public void setAllergens(List<Allergens> allergens) {
		this.allergens.clear();
		this.allergens.addAll(allergens);
	}

	public boolean isVegetarian() {
		return vegetarian;
	}

	public boolean isVegan() {
		return vegan;
	}

	/**
	 * Sets the dish's values with a given {@link MenuForm}.
	 *
	 * @param form a {@link MenuForm} containing the necessary data to create a dish
	 */
	public void fromForm(MenuForm form){
		if(form == null) throw new NullPointerException("Failed to create dish from form. form must not be null.");

		name = form.getName();
		description = form.getDescription();
		price = form.getPriceAsMoney();
		allergens = form.getAllergens().stream().map(Allergens::valueOf).collect(Collectors.toCollection(ArrayList::new));;
		vegetarian = form.getVegetarian();
		vegan = form.getVegan();
	}

	/**
	 * A unique identifier used as key for {@link Dish} objects in a {@link DishRepository}
	 */
	@Embeddable
	public static final class DishIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		/**
		 * Initializes the identifier with a randomly generated {@link UUID}
		 */
		public DishIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		/**
		 * Initializes the identifier with a given {@link UUID}
		 */
		public DishIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#toString(java.lang.Object)
		 */
		@Override
		public String toString() {
			return identifier.toString();
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#hashCode()
		 */
		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#equals(java.lang.Object)
		 */
		@Override
		public boolean equals(Object obj) {

			if (obj == this) {
				return true;
			}

			if (!(obj instanceof DishIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}
