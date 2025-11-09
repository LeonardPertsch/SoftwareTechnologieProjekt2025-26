package kickstart.menu;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;

public class MenuForm {
	@NotEmpty
	private String title;
	@NotEmpty
	private String description;
	@DateTimeFormat(pattern="dd-MM-yyyy")
	private LocalDate serveDate;
	private ArrayList<String> allergens;
	private Boolean vegan;
	private Boolean vegetarian;


	public MenuForm(String title, String description, LocalDate serveDate, Boolean vegan, Boolean vegetarian) {
		this.title = title;
		this.description = description;
		this.serveDate = serveDate;
		this.allergens = new ArrayList<>();
		this.vegan = vegan;
		this.vegetarian = vegetarian;
	}

	public void setAllergens(ArrayList<String> allergens) {
		this.allergens = allergens;
	}

	public String getTitle(){
		return title;
	}

	public String getDescription(){
		return description;
	}

	public LocalDate getServeDate(){
		return serveDate;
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
}
