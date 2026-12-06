package UI;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Utility class for displaying JavaFX alert dialogs (information, error, confirmation).
 */
public class MessageAlert {

    /**
     * Displays a standard JavaFX Alert dialog.
     *
     * @param owner  owner stage (can be null)
     * @param type   alert type (INFORMATION, WARNING, ERROR)
     * @param header header text
     * @param text   content text
     */
    public static void showMessage(Stage owner, Alert.AlertType type, String header, String text) {
        Alert message = new Alert(type);
        message.setHeaderText(header);
        message.setContentText(text);
        if (owner != null) {
            message.initOwner(owner);
        }
        message.showAndWait();
    }

    /**
     * Displays an error alert dialog.
     *
     * @param owner owner stage (can be null)
     * @param text  error message
     */
    public static void showErrorMessage(Stage owner, String text) {
        Alert message = new Alert(Alert.AlertType.ERROR);
        message.initOwner(owner);
        message.setTitle("Error");
        message.setContentText(text);
        message.showAndWait();
    }

    /**
     * Displays a confirmation dialog and returns true only if the user presses OK.
     *
     * @param owner  owner stage (can be null)
     * @param header header text
     * @param text   confirmation message
     * @return true if confirmed, false otherwise
     */
    public static boolean showConfirmation(Stage owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setTitle("Confirmation");
        alert.setHeaderText(header);
        alert.setContentText(text);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}