package utils.observer;

/**
 * Event emitted when an entity (user, friendship, or friend request) changes state.
 */
public class EntityChangeEvent implements Event {
    public enum Type {
        ADD, UPDATE, DELETE
    }

    private final Type type;

    public EntityChangeEvent(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}