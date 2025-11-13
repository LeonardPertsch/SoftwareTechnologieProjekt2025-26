package kickstart.menu;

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

	public void fromEntry(MenuEntry entry) {
		Dish dish = entry.getDish();
		this.name = dish.getName();
		this.description = dish.getDescription();
		this.price = dish.getPrice().getNumberStripped();
		this.serveDate = entry.getDate();
		this.allergens = dish.getAllergens().stream().map(Allergens::name).collect(Collectors.toCollection(ArrayList::new));
		this.vegetarian = dish.isVegetarian();
		this.vegan = dish.isVegan();
	}
}
