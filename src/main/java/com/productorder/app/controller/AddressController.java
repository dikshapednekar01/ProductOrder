package com.productorder.app.controller;

import com.productorder.app.dto.request.AddressRequest;
import com.productorder.app.dto.response.AddressResponse;
import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.security.UserDetailsImpl;
import com.productorder.app.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /**
     * POST /api/addresses
     * Save a new delivery address for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody AddressRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address saved.",
                        addressService.addAddress(currentUser.getId(), request)));
    }

    /**
     * GET /api/addresses
     * List all addresses saved by the authenticated user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getUserAddresses(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {

        return ResponseEntity.ok(
                ApiResponse.success("Addresses retrieved.",
                        addressService.getUserAddresses(currentUser.getId())));
    }
}
