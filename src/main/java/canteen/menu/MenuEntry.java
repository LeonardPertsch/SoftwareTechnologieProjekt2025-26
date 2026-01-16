package canteen.menu;

import canteen.time.Day;
import jakarta.persistence.*;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a menu offering on a certain day.
 * It contains a {@link Dish} and {@link LocalDate} representing which food is handed out and on what day.
 * Each entity gets stored persistently in a {@link MenuEntryRepository} with a unique {@link MenuEntryIdentifier} as the key.
 */
@Entity
public class MenuEntry extends AbstractAggregateRoot<MenuEntry.MenuEntryIdentifier> {

 	private final @EmbeddedId MenuEntryIdentifier id = new MenuEntryIdentifier();

	@ManyToOne
	private Dish dish;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern="dd-MM-yyyy")
	private LocalDate date;

	/**
	 * Creates a menu entry from the given parameters.
	 *
	 * @param dish {@link Dish} that is handed out. Must not be {@literal  null}
	 * @param day {@link Day} on which the dish is served. Must not be {@literal  null}
	 */
	public MenuEntry(Dish dish, Day day) {
		if(dish == null) {
			throw new NullPointerException("Failed to create menu entry. dish must not be null.");
		}
		if(day == null) {
			throw new NullPointerException("Failed to create menu entry. day must not be null.");
		}

		this.dish = dish;
		this.date = day.getDate();
	}

	/**
	 * Default constructor for JPA.
	 */
	public MenuEntry() {
	}

	/**
	 * Returns the unique identifier of this menu entry.
	 *
	 * @return the menu entry identifier
	 */
	public MenuEntryIdentifier getId() {
		return id;
	}

	/**
	 * Returns the dish served in this menu entry.
	 *
	 * @return the dish
	 */
	public Dish getDish() {
		return dish;
	}

	/**
	 * Sets the dish for this menu entry.
	 *
	 * @param dish the dish to set
	 */
	public void setDish(Dish dish) {
		this.dish = dish;
	}

	/**
	 * Returns the day on which this dish is served.
	 *
	 * @return the serving day
	 */
	public Day getServeDay() {
		return new Day(date);
	}

	/**
	 * Sets the day on which this dish is served.
	 *
	 * @param day the serving day to set
	 */
	public void setServeDay(Day day) {
		this.date = day.getDate();
	}


	/**
	 * Returns the date on which this dish is served.
	 *
	 * @return the serving date
	 */
	public LocalDate getDate() { return date; }

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof MenuEntry other)) {
			return false;
		}
		return Objects.equals(this.id, other.id);
	}


	/**
	 * A unique identifier used as key for {@link MenuEntry} objects in a {@link MenuEntryRepository}
	 */
	@Embeddable
	public static final class MenuEntryIdentifier implements Identifier, Serializable {
		private UUID identifier;

		/**
		 * Initializes the identifier with a randomly generated {@link UUID}
		 */
		public MenuEntryIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		/**
		 * Initializes the identifier with a given {@link UUID}
		 */
		public MenuEntryIdentifier(UUID identifier) {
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
			return Objects.hash(identifier);
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#equals(java.lang.Object)
		 */
		@Override
		public boolean equals(Object obj) {
			if (this == obj) {
				return true;
			}
			if (!(obj instanceof MenuEntryIdentifier other)) {
				return false;
			}
			return Objects.equals(this.identifier, other.identifier);
		}

		/**
		 * Returns the underlying UUID identifier.
		 *
		 * @return the UUID identifier
		 */
		public UUID getIdentifier() {
			return identifier;
		}
	}
}
