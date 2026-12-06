package UI;

import Domain.CererePrietenie;
import Domain.EntityNotFoundException;
import Domain.ServiceException;
import Domain.Utilizator;
import Domain.ValidationException;
import Repository.RepositoryException;
import Service.SocialNetworkService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import util.paging.Page;
import utils.observer.EntityChangeEvent;
import utils.observer.Observer;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main GUI controller for managing paginated users, friends, and friend requests.
 * Implements {@link Observer} to automatically refresh lists upon service changes.
 */
public class MainController implements Observer<EntityChangeEvent> {
    @FXML
    private TableView<Utilizator> usersTable;
    @FXML
    private TableColumn<Utilizator, Long> userIdColumn;
    @FXML
    private TableColumn<Utilizator, String> userFirstNameColumn;
    @FXML
    private TableColumn<Utilizator, String> userLastNameColumn;
    @FXML
    private Label usersPageLabel;
    @FXML
    private Button prevUsersButton;
    @FXML
    private Button nextUsersButton;

    @FXML
    private Label selectedUserLabel;
    @FXML
    private TableView<Utilizator> friendsTable;
    @FXML
    private TableColumn<Utilizator, Long> friendIdColumn;
    @FXML
    private TableColumn<Utilizator, String> friendFirstNameColumn;
    @FXML
    private TableColumn<Utilizator, String> friendLastNameColumn;
    @FXML
    private Label friendsPageLabel;
    @FXML
    private Button prevFriendsButton;
    @FXML
    private Button nextFriendsButton;

    @FXML
    private ComboBox<Utilizator> targetUserComboBox;

    @FXML
    private TableView<CererePrietenie> requestsTable;
    @FXML
    private TableColumn<CererePrietenie, Long> reqIdColumn;
    @FXML
    private TableColumn<CererePrietenie, String> reqFromColumn;
    @FXML
    private TableColumn<CererePrietenie, String> reqStatusColumn;
    @FXML
    private TableColumn<CererePrietenie, String> reqDateColumn;

    private final ObservableList<Utilizator> usersModel = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requestsModel = FXCollections.observableArrayList();

    private SocialNetworkService service;
    private int pageSize = 3;

    private int currentUsersPage = 0;
    private int totalUsersPages = 1;

    private int currentFriendsPage = 0;
    private int totalFriendsPages = 1;

    private Utilizator selectedUser;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Injects the service and page size, registers this controller as observer, and loads initial data.
     *
     * @param service  social network service
     * @param pageSize number of rows per page
     */
    public void setService(SocialNetworkService service, int pageSize) {
        this.service = service;
        this.pageSize = pageSize;
        this.service.addObserver(this);
        loadAllData();
    }

    @FXML
    public void initialize() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        userLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(usersModel);

        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        friendsTable.setItems(friendsModel);

        reqIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        reqFromColumn.setCellValueFactory(cell -> {
            Utilizator from = cell.getValue().getFrom();
            return new SimpleStringProperty(from.getFirstName() + " " + from.getLastName() + " (ID: " + from.getId() + ")");
        });
        reqStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().name()));
        reqDateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDate().format(DATE_FORMATTER)));
        requestsTable.setItems(requestsModel);

        targetUserComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Utilizator u) {
                return u == null ? "" : u.getId() + " - " + u.getFirstName() + " " + u.getLastName();
            }

            @Override
            public Utilizator fromString(String string) {
                return null;
            }
        });

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedUser = newSelection;
                currentFriendsPage = 0;
                refreshSelectedUserPanels();
            }
        });
    }

    @Override
    public void update(EntityChangeEvent event) {
        loadAllData();
    }

    private void loadAllData() {
        try {
            loadUsersPage();
            targetUserComboBox.setItems(FXCollections.observableArrayList(service.getAllUsers()));

            if (selectedUser != null) {
                // Re-sync selectedUser if it still exists
                Utilizator stillExists = service.getAllUsers().stream()
                        .filter(u -> u.getId().equals(selectedUser.getId()))
                        .findFirst()
                        .orElse(null);
                selectedUser = stillExists;
            }
            refreshSelectedUserPanels();
        } catch (RepositoryException | ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, e.getMessage());
        }
    }

    private void loadUsersPage() {
        Page<Utilizator> page = service.getUsersOnPage(currentUsersPage, pageSize);
        int totalElements = page.getTotalNumberOfElements();
        totalUsersPages = Math.max(1, (int) Math.ceil((double) totalElements / pageSize));

        if (currentUsersPage >= totalUsersPages) {
            currentUsersPage = totalUsersPages - 1;
            page = service.getUsersOnPage(currentUsersPage, pageSize);
        }

        List<Utilizator> content = new java.util.ArrayList<>();
        page.getElementsOnPage().forEach(content::add);
        usersModel.setAll(content);

        usersPageLabel.setText("Pagina " + (currentUsersPage + 1) + " din " + totalUsersPages);
        prevUsersButton.setDisable(currentUsersPage == 0);
        nextUsersButton.setDisable(currentUsersPage + 1 >= totalUsersPages);
    }

    private void refreshSelectedUserPanels() {
        if (selectedUser == null) {
            selectedUserLabel.setText("Selected User: None");
            friendsModel.clear();
            requestsModel.clear();
            friendsPageLabel.setText("Pagina 1 din 1");
            prevFriendsButton.setDisable(true);
            nextFriendsButton.setDisable(true);
            return;
        }

        selectedUserLabel.setText("Selected User: " + selectedUser.getFirstName() + " " +
                selectedUser.getLastName() + " (ID: " + selectedUser.getId() + ")");

        Page<Utilizator> friendsPage = service.getFriendsOnPage(selectedUser.getId(), currentFriendsPage, pageSize);
        int totalFriends = friendsPage.getTotalNumberOfElements();
        totalFriendsPages = Math.max(1, (int) Math.ceil((double) totalFriends / pageSize));

        if (currentFriendsPage >= totalFriendsPages) {
            currentFriendsPage = totalFriendsPages - 1;
            friendsPage = service.getFriendsOnPage(selectedUser.getId(), currentFriendsPage, pageSize);
        }

        List<Utilizator> friendsList = new java.util.ArrayList<>();
        friendsPage.getElementsOnPage().forEach(friendsList::add);
        friendsModel.setAll(friendsList);

        friendsPageLabel.setText("Pagina " + (currentFriendsPage + 1) + " din " + totalFriendsPages);
        prevFriendsButton.setDisable(currentFriendsPage == 0);
        nextFriendsButton.setDisable(currentFriendsPage + 1 >= totalFriendsPages);

        requestsModel.setAll(service.getReceivedRequestsForUser(selectedUser.getId()));
    }

    @FXML
    private void handlePrevUsersPage() {
        if (currentUsersPage > 0) {
            currentUsersPage--;
            loadUsersPage();
        }
    }

    @FXML
    private void handleNextUsersPage() {
        if (currentUsersPage + 1 < totalUsersPages) {
            currentUsersPage++;
            loadUsersPage();
        }
    }

    @FXML
    private void handlePrevFriendsPage() {
        if (selectedUser != null && currentFriendsPage > 0) {
            currentFriendsPage--;
            refreshSelectedUserPanels();
        }
    }

    @FXML
    private void handleNextFriendsPage() {
        if (selectedUser != null && currentFriendsPage + 1 < totalFriendsPages) {
            currentFriendsPage++;
            refreshSelectedUserPanels();
        }
    }

    @FXML
    private void handleAddUser() {
        openEditUserDialog(null);
    }

    @FXML
    private void handleEditUser() {
        Utilizator userToEdit = usersTable.getSelectionModel().getSelectedItem();
        if (userToEdit == null) {
            MessageAlert.showErrorMessage(null, "Please select a user from the table to edit!");
            return;
        }
        openEditUserDialog(userToEdit);
    }

    @FXML
    private void handleDeleteUser() {
        Utilizator userToDelete = usersTable.getSelectionModel().getSelectedItem();
        if (userToDelete == null) {
            MessageAlert.showErrorMessage(null, "Please select a user from the table to delete!");
            return;
        }

        boolean confirmed = MessageAlert.showConfirmation(
                null,
                "Delete User",
                "Are you sure you want to delete user " + userToDelete.getFirstName() + " " + userToDelete.getLastName() + "?"
        );
        if (!confirmed) {
            return;
        }

        try {
            service.removeUtilizator(userToDelete.getId());
            if (selectedUser != null && selectedUser.getId().equals(userToDelete.getId())) {
                selectedUser = null;
            }
            MessageAlert.showMessage(null, Alert.AlertType.INFORMATION, "Deleted", "User deleted successfully!");
        } catch (RepositoryException | ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, e.getMessage());
        }
    }

    @FXML
    private void handleSendRequest() {
        if (selectedUser == null) {
            MessageAlert.showErrorMessage(null, "Please select the sender user from the Users table first!");
            return;
        }
        Utilizator recipient = targetUserComboBox.getValue();
        if (recipient == null) {
            MessageAlert.showErrorMessage(null, "Please choose a recipient user from the dropdown!");
            return;
        }

        try {
            service.sendFriendRequest(selectedUser.getId(), recipient.getId());
            MessageAlert.showMessage(null, Alert.AlertType.INFORMATION, "Request Sent",
                    "Friend request sent to " + recipient.getFirstName() + " " + recipient.getLastName() + "!");
        } catch (ValidationException | RepositoryException | ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, e.getMessage());
        }
    }

    @FXML
    private void handleApproveRequest() {
        respondToSelectedRequest(true);
    }

    @FXML
    private void handleRejectRequest() {
        respondToSelectedRequest(false);
    }

    private void respondToSelectedRequest(boolean approved) {
        if (selectedUser == null) {
            MessageAlert.showErrorMessage(null, "Please select a user first!");
            return;
        }
        CererePrietenie selectedRequest = requestsTable.getSelectionModel().getSelectedItem();
        if (selectedRequest == null) {
            MessageAlert.showErrorMessage(null, "Please select a friend request from the table!");
            return;
        }

        try {
            service.respondToFriendRequest(selectedRequest.getId(), selectedUser.getId(), approved);
            String action = approved ? "approved" : "rejected";
            MessageAlert.showMessage(null, Alert.AlertType.INFORMATION, "Request Updated",
                    "Friend request has been " + action + "!");
        } catch (RepositoryException | ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, e.getMessage());
        }
    }

    private void openEditUserDialog(Utilizator user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit-user-view.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle(user == null ? "Add User" : "Edit User");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(usersTable.getScene().getWindow());
            dialogStage.setScene(new Scene(loader.load()));

            EditUserController controller = loader.getController();
            controller.setService(service, dialogStage, user);

            dialogStage.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(null, "Could not open dialog window: " + e.getMessage());
        }
    }
}