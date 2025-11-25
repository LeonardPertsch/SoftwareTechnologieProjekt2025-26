package kickstart.common;

import jakarta.persistence.*;
import kickstart.menu.MenuEntryRepository;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents a menu offering on a certain day.
 * It contains a {@link Dish} and {@link LocalDate} representing which food is handed out and on what day.
 * Each entity gets stored persistently in a {@link MenuEntryRepository} with a unique {@link MenuEntryIdentifier} as the key.
 */
@Entity
public class MenuEntry extends AbstractAggregateRoot<MenuEntry.MenuEntryIdentifier> {

 	private @EmbeddedId MenuEntryIdentifier id = new MenuEntryIdentifier();

	@ManyToOne
	private Dish dish;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern="dd-MM-yyyy")
	LocalDate date;

	/**
	 * Creates a menu entry from the given parameters.
	 *
	 * @param dish {@link Dish} that is handed out. Must not be {@literal  null}
	 * @param day {@link Day} on which the dish is served. Must not be {@literal  null}
	 */
	public MenuEntry(Dish dish, Day day) {
		if(dish == null) throw new NullPointerException("Failed to create menu entry. dish must not be null.");
		if(day == null) throw new NullPointerException("Failed to create menu entry. day must not be null.");

		this.dish = dish;
		this.date = day.getDate();
	}

	public MenuEntry() {
	}

	public MenuEntryIdentifier getId() {
		return id;
	}

	public Dish getDish() {
		return dish;
	}

	public void setDish(Dish dish) {
		this.dish = dish;
	}

	public Day getServeDay() {
		return new Day(date);
	}

	public void setServeDay(Day day) {
		this.date = day.getDate();
	}

	public LocalDate getDate() { return date; }

	@Override
	public boolean equals(Object obj) {

		if (obj == this) {
			return true;
		}

		if (!(obj instanceof MenuEntry that)) {
			return false;
		}

		return this.id.equals(that.id);
	}


	/**
	 * A unique identifier used as key for {@link MenuEntry} objects in a {@link MenuEntryRepository}
	 */
	@Embeddable
	public static final class MenuEntryIdentifier implements Identifier, Serializable {
		private final UUID identifier;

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

			if (!(obj instanceof MenuEntry.MenuEntryIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}
