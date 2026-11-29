package UI;

import Domain.EntityNotFoundException;
import Domain.ServiceException;
import Domain.Utilizator;
import Domain.ValidationException;
import Repository.RepositoryException;
import Service.SocialNetworkService;
import util.paging.Page;

import java.util.List;
import java.util.Scanner;

/**
 * Console user interface for the Social Network application.
 * Supports paginated display of users and user friendships.
 */
public class ConsoleUI {
    private final SocialNetworkService service;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * Constructs a new ConsoleUI with a configured page size for paginated views.
     *
     * @param service  the social network service
     * @param pageSize the number of elements displayed per page
     */
    public ConsoleUI(SocialNetworkService service, int pageSize) {
        this.service = service;
        this.scanner = new Scanner(System.in);
        this.pageSize = pageSize;
    }

    /**
     * Starts the main interactive console loop.
     */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Alegeti optiunea: ");
            String opt = scanner.nextLine().trim();

            try {
                switch (opt) {
                    case "1":
                        uiAddUtilizator();
                        break;
                    case "2":
                        uiRemoveUtilizator();
                        break;
                    case "3":
                        uiAddFriendship();
                        break;
                    case "4":
                        uiRemoveFriendship();
                        break;
                    case "5":
                        uiPrintNumberOfCommunities();
                        break;
                    case "6":
                        uiPrintMostSociableCommunity();
                        break;
                    case "7":
                        uiPrintAllUsersPaginated();
                        break;
                    case "8":
                        uiPrintFriendsOfUserPaginated();
                        break;
                    case "9":
                        uiPrintAllFriendships();
                        break;
                    case "10":
                        uiPrintUsersWithoutFriends();
                        break;
                    case "11":
                        uiUpdateUtilizator();
                        break;
                    case "0":
                        running = false;
                        System.out.println("La revedere!");
                        break;
                    default:
                        System.out.println("Optiune invalida! Incercati din nou.");
                }
            } catch (ValidationException e) {
                System.err.println("[Eroare de validare]: " + e.getMessage());
            } catch (EntityNotFoundException e) {
                System.err.println("[Eroare cautare]: " + e.getMessage());
            } catch (ServiceException e) {
                System.err.println("[Eroare service]: " + e.getMessage());
            } catch (RepositoryException e) {
                System.err.println("[Eroare repozitoriu]: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.err.println("[Eroare format]: Va rugam sa introduceti un numar valid!");
            } catch (IllegalArgumentException e) {
                System.err.println("[Eroare argument]: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Eroare neasteptata]: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("SOCIAL MEDIA PLATFORM");
        System.out.println("1. Adauga utilizator");
        System.out.println("2. Sterge utilizator");
        System.out.println("3. Adauga prieten");
        System.out.println("4. Sterge prieten");
        System.out.println("5. Afiseaza numarul de comunitati");
        System.out.println("6. Afiseaza cea mai sociabila comunitate");
        System.out.println("7. Afiseaza toti utilizatorii (paginat)");
        System.out.println("8. Afiseaza prietenii unui utilizator (paginat)");
        System.out.println("9. Afiseaza toate prieteniile");
        System.out.println("10. Afiseaza utilizatorii fara prieteni");
        System.out.println("11. Actualizeaza utilizator");
        System.out.println("0. Iesire");
    }

    private void uiAddUtilizator() {
        System.out.print("Prenume: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Nume: ");
        String lastName = scanner.nextLine().trim();

        Utilizator user = new Utilizator(firstName, lastName);
        Utilizator saved = service.addUtilizator(user);
        System.out.println("Utilizator adaugat cu succes! ID: " + saved.getId());
    }

    private void uiUpdateUtilizator() {
        System.out.print("ID Utilizator de modificat: ");
        Long id = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Prenume nou: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Nume nou: ");
        String lastName = scanner.nextLine().trim();

        Utilizator updated = service.updateUtilizator(id, firstName, lastName);
        System.out.println("Utilizatorul cu ID-ul " + updated.getId() + " a fost actualizat cu succes!");
    }

    private void uiRemoveUtilizator() {
        System.out.print("ID Utilizator de sters: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Utilizator deleted = service.removeUtilizator(id);
        System.out.println("Utilizatorul " + deleted.getFirstName() + " " + deleted.getLastName() + " a fost sters!");
    }

    private void uiAddFriendship() {
        System.out.print("ID Primul utilizator: ");
        Long id1 = Long.parseLong(scanner.nextLine().trim());
        System.out.print("ID al doilea utilizator: ");
        Long id2 = Long.parseLong(scanner.nextLine().trim());

        service.addFriendship(id1, id2);
        System.out.println("Prietenie adaugata cu succes!");
    }

    private void uiRemoveFriendship() {
        System.out.print("ID primul utilizator: ");
        Long id1 = Long.parseLong(scanner.nextLine().trim());
        System.out.print("ID al doilea utilizator: ");
        Long id2 = Long.parseLong(scanner.nextLine().trim());

        service.removeFriendship(id1, id2);
        System.out.println("Prietenie stearsa cu succes!");
    }

    private void uiPrintNumberOfCommunities() {
        int nrCommunities = service.getNumberOfCommunities();
        System.out.println("Numarul de comunitati : " + nrCommunities);
    }

    private void uiPrintMostSociableCommunity() {
        System.out.println("\n--- Cea mai sociabila comunitate ");
        List<Utilizator> community = service.getMostSociableCommunity();

        if (community.isEmpty()) {
            System.out.println("Nu exista nicio comunitate inregistrata.");
        } else {
            community.forEach(System.out::println);
        }
    }

    /**
     * Displays all users using interactive pagination (next / previous / quit).
     */
    private void uiPrintAllUsersPaginated() {
        int pageNumber = 0;
        while (true) {
            Page<Utilizator> page = service.getUsersOnPage(pageNumber, pageSize);
            int totalElements = page.getTotalNumberOfElements();
            int totalPages = (totalElements + pageSize - 1) / pageSize;

            if (totalPages == 0) {
                System.out.println("Pagina 0 din 0 (nu exista utilizatori inregistrati).");
                return;
            }

            System.out.println("\n=== Pagina " + (pageNumber + 1) + " din " + totalPages + " ===");
            page.getElementsOnPage().forEach(u -> System.out.println("  " + u));

            System.out.print("[n]ext, [p]revious, [q]uit: ");
            String cmd = scanner.nextLine().trim().toLowerCase();
            switch (cmd) {
                case "n" -> {
                    if (pageNumber >= totalPages - 1) {
                        System.out.println("Nu mai exista pagini in fata!");
                    } else {
                        pageNumber++;
                    }
                }
                case "p" -> {
                    if (pageNumber == 0) {
                        System.out.println("Nu mai exista pagini in spate!");
                    } else {
                        pageNumber--;
                    }
                }
                case "q" -> {
                    return;
                }
                default -> System.out.println("Comanda necunoscuta!");
            }
        }
    }

    /**
     * Displays the friends of a specific user using interactive pagination.
     */
    private void uiPrintFriendsOfUserPaginated() {
        System.out.print("ID utilizator: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        int pageNumber = 0;
        while (true) {
            Page<Utilizator> page = service.getFriendsOnPage(id, pageNumber, pageSize);
            int totalElements = page.getTotalNumberOfElements();
            int totalPages = (totalElements + pageSize - 1) / pageSize;

            if (totalPages == 0) {
                System.out.println("Utilizatorul nu are niciun prieten (Pagina 0 din 0).");
                return;
            }

            System.out.println("\n=== Prietenii utilizatorului " + id + " | Pagina " + (pageNumber + 1) + " din " + totalPages + " ===");
            page.getElementsOnPage().forEach(friend ->
                    System.out.println("  ID: " + friend.getId() + " | Nume: " + friend.getFirstName() + " " + friend.getLastName()));

            System.out.print("[n]ext, [p]revious, [q]uit: ");
            String cmd = scanner.nextLine().trim().toLowerCase();
            switch (cmd) {
                case "n" -> {
                    if (pageNumber >= totalPages - 1) {
                        System.out.println("Nu mai exista pagini in fata!");
                    } else {
                        pageNumber++;
                    }
                }
                case "p" -> {
                    if (pageNumber == 0) {
                        System.out.println("Nu mai exista pagini in spate!");
                    } else {
                        pageNumber--;
                    }
                }
                case "q" -> {
                    return;
                }
                default -> System.out.println("Comanda necunoscuta!");
            }
        }
    }

    private void uiPrintAllFriendships() {
        System.out.println("\n Lista tuturor prieteniilor ");
        service.getAllFriendships().stream()
                .map(p -> "Prietenie: User1 ID = " + p.getId().getE1() + " | User2 ID = " + p.getId().getE2() + " | Din: " + p.getDate())
                .forEach(System.out::println);
    }

    private void uiPrintUsersWithoutFriends() {
        System.out.println("\n Utilizatori fara prieteni ");
        List<Utilizator> usersWithoutFriends = service.getUsersWithoutFriends();

        if (usersWithoutFriends.isEmpty()) {
            System.out.println("Toti utilizatorii au cel putin un prieten.");
        } else {
            usersWithoutFriends.forEach(System.out::println);
        }
    }
}