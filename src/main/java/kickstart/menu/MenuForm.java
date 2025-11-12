package kickstart.menu;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class MenuForm {
	@NotEmpty
	private String name, description;
	@DateTimeFormat(pattern="yyyy-MM-dd")
	private LocalDate serveDate;
	private ArrayList<String> allergens;
	private Boolean vegetarian, vegan;

	public MenuForm(String name, String description, LocalDate serveDate, Boolean vegetarian, Boolean vegan) {
		this.name = name;
		this.description = description;
		this.serveDate = serveDate;
		this.allergens = new ArrayList<>();
		this.vegetarian = vegetarian;
		this.vegan = vegan;
	}

	public void setAllergens(ArrayList<String> allergens) {
		this.allergens = allergens;
	}

	public String getName(){
		return name;
	}

	public void setName(String title) {
		this.name = title;
	}

	public String getDescription(){
		return description;
	}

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

		return new Dish(name, description, newAllergens, vegetarian, vegan);
	}

	public void fromEntry(MenuEntry entry) {
		Dish dish = entry.getDish();
		this.name = dish.getName();
		this.description = dish.getDescription();
		this.serveDate = entry.getDate();
		this.allergens = dish.getAllergens().stream().map(Allergens::name).collect(Collectors.toCollection(ArrayList::new));
		this.vegetarian = dish.isVegetarian();
		this.vegan = dish.isVegan();
	}
}
