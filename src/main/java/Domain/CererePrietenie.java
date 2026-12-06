package Domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a friendship request sent from one user to another.
 */
public class CererePrietenie extends Entity<Long> {
    private Utilizator from;
    private Utilizator to;
    private FriendRequestStatus status;
    private LocalDateTime date;

    public CererePrietenie(Utilizator from, Utilizator to, FriendRequestStatus status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    public Utilizator getFrom() {
        return from;
    }

    public void setFrom(Utilizator from) {
        this.from = from;
    }

    public Utilizator getTo() {
        return to;
    }

    public void setTo(Utilizator to) {
        this.to = to;
    }

    public FriendRequestStatus getStatus() {
        return status;
    }

    public void setStatus(FriendRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CererePrietenie that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}