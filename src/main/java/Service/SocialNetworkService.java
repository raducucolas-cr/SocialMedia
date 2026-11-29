package Service;

import Domain.EntityNotFoundException;
import Domain.Prietenie;
import Domain.ServiceException;
import Domain.Tuple;
import Domain.Utilizator;
import Repository.Repository;
import util.paging.Page;
import util.paging.Pageable;
import Repository.PrietenieDbRepository;
import Repository.PagingRepository;
import util.paging.Pageable;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import java.time.LocalDateTime;

/**
 * Service pentru gestionarea utilizatorilor, prieteniilor și comunităților.
 * Refactorizat complet în stil Java 8 cu Stream API și Optional.
 */
public class SocialNetworkService {
    private final Repository<Long, Utilizator> userRepo;
    private final Repository<Tuple<Long, Long>, Prietenie> friendshipRepo;

    public SocialNetworkService(Repository<Long, Utilizator> userRepo, Repository<Tuple<Long, Long>, Prietenie> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        syncFriendships();
    }

    private <T> Stream<T> getStream(Iterable<T> iterable) {
        return StreamSupport.stream(iterable.spliterator(), false);
    }

    private void syncFriendships() {
        getStream(friendshipRepo.findAll()).forEach(p -> {
            Long id1 = p.getId().getE1();
            Long id2 = p.getId().getE2();

            userRepo.findOne(id1).ifPresent(u1 ->
                    userRepo.findOne(id2).ifPresent(u2 -> {
                        u1.addFriend(u2);
                        u2.addFriend(u1);
                    })
            );
        });
    }

    public Utilizator addUtilizator(Utilizator user) {
        userRepo.save(user);
        return user;
    }

    public Utilizator updateUtilizator(Long id, String newFirstName, String newLastName) {
        userRepo.findOne(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id + " nu există!"));

        Utilizator updatedUser = new Utilizator(newFirstName, newLastName);
        updatedUser.setId(id);

        userRepo.update(updatedUser);
        return updatedUser;
    }

    public Utilizator removeUtilizator(Long id) {
        Utilizator toBeDeleted = userRepo.findOne(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id + " nu există!"));

        getStream(friendshipRepo.findAll())
                .filter(p -> p.getId().getE1().equals(id) || p.getId().getE2().equals(id))
                .map(Prietenie::getId)
                .collect(Collectors.toList())
                .forEach(friendshipRepo::delete);

        toBeDeleted.getFriends().forEach(friend -> friend.removeFriend(toBeDeleted));

        return userRepo.delete(id).orElse(toBeDeleted);
    }

    public void addFriendship(Long id1, Long id2) {
        if (Objects.equals(id1, id2)) {
            throw new ServiceException("ID-urile utilizatorilor trebuie să fie diferite!");
        }

        Utilizator u1 = userRepo.findOne(id1)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id1 + " nu există!"));
        Utilizator u2 = userRepo.findOne(id2)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id2 + " nu există!"));

        Prietenie p = new Prietenie(id1, id2);
        if (friendshipRepo.findOne(p.getId()).isPresent()) {
            throw new ServiceException("Utilizatorii sunt deja prieteni!");
        }

        friendshipRepo.save(p);

        u1.addFriend(u2);
        u2.addFriend(u1);
    }

    public void removeFriendship(Long id1, Long id2) {
        if (Objects.equals(id1, id2)) {
            throw new ServiceException("ID-urile utilizatorilor trebuie să fie diferite!");
        }

        Utilizator u1 = userRepo.findOne(id1)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id1 + " nu există!"));
        Utilizator u2 = userRepo.findOne(id2)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id2 + " nu există!"));

        Prietenie p = new Prietenie(id1, id2);
        friendshipRepo.delete(p.getId())
                .orElseThrow(() -> new EntityNotFoundException("Prietenia dintre utilizatorii " + id1 + " și " + id2 + " nu există!"));

        u1.removeFriend(u2);
        u2.removeFriend(u1);
    }

    public List<Utilizator> getAllUsers() {
        return getStream(userRepo.findAll()).collect(Collectors.toList());
    }

    public List<Prietenie> getAllFriendships() {
        return getStream(friendshipRepo.findAll()).collect(Collectors.toList());
    }

    public List<Utilizator> getFriendsOf(Long userId) {
        userRepo.findOne(userId)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + userId + " nu există!"));

        return getStream(friendshipRepo.findAll())
                .filter(p -> p.getId().getE1().equals(userId) || p.getId().getE2().equals(userId))
                .map(p -> p.getId().getE1().equals(userId) ? p.getId().getE2() : p.getId().getE1())
                .map(userRepo::findOne)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    public List<Utilizator> getUsersWithoutFriends() {
        return getStream(userRepo.findAll())
                .filter(u -> getFriendsOf(u.getId()).isEmpty())
                .collect(Collectors.toList());
    }

    public int getNumberOfCommunities() {
        Set<Long> visited = new HashSet<>();
        return (int) getAllUsers().stream()
                .filter(u -> !visited.contains(u.getId()))
                .peek(u -> dfs(u, visited, new ArrayList<>()))
                .count();
    }

    public List<Utilizator> getMostSociableCommunity() {
        Set<Long> visited = new HashSet<>();

        return getAllUsers().stream()
                .filter(u -> !visited.contains(u.getId()))
                .map(u -> {
                    List<Utilizator> community = new ArrayList<>();
                    dfs(u, visited, community);
                    return community;
                })
                .max(Comparator.comparingInt(this::calculateMaxPathInCommunity))
                .orElse(Collections.emptyList());
    }

    private void dfs(Utilizator user, Set<Long> visited, List<Utilizator> community) {
        visited.add(user.getId());
        community.add(user);

        getFriendsOf(user.getId()).stream()
                .filter(friend -> !visited.contains(friend.getId()))
                .forEach(friend -> dfs(friend, visited, community));
    }

    private int calculateMaxPathInCommunity(List<Utilizator> community) {
        return community.stream()
                .mapToInt(this::bfsLongestPath)
                .max()
                .orElse(0);
    }

    private int bfsLongestPath(Utilizator start) {
        Map<Long, Integer> dist = new HashMap<>();
        Queue<Utilizator> q = new LinkedList<>();
        dist.put(start.getId(), 0);
        q.add(start);
        int maxDist = 0;

        while (!q.isEmpty()) {
            Utilizator curr = q.poll();
            int d = dist.get(curr.getId());
            maxDist = Math.max(maxDist, d);

            getFriendsOf(curr.getId()).stream()
                    .filter(neighbour -> !dist.containsKey(neighbour.getId()))
                    .forEach(neighbour -> {
                        dist.put(neighbour.getId(), d + 1);
                        q.add(neighbour);
                    });
        }
        return maxDist;
    }
    /**
     * Retrieves a paginated list of users.
     *
     * @param pageNumber zero-based page index
     * @param pageSize   number of users per page
     * @return a Page of Utilizator entities
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws ServiceException         if the configured repository does not support pagination
     */
    public Page<Utilizator> getUsersOnPage(int pageNumber, int pageSize) {
        if (pageNumber < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("Page number must be >= 0 and page size must be > 0!");
        }
        if (!(userRepo instanceof PagingRepository<Long, Utilizator> pagingUserRepo)) {
            throw new ServiceException("Paginarea este suportata doar pentru repository.type=DATABASE!");
        }
        return pagingUserRepo.findAllOnPage(new Pageable(pageNumber, pageSize));
    }

    /**
     * Retrieves a paginated list of friends for a specific user.
     *
     * @param userId     ID of the user whose friends are retrieved
     * @param pageNumber zero-based page index
     * @param pageSize   number of friends per page
     * @return a Page of Utilizator friends
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws EntityNotFoundException  if no user exists with the given ID
     * @throws ServiceException         if the configured friendship repository does not support pagination
     */
    public Page<Utilizator> getFriendsOnPage(Long userId, int pageNumber, int pageSize) {
        if (pageNumber < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("Page number must be >= 0 and page size must be > 0!");
        }
        userRepo.findOne(userId)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + userId + " nu există!"));

        if (!(friendshipRepo instanceof PrietenieDbRepository dbFriendshipRepo)) {
            throw new ServiceException("Paginarea prietenilor este suportata doar pentru repository.type=DATABASE!");
        }
        return dbFriendshipRepo.findFriendsOnPage(userId, new Pageable(pageNumber, pageSize));
    }
}