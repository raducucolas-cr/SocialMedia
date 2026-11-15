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

/**
 * Entry point of the SocialMedia application.
 * Assembles the validators, repositories (via factory), service, and console UI.
 */
public class Main {
    public static void main(String[] args) {
        try {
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

            SocialNetworkService service = new SocialNetworkService(userRepo, friendshipRepo);
            ConsoleUI ui = new ConsoleUI(service);
            ui.start();

        } catch (RepositoryException e) {
            System.err.println("[Eroare Configurare / Bază de Date]: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("[Eroare Configurare]: " + e.getMessage());
        }
    }
}