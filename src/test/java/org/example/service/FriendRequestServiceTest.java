package org.example.service;

import org.example.exceptions.ServiceException;
import org.example.models.FriendRequest;
import org.example.models.Friendship;
import org.example.models.RequestStatus;
import org.example.models.User;
import org.example.repository.Repository;
import org.example.service.validator.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FriendRequestServiceTest {

    @Mock private Repository<Long, FriendRequest> requestRepo;
    @Mock private Repository<Integer, User> userRepo;
    @Mock private Repository<Integer, Friendship> friendshipRepo;

    private FriendRequestService service;
    private final User alice = new User(1, "Alice", "pw");
    private final User bob = new User(2, "Bob", "pw");

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        Validator<Friendship> acceptAll = friendship -> { };
        FriendshipService friendshipService =
                new FriendshipService(userRepo, friendshipRepo, acceptAll);
        service = new FriendRequestService(requestRepo, userRepo, friendshipService);
    }

    private FriendRequest request(long id, int from, int to, RequestStatus status) {
        return new FriendRequest(id, from, to, status, LocalDateTime.now());
    }

    private void stubUsers() {
        when(userRepo.findOne(1)).thenReturn(Optional.of(alice));
        when(userRepo.findOne(2)).thenReturn(Optional.of(bob));
        when(userRepo.findAll()).thenReturn(List.of(alice, bob));
    }

    @Test
    void sendRequestToYourselfThrows() {
        when(userRepo.findOne(1)).thenReturn(Optional.of(alice));

        assertThrows(ServiceException.class, () -> service.sendRequest(1, 1));
        verify(requestRepo, never()).save(any());
    }

    @Test
    void duplicatePendingRequestThrows() {
        stubUsers();
        when(friendshipRepo.findAll()).thenReturn(List.of());
        when(requestRepo.findAll())
                .thenReturn(List.of(request(5L, 1, 2, RequestStatus.PENDING)));

        assertThrows(ServiceException.class, () -> service.sendRequest(2, 1));
        verify(requestRepo, never()).save(any());
    }

    @Test
    void approvingARequestSavesTheFriendship() {
        stubUsers();
        when(friendshipRepo.findAll()).thenReturn(List.of());
        when(requestRepo.findOne(5L))
                .thenReturn(Optional.of(request(5L, 1, 2, RequestStatus.PENDING)));
        when(requestRepo.update(any(FriendRequest.class))).thenReturn(Optional.empty());

        service.approveRequest(5L, 2);

        ArgumentCaptor<FriendRequest> updated = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).update(updated.capture());
        assertEquals(RequestStatus.APPROVED, updated.getValue().getStatus());
        verify(friendshipRepo).save(any(Friendship.class));
    }

    @Test
    void rejectingARequestDoesNotSaveAFriendship() {
        when(requestRepo.findOne(5L))
                .thenReturn(Optional.of(request(5L, 1, 2, RequestStatus.PENDING)));
        when(requestRepo.update(any(FriendRequest.class))).thenReturn(Optional.empty());

        service.rejectRequest(5L, 2);

        ArgumentCaptor<FriendRequest> updated = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).update(updated.capture());
        assertEquals(RequestStatus.REJECTED, updated.getValue().getStatus());
        verify(friendshipRepo, never()).save(any());
    }

    @Test
    void onlyTheRecipientCanAnswer() {
        when(requestRepo.findOne(5L))
                .thenReturn(Optional.of(request(5L, 1, 2, RequestStatus.PENDING)));

        assertThrows(ServiceException.class, () -> service.approveRequest(5L, 1));
        verify(requestRepo, never()).update(any());
    }

    @Test
    void aRequestCanBeAnsweredOnlyOnce() {
        when(requestRepo.findOne(5L))
                .thenReturn(Optional.of(request(5L, 1, 2, RequestStatus.APPROVED)));

        assertThrows(ServiceException.class, () -> service.rejectRequest(5L, 2));
        verify(requestRepo, never()).update(any());
    }
}
