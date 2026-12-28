package com.tripsync.invitation.controller;

import com.tripsync.invitation.entity.InvitationStatus;
import com.tripsync.invitation.entity.TripInvitation;
import com.tripsync.invitation.repository.TripInvitationRepository;
import com.tripsync.invitation.service.InvitationEmailService;
import com.tripsync.invitation.service.TripInvitationService;
import com.tripsync.notification.service.TripNotificationService;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.entity.TripMemberRole;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TripInvitationControllerTests {

    @Mock private TripInvitationRepository invitationRepository;
    @Mock private TripRepository tripRepository;
    @Mock private UserRepository userRepository;
    @Mock private InvitationEmailService emailService;
    @Mock private TripMemberRepository memberRepository;
    @Mock private TripNotificationService notificationService;

    private MockMvc mvc;
    private Trip trip;

    @BeforeEach
    void setUp() {
        User owner = new User();
        owner.setId(10L);

        trip = new Trip();
        trip.setId(1L);
        trip.setTitle("Weekend trip");
        trip.setOwner(owner);

        TripInvitationService service = new TripInvitationService(invitationRepository, tripRepository,
                userRepository, emailService, memberRepository, notificationService);
        ReflectionTestUtils.setField(service, "expirationHours", 48);
        mvc = MockMvcBuilders.standaloneSetup(new TripInvitationController(service)).build();
    }

    @Test
    void ownerCanInviteViewer() throws Exception {
        when(invitationRepository.save(any(TripInvitation.class))).thenAnswer(call -> {
            TripInvitation invitation = call.getArgument(0);
            invitation.setId(100L);
            return invitation;
        });

        inviteAs(10L)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invitationId").value(100))
                .andExpect(jsonPath("$.proposedRole").value("VIEWER"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(emailService).sendInvitation(eq("viewer@example.com"), eq("Weekend trip"), anyString());
    }

    @Test
    void nonOwnerCannotInviteViewer() throws Exception {
        inviteAs(11L).andExpect(status().isForbidden());
        verifyNoInteractions(invitationRepository, emailService);
    }

    @Test
    void inviteeCanAcceptAndRetryWithoutCreatingAnotherMembership() throws Exception {
        stubPendingInvitation();
        when(invitationRepository.save(any(TripInvitation.class))).thenAnswer(call -> call.getArgument(0));

        acceptAs(1L, "viewer@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
        acceptAs(1L, "viewer@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        verify(memberRepository).save(argThat(member ->
                member.getTrip() == trip && member.getUser().getId().equals(11L)
                        && member.getRole() == TripMemberRole.VIEWER && member.getJoinedAt() != null));
        verify(invitationRepository).save(any(TripInvitation.class));
    }

    @Test
    void existingMemberCanAcceptWithoutChangingMembership() throws Exception {
        stubPendingInvitation();
        when(memberRepository.existsByTripIdAndUserId(1L, 11L)).thenReturn(true);
        when(invitationRepository.save(any(TripInvitation.class))).thenAnswer(call -> call.getArgument(0));

        acceptAs(1L, "viewer@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        verify(memberRepository, never()).save(any(TripMember.class));
    }

    @Test
    void anotherAccountCannotAcceptTheInvitation() throws Exception {
        stubPendingInvitation();

        acceptAs(1L, "another@example.com").andExpect(status().isForbidden());

        verify(invitationRepository, never()).save(any(TripInvitation.class));
        verifyNoInteractions(memberRepository);
    }

    @Test
    void inviteeCannotAcceptThroughAnotherTrip() throws Exception {
        stubPendingInvitation();

        acceptAs(2L, "viewer@example.com").andExpect(status().isBadRequest());

        verify(invitationRepository, never()).save(any(TripInvitation.class));
        verifyNoInteractions(memberRepository);
    }

    private void stubPendingInvitation() {
        TripInvitation invitation = new TripInvitation();
        invitation.setId(100L);
        invitation.setTrip(trip);
        invitation.setInviteeEmail("viewer@example.com");
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(LocalDateTime.now().plusHours(1));
        when(invitationRepository.findByTokenHash(anyString())).thenReturn(Optional.of(invitation));
    }

    private ResultActions acceptAs(Long tripId, String email) throws Exception {
        User invitee = new User();
        invitee.setId(11L);
        invitee.setEmail(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(invitee));

        return mvc.perform(post("/api/trips/{tripId}/invitations/accept", tripId)
                .principal(UsernamePasswordAuthenticationToken.authenticated(email, null, List.of()))
                .param("token", "test-token"));
    }

    private ResultActions inviteAs(Long userId) throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        User inviter = new User();
        inviter.setId(userId);
        inviter.setEmail("inviter@example.com");
        when(userRepository.findByEmail(inviter.getEmail())).thenReturn(Optional.of(inviter));

        return mvc.perform(post("/api/trips/1/invitations")
                .principal(UsernamePasswordAuthenticationToken.authenticated(inviter.getEmail(), null, List.of()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"viewer@example.com","role":"VIEWER"}
                        """));
    }
}
