package org.example;

import Domain.CererePrietenie;
import Domain.Prietenie;
import Domain.Tuple;
import Domain.Utilizator;
import Domain.UtilizatorValidator;
import Domain.Validator;
import Repository.Repository;
import Repository.RepositoryException;
import Repository.RepositoryFactory;
import Service.SocialNetworkService;
import UI.MainController;
import UI.MessageAlert;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * JavaFX entry point for the SocialMedia application.
 * Instantiates repositories via {@link RepositoryFactory}, builds {@link SocialNetworkService},
 * and injects it into {@link MainController}.
 */
public class StartApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            int pageSize = loadPageSize();

            Validator<Utilizator> userValidator = new UtilizatorValidator();
            Validator<Prietenie> friendshipValidator = p -> {
                if (p.getId() == null || p.getId().getE1() == null || p.getId().getE2() == null) {
                    throw new IllegalArgumentException("Friendship IDs must not be null.");
                }
                if (p.getId().getE1().equals(p.getId().getE2())) {
                    throw new IllegalArgumentException("A user cannot be friends with themselves.");
                }
            };

            Repository<Long, Utilizator> userRepo = RepositoryFactory.createUserRepository(userValidator);
            Repository<Tuple<Long, Long>, Prietenie> friendshipRepo = RepositoryFactory.createFriendshipRepository(friendshipValidator);
            Repository<Long, CererePrietenie> friendRequestRepo = RepositoryFactory.createFriendRequestRepository();

            SocialNetworkService service = new SocialNetworkService(userRepo, friendshipRepo, friendRequestRepo);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main-view.fxml"));
            Scene scene = new Scene(loader.load());

            MainController controller = loader.getController();
            controller.setService(service, pageSize);

            primaryStage.setTitle("Social Network - Laborator 7");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, e.getMessage());
        } catch (IOException e) {
            MessageAlert.showErrorMessage(null, "Failed to load main-view.fxml: " + e.getMessage());
        }
    }

    private int loadPageSize() {
        Properties props = new Properties();
        try (InputStream in = StartApplication.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new RepositoryException("Could not read config.properties: " + e.getMessage(), e);
        }
        return Integer.parseInt(props.getProperty("page.size", "3").trim());
    }

    public static void main(String[] args) {
        launch(args);
    }
}