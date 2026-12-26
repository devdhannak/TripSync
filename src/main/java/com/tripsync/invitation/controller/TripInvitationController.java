package com.tripsync.invitation.controller;

import com.tripsync.invitation.dto.InvitationResponse;
import com.tripsync.invitation.dto.InviteMemberRequest;
import com.tripsync.invitation.service.TripInvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips/{tripId}/invitations")
public class TripInvitationController {

    private final TripInvitationService tripInvitationService;

    // Create Invitation and Send Email
    @PostMapping
    @ResponseStatus(code = org.springframework.http.HttpStatus.CREATED)
    public InvitationResponse inviteMember(@PathVariable Long tripId,
                                           Authentication authentication,
                                           @Valid @RequestBody InviteMemberRequest request){
        return tripInvitationService.inviteMember(tripId,request,getAuthenticationEmail(authentication));
    }

    // Accept Invitation
    @PostMapping("/accept")
    @ResponseStatus(code = HttpStatus.OK)
    public InvitationResponse acceptInvitation(@PathVariable Long tripId,
                                               @RequestParam String token,
                                               Authentication authentication){
        return tripInvitationService.acceptInvitation(tripId, token, getAuthenticationEmail(authentication));
    }

    // Reject Invitation
    @PostMapping("/reject")
    @ResponseStatus(code = HttpStatus.OK)
    public InvitationResponse rejectInvitation(@PathVariable Long tripId,
                                               @RequestParam String token,
                                               Authentication authentication
                                               ){
        return tripInvitationService.rejectInvitation(tripId, token, getAuthenticationEmail(authentication));

    }


    private String getAuthenticationEmail(Authentication authentication){
        if(authentication == null || !authentication.isAuthenticated()){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User is not authenticated");
        }
        return authentication.getName();
    }
}
