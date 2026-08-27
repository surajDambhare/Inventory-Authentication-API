package com.actions.inventory.controller;

import com.actions.inventory.dto.MessageResponse;
import com.actions.inventory.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountController {

      @GetMapping("/dashboard")
      public ResponseEntity<MessageResponse> getDashboard(
              @AuthenticationPrincipal CustomUserDetails userDetails) {
           return ResponseEntity.ok(
               new MessageResponse(
                       "Welcome " + userDetails.getDisplayName()));
      }

      @GetMapping("/settings")
      @PreAuthorize("hasAuthority('ROLE_ADMIN')")
      public ResponseEntity<MessageResponse> getSettings() {
          return ResponseEntity.ok(new MessageResponse(
                       "Administrator settings access granted"));
      }
}