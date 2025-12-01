package kickstart.common;

/**
* An enum holding all 14 allergens registered by the EU.
* It is used to keep track of all allergens inside a dish in {@link Dish} and {@link MenuForm}.
*/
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

	/**
	 * Returns the corresponding letter to an {@link Allergens} enum value.
	 *
	 * @return a String containing a single letter representing the enum's allergen value.
	 */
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
