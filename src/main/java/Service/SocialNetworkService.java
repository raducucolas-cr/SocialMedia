package Service;

import Domain.CererePrietenie;
import Domain.EntityNotFoundException;
import Domain.FriendRequestStatus;
import Domain.Prietenie;
import Domain.ServiceException;
import Domain.Tuple;
import Domain.Utilizator;
import Repository.PagingRepository;
import Repository.PrietenieDbRepository;
import Repository.Repository;
import util.paging.Page;
import util.paging.Pageable;
import utils.observer.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Service for managing users, friendships, friend requests, and communities.
 * Implements {@link Observable} to notify UI controllers upon data changes.
 */
public class SocialNetworkService implements Observable<EntityChangeEvent> {
    private final Repository<Long, Utilizator> userRepo;
    private final Repository<Tuple<Long, Long>, Prietenie> friendshipRepo;
    private final Repository<Long, CererePrietenie> friendRequestRepo;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    public SocialNetworkService(Repository<Long, Utilizator> userRepo,
                                Repository<Tuple<Long, Long>, Prietenie> friendshipRepo,
                                Repository<Long, CererePrietenie> friendRequestRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.friendRequestRepo = friendRequestRepo;
        syncFriendships();
    }

    @Override
    public void addObserver(Observer<EntityChangeEvent> e) {
        observers.add(e);
    }

    @Override
    public void removeObserver(Observer<EntityChangeEvent> e) {
        observers.remove(e);
    }

    @Override
    public void notifyObservers(EntityChangeEvent t) {
        observers.forEach(o -> o.update(t));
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
        notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.ADD));
        return user;
    }

    public Utilizator updateUtilizator(Long id, String newFirstName, String newLastName) {
        userRepo.findOne(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul cu ID-ul " + id + " nu există!"));

        Utilizator updatedUser = new Utilizator(newFirstName, newLastName);
        updatedUser.setId(id);

        userRepo.update(updatedUser);
        notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.UPDATE));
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

        Utilizator deleted = userRepo.delete(id).orElse(toBeDeleted);
        notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.DELETE));
        return deleted;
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
        notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.ADD));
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
        notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.DELETE));
    }

    /**
     * Sends a friendship request from one user to another.
     *
     * @param fromId sender user ID
     * @param toId   recipient user ID
     * @return the newly created {@link CererePrietenie}
     * @throws IllegalArgumentException if any ID is null
     * @throws EntityNotFoundException  if either user does not exist
     * @throws ServiceException         if sending to self, already friends, or a PENDING request already exists
     */
    public CererePrietenie sendFriendRequest(Long fromId, Long toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("ID-urile utilizatorilor nu pot fi nule!");
        }
        if (Objects.equals(fromId, toId)) {
            throw new ServiceException("Nu poți trimite o cerere de prietenie către tine însuți!");
        }

        Utilizator fromUser = userRepo.findOne(fromId)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul expeditor cu ID-ul " + fromId + " nu există!"));
        Utilizator toUser = userRepo.findOne(toId)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul destinatar cu ID-ul " + toId + " nu există!"));

        Prietenie potentialFriendship = new Prietenie(fromId, toId);
        if (friendshipRepo.findOne(potentialFriendship.getId()).isPresent()) {
            throw new ServiceException("Sunteți deja prieteni cu acest utilizator!");
        }

        boolean pendingExists = getStream(friendRequestRepo.findAll())
                .anyMatch(req -> req.getStatus() == FriendRequestStatus.PENDING &&
                        ((req.getFrom().getId().equals(fromId) && req.getTo().getId().equals(toId)) ||
                                (req.getFrom().getId().equals(toId) && req.getTo().getId().equals(fromId))));

        if (pendingExists) {
            throw new ServiceException("Există deja o cerere de prietenie PENDING între acești utilizatori!");
        }

        CererePrietenie request = new CererePrietenie(fromUser, toUser, FriendRequestStatus.PENDING, LocalDateTime.now());
        friendRequestRepo.save(request);
        notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.ADD));
        return request;
    }

    /**
     * Responds to a pending friendship request (APPROVED or REJECTED).
     * Only the recipient may respond, and only once while status is PENDING.
     *
     * @param requestId   ID of the friendship request
     * @param responderId ID of the user responding to the request
     * @param approved    true to approve, false to reject
     * @throws IllegalArgumentException if IDs are null
     * @throws EntityNotFoundException  if the request does not exist
     * @throws ServiceException         if responder is not the recipient or request is no longer PENDING
     */
    public void respondToFriendRequest(Long requestId, Long responderId, boolean approved) {
        if (requestId == null || responderId == null) {
            throw new IllegalArgumentException("ID-ul cererii și al utilizatorului nu pot fi nule!");
        }

        CererePrietenie request = friendRequestRepo.findOne(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Cererea de prietenie cu ID-ul " + requestId + " nu există!"));

        if (!Objects.equals(request.getTo().getId(), responderId)) {
            throw new ServiceException("Doar destinatarul cererii poate răspunde la această invitație!");
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new ServiceException("Această cerere a primit deja un răspuns (" + request.getStatus() + ")!");
        }

        request.setStatus(approved ? FriendRequestStatus.APPROVED : FriendRequestStatus.REJECTED);
        request.setDate(LocalDateTime.now());
        friendRequestRepo.update(request);

        if (approved) {
            addFriendship(request.getFrom().getId(), request.getTo().getId());
        } else {
            notifyObservers(new EntityChangeEvent(EntityChangeEvent.Type.UPDATE));
        }
    }

    /**
     * Returns all friendship requests received by a specific user.
     *
     * @param userId recipient user ID
     * @return list of received {@link CererePrietenie}
     */
    public List<CererePrietenie> getReceivedRequestsForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID-ul utilizatorului nu poate fi nul!");
        }
        return getStream(friendRequestRepo.findAll())
                .filter(req -> Objects.equals(req.getTo().getId(), userId))
                .collect(Collectors.toList());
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