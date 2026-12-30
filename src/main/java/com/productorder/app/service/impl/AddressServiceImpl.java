package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.AddressRequest;
import com.productorder.app.dto.response.AddressResponse;
import com.productorder.app.entity.Address;
import com.productorder.app.entity.User;
import com.productorder.app.exception.ResourceNotFoundException;
import com.productorder.app.repository.AddressRepository;
import com.productorder.app.repository.UserRepository;
import com.productorder.app.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AddressResponse addAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Address address = Address.builder()
                .user(user)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .country(request.getCountry())
                .build();

        return MapperUtil.toAddressResponse(addressRepository.save(address));
    }

    @Override
    public List<AddressResponse> getUserAddresses(Long userId) {
        return addressRepository.findByUserId(userId).stream()
                .map(MapperUtil::toAddressResponse)
                .collect(Collectors.toList());
    }
}
