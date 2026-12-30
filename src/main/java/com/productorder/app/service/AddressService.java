package com.productorder.app.service;

import com.productorder.app.dto.request.AddressRequest;
import com.productorder.app.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {

    AddressResponse addAddress(Long userId, AddressRequest request);

    List<AddressResponse> getUserAddresses(Long userId);
}
