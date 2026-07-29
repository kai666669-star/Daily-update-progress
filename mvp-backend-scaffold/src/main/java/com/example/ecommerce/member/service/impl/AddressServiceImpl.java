package com.example.ecommerce.member.service.impl;

import com.example.ecommerce.member.dto.request.AddressRequest;
import com.example.ecommerce.member.dto.response.AddressResponse;
import com.example.ecommerce.member.service.AddressService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {
    @Override
    public List<AddressResponse> list(Long memberId) {
        throw new UnsupportedOperationException("TODO: query addresses owned by member");
    }

    @Override
    public AddressResponse create(Long memberId, AddressRequest request) {
        throw new UnsupportedOperationException("TODO: create address owned by member");
    }

    @Override
    public AddressResponse update(Long memberId, Long addressId, AddressRequest request) {
        throw new UnsupportedOperationException("TODO: verify ownership then update address");
    }

    @Override
    public void delete(Long memberId, Long addressId) {
        throw new UnsupportedOperationException("TODO: verify ownership then delete address");
    }
}

