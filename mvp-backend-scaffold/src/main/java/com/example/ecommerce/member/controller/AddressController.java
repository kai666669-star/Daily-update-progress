package com.example.ecommerce.member.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.member.dto.request.AddressRequest;
import com.example.ecommerce.member.dto.response.AddressResponse;
import com.example.ecommerce.member.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/members/me/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    public ApiResponse<List<AddressResponse>> list(LoginMember loginMember) {
        return ApiResponse.ok(addressService.list(loginMember.memberId()));
    }

    @PostMapping
    public ApiResponse<AddressResponse> create(LoginMember loginMember, @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok(addressService.create(loginMember.memberId(), request));
    }

    @PutMapping("/{addressId}")
    public ApiResponse<AddressResponse> update(LoginMember loginMember, @PathVariable Long addressId, @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok(addressService.update(loginMember.memberId(), addressId, request));
    }

    @DeleteMapping("/{addressId}")
    public ApiResponse<Void> delete(LoginMember loginMember, @PathVariable Long addressId) {
        addressService.delete(loginMember.memberId(), addressId);
        return ApiResponse.ok(null);
    }
}

