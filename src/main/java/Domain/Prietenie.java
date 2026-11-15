package Domain;

import java.time.LocalDateTime;

/**
 */
public class Prietenie extends Entity<Tuple<Long, Long>> {
    private LocalDateTime date;

    /**

     *
     * @param idUser1 ID of first user
     * @param idUser2 ID of second user
     * @param date date of friendship
     */
    public Prietenie(Long idUser1, Long idUser2, LocalDateTime date) {
        if (idUser1 < idUser2) {
            setId(new Tuple<>(idUser1, idUser2));
        } else {
            setId(new Tuple<>(idUser2, idUser1));
        }
        this.date = date;
    }

    /**
     *
     * @param idUser1 ID of first user
     * @param idUser2 ID of second user
     */
    public Prietenie(Long idUser1, Long idUser2) {
        this(idUser1, idUser2, LocalDateTime.now());
    }

    /**
     *
     * @return creation date
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     *
     * @param date creation date
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}