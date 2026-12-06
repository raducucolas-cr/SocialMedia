package org.example;

import Domain.Prietenie;
import Domain.Tuple;
import Domain.Utilizator;
import Domain.UtilizatorValidator;
import Domain.Validator;
import Repository.Repository;
import Repository.RepositoryException;
import Repository.RepositoryFactory;
import Service.SocialNetworkService;
import UI.ConsoleUI;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Entry point of the SocialMedia application.
 * Assembles the validators, repositories (via factory), service, and console UI.
 */
public class Main {
    public static void main(String[] args) {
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
            Repository<Long, Domain.CererePrietenie> friendRequestRepo = RepositoryFactory.createFriendRequestRepository();

            SocialNetworkService service = new SocialNetworkService(userRepo, friendshipRepo, friendRequestRepo);
            ConsoleUI ui = new ConsoleUI(service, pageSize);
            ui.start();

        } catch (RepositoryException e) {
            System.err.println("[Eroare Configurare / Bază de Date]: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("[Eroare Configurare]: " + e.getMessage());
        }
    }

    /**
     * Reads the page size from config.properties (defaults to 3 if not specified).
     *
     * @return configured number of elements per page
     */
    private static int loadPageSize() {
        Properties props = new Properties();
        try (InputStream in = Main.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new RepositoryException("Could not read config.properties: " + e.getMessage(), e);
        }
        return Integer.parseInt(props.getProperty("page.size", "3").trim());
    }
}