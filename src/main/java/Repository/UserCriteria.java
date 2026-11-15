package Repository;

import Domain.Utilizator;
import java.util.function.Predicate;

/**
 * Clasă utilitară ce conține criterii de filtrare sub formă de metode statice ce returnează {@link Predicate}.
 */
public class UserCriteria {

    /**
     * Criteriu pentru utilizatorii care nu au niciun prieten.
     *
     * @return un Predicate ce verifică dacă lista de prieteni este goală
     */
    public static Predicate<Utilizator> faraPrieteni() {
        return u -> u.getFriends().isEmpty();
    }

    /**
     * Criteriu pentru utilizatorii al căror nume începe cu un anumit prefix.
     *
     * @param prefix prefixul căutat (case-insensitive)
     * @return un Predicate ce verifică numele utilizatorului
     */
    public static Predicate<Utilizator> numeIncepeCu(String prefix) {
        return u -> u.getLastName().toLowerCase().startsWith(prefix.toLowerCase());
    }
}