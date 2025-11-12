package kickstart.menu;

import jakarta.persistence.ElementCollection;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;

public class MenuForm {
	@NotEmpty
	private String title, description;
	@DateTimeFormat(pattern="yyyy-MM-dd")
	private LocalDate serveDate;
	private ArrayList<String> allergens;
	private Boolean vegetarian, vegan;

	public MenuForm(String title, String description, LocalDate serveDate, Boolean vegetarian, Boolean vegan) {
		this.title = title;
		this.description = description;
		this.serveDate = serveDate;
		this.allergens = new ArrayList<>();
		this.vegetarian = vegetarian;
		this.vegan = vegan;
	}

	public void setAllergens(ArrayList<String> allergens) {
		this.allergens = allergens;
	}

	public String getTitle(){
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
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

		return new Dish(title, description, newAllergens, vegetarian, vegan);
	}
}
