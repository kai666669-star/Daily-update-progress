package com.example.ecommerce.member.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.member.dto.request.ChangePasswordRequest;
import com.example.ecommerce.member.dto.request.UpdateMemberRequest;
import com.example.ecommerce.member.dto.response.MemberResponse;
import com.example.ecommerce.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members/me")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @GetMapping
    public ApiResponse<MemberResponse> getProfile(LoginMember loginMember) {
        return ApiResponse.ok(memberService.getProfile(loginMember.memberId()));
    }

    @PutMapping
    public ApiResponse<MemberResponse> updateProfile(LoginMember loginMember, @Valid @RequestBody UpdateMemberRequest request) {
        return ApiResponse.ok(memberService.updateProfile(loginMember.memberId(), request));
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(LoginMember loginMember, @Valid @RequestBody ChangePasswordRequest request) {
        memberService.changePassword(loginMember.memberId(), request);
        return ApiResponse.ok(null);
    }
}

