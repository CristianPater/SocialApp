package org.example.service;

import org.example.exceptions.ServiceException;
import org.example.models.FriendRequest;
import org.example.models.RequestStatus;
import org.example.models.User;
import org.example.repository.Repository;
import org.example.observer.AbstractObservable;
import org.example.observer.ChangeEvent;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class FriendRequestService extends AbstractObservable<ChangeEvent> {

    private final Repository<Long, FriendRequest> requestRepo;
    private final Repository<Integer, User> userRepo;
    private final FriendshipService friendshipService;

    public FriendRequestService(Repository<Long, FriendRequest> requestRepo,
                                Repository<Integer, User> userRepo,
                                FriendshipService friendshipService) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.friendshipService = friendshipService;
    }

    /** Sends a request from one user to another; it starts as PENDING. */
    public FriendRequest sendRequest(int fromId, int toId) {
        findUser(fromId);
        findUser(toId);
        if (fromId == toId)
            throw new ServiceException("You cannot send a friend request to yourself");
        if (friendshipService.areFriends(fromId, toId))
            throw new ServiceException("These users are already friends");
        if (pendingBetween(fromId, toId).isPresent())
            throw new ServiceException("There is already a pending request between these users");

        // id 0 is a placeholder: the database generates the real one
        FriendRequest request = new FriendRequest(
                0L, fromId, toId, RequestStatus.PENDING, LocalDateTime.now());
        requestRepo.save(request);
        notifyObservers(ChangeEvent.REQUESTS_CHANGED);
        return request;
    }

    public void approveRequest(long requestId, int responderId) {
        answer(requestId, responderId, RequestStatus.APPROVED);
    }

    public void rejectRequest(long requestId, int responderId) {
        answer(requestId, responderId, RequestStatus.REJECTED);
    }

    /** Requests received by the given user, newest first. */
    public List<FriendRequest> getReceivedRequests(int userId) {
        List<FriendRequest> received = new ArrayList<>(
                requestRepo.findAll(r -> r.getTo() == userId));
        received.sort(Comparator.comparing(FriendRequest::getDate).reversed());
        return received;
    }

    private void answer(long requestId, int responderId, RequestStatus newStatus) {
        FriendRequest request = requestRepo.findOne(requestId)
                .orElseThrow(() -> new ServiceException("Request " + requestId + " does not exist"));
        if (request.getTo() != responderId)
            throw new ServiceException("Only the recipient can answer a friend request");
        if (request.getStatus() != RequestStatus.PENDING)
            throw new ServiceException("This request was already answered");

        if (newStatus == RequestStatus.APPROVED) {
            String fromName = findUser(request.getFrom()).getName();
            String toName = findUser(request.getTo()).getName();
            friendshipService.addFriendship(fromName, toName);
        }
        if (requestRepo.update(request.withStatus(newStatus)).isPresent())
            throw new ServiceException("Request " + requestId + " does not exist");
        notifyObservers(ChangeEvent.REQUESTS_CHANGED);
    }

    private Optional<FriendRequest> pendingBetween(int a, int b) {
        for (FriendRequest r : requestRepo.findAll()) {
            boolean sameDirection = r.getFrom() == a && r.getTo() == b;
            boolean reversed = r.getFrom() == b && r.getTo() == a;
            if (r.getStatus() == RequestStatus.PENDING && (sameDirection || reversed))
                return Optional.of(r);
        }
        return Optional.empty();
    }

    private User findUser(int id) {
        return userRepo.findOne(id)
                .orElseThrow(() -> new ServiceException("User " + id + " does not exist"));
    }
}