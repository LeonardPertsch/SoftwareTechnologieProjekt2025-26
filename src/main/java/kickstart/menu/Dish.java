package kickstart.menu;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.javamoney.moneta.Money;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;

import javax.money.format.AmountFormatQueryBuilder;
import javax.money.format.MonetaryAmountFormat;
import javax.money.format.MonetaryFormats;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
public class Dish extends AbstractAggregateRoot<Dish.DishIdentifier> {

	private @EmbeddedId DishIdentifier id = new DishIdentifier();
	@NotBlank
	private String name, description;
	private Money price;
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private List<Allergens> allergens = new ArrayList<>();
	private boolean vegetarian, vegan;

	public Dish(String name, String description, Money price, ArrayList<Allergens> allergens, boolean vegetarian, boolean vegan) {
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

	public void fromForm(MenuForm form){
		name = form.getName();
		description = form.getDescription();
		price = form.getPriceAsMoney();
		allergens = form.getAllergens().stream().map(Allergens::valueOf).collect(Collectors.toCollection(ArrayList::new));;
		vegetarian = form.getVegetarian();
		vegan = form.getVegan();
	}

	@Embeddable
	public static final class DishIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		public DishIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		public DishIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public String toString() {
			return identifier.toString();
		}

		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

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
