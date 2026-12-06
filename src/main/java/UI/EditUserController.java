package UI;

import Domain.EntityNotFoundException;
import Domain.ServiceException;
import Domain.Utilizator;
import Domain.ValidationException;
import Repository.RepositoryException;
import Service.SocialNetworkService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Add/Edit User modal dialog window.
 */
public class EditUserController {
    @FXML
    private Label titleLabel;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;

    private SocialNetworkService service;
    private Stage dialogStage;
    private Utilizator user;

    /**
     * Injects the service, dialog stage, and user being edited (null when adding a new user).
     *
     * @param service     social network service
     * @param dialogStage modal stage
     * @param user        user to edit, or null to add a new user
     */
    public void setService(SocialNetworkService service, Stage dialogStage, Utilizator user) {
        this.service = service;
        this.dialogStage = dialogStage;
        this.user = user;

        if (user != null) {
            titleLabel.setText("Edit User (ID: " + user.getId() + ")");
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
        } else {
            titleLabel.setText("Add New User");
        }
    }

    @FXML
    private void handleSave() {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();

        try {
            if (user == null) {
                service.addUtilizator(new Utilizator(firstName, lastName));
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Success", "User added successfully!");
            } else {
                service.updateUtilizator(user.getId(), firstName, lastName);
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Success", "User updated successfully!");
            }
            dialogStage.close();
        } catch (ValidationException | RepositoryException | ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
}