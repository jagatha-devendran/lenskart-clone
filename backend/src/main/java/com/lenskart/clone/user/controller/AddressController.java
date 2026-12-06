package com.lenskart.clone.user.controller;

import com.lenskart.clone.user.dto.AddressDto;
import com.lenskart.clone.user.dto.AddressRequest;
import com.lenskart.clone.user.service.AddressService;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final AuthenticatedUserService authenticatedUserService;

    public AddressController(AddressService addressService, AuthenticatedUserService authenticatedUserService) {
        this.addressService = addressService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public ResponseEntity<List<AddressDto>> list() {
        return ResponseEntity.ok(addressService.list(authenticatedUserService.requireCurrentUserId()));
    }

    @PostMapping
    public ResponseEntity<AddressDto> create(@RequestBody AddressRequest request) {
        AddressDto created = addressService.create(authenticatedUserService.requireCurrentUser(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressDto> update(@PathVariable Long id, @RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.update(authenticatedUserService.requireCurrentUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        addressService.delete(authenticatedUserService.requireCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
