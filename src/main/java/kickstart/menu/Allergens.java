package kickstart.menu;

import java.util.ArrayList;

public enum Allergens {
	GLUTEN, //A
	CRUSTACEANS, //B
	EGGS, //C
	FISH, //D
	PEANUTS, //E
	SOY, //F
	MILK, //G
	NUTS, //H
	CELERY, //L
	MUSTARD, //M
	SESAME,  //N
	SULPHUR, //O
	LUPIN, //P
	MOLLUSCS; //R ...

	public String symbol(){
		return switch (this) {
			case GLUTEN -> "A";
			case CRUSTACEANS -> "B";
			case EGGS -> "C";
			case FISH -> "D";
			case PEANUTS -> "E";
			case SOY -> "F";
			case MILK -> "G";
			case NUTS -> "H";
			case CELERY -> "L";
			case MUSTARD -> "M";
			case SESAME -> "N";
			case SULPHUR -> "O";
			case LUPIN -> "P";
			case MOLLUSCS -> "R";
			default -> "?";
		};
	}
}
