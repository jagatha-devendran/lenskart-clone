package com.lenskart.clone.user.service;

import com.lenskart.clone.user.config.ApiException;
import com.lenskart.clone.user.dto.AddressDto;
import com.lenskart.clone.user.dto.AddressRequest;
import com.lenskart.clone.user.entity.Address;
import com.lenskart.clone.user.entity.User;
import com.lenskart.clone.user.repository.AddressRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Transactional(readOnly = true)
    public List<AddressDto> list(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescIdDesc(userId)
                .stream()
                .map(AddressDto::from)
                .toList();
    }

    @Transactional
    public AddressDto create(User user, AddressRequest request) {
        validateRequest(request);
        boolean makeDefault = Boolean.TRUE.equals(request.isDefault());
        if (makeDefault) {
            addressRepository.clearDefaultForUser(user.getId());
        }

        Address address = new Address();
        address.setUser(user);
        applyFields(address, request, makeDefault);
        return AddressDto.from(addressRepository.save(address));
    }

    @Transactional
    public AddressDto update(Long userId, Long addressId, AddressRequest request) {
        validateRequest(request);
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found"));

        boolean makeDefault = Boolean.TRUE.equals(request.isDefault());
        if (makeDefault) {
            addressRepository.clearDefaultForUser(userId);
        }
        applyFields(address, request, makeDefault);
        return AddressDto.from(addressRepository.save(address));
    }

    @Transactional
    public void delete(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found"));
        addressRepository.delete(address);
    }

    private static void applyFields(Address address, AddressRequest request, boolean makeDefault) {
        address.setLabel(isBlank(request.label()) ? "HOME" : request.label().trim().toUpperCase());
        address.setName(request.name().trim());
        address.setPhone(request.phone().trim());
        address.setLine1(request.line1().trim());
        address.setLine2(isBlank(request.line2()) ? null : request.line2().trim());
        address.setCity(request.city().trim());
        address.setState(request.state().trim());
        address.setPincode(request.pincode().trim());
        address.setIsDefault(makeDefault);
    }

    private static void validateRequest(AddressRequest request) {
        if (request == null
                || isBlank(request.name())
                || isBlank(request.phone())
                || isBlank(request.line1())
                || isBlank(request.city())
                || isBlank(request.state())
                || isBlank(request.pincode())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "name, phone, line1, city, state, and pincode are required");
        }
        if (!request.pincode().trim().matches("\\d{6}")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "pincode must be 6 digits");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
