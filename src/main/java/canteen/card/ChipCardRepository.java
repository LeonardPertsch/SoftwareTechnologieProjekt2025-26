package canteen.card;

import org.salespointframework.core.SalespointRepository;
import org.salespointframework.useraccount.UserAccount;
import java.util.Optional;

/**
 * Repository-Schnittstelle zur Verwaltung der aktiven ChipCard-Entitäten.
 * Sie ermöglicht das Finden der aktiven Karte eines Benutzers.
 */
// Der Identifier-Typ wird von der ChipCard-Inner-Class übernommen
public interface ChipCardRepository extends SalespointRepository<ChipCard, ChipCard.ChipCardId> {

	/**
	 * Die kritischste Methode für den Tausch: Findet die aktuell aktive Chipkarte
	 * eines bereits registrierten Benutzers.
	 * @param userAccount Der Benutzer, dessen aktive Karte gesucht wird.
	 * @return Optional, die gefundene ChipCard-Instanz (die alte ID).
	 */
	Optional<ChipCard> findByUserAccount(UserAccount userAccount);

	/**
	 * Optional, aber nützlich für die Validierung: Prüft, ob ein Chipkarten-Identifier
	 * bereits im System aktiv ist.
	 * @param cardIdentifier Der zu prüfende Code.
	 * @return Optional, die gefundene ChipCard.
	 */
	Optional<ChipCard> findByCardIdentifier(String cardIdentifier);
}