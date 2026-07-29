package com.example.ecommerce.member.service;

import com.example.ecommerce.member.dto.request.ChangePasswordRequest;
import com.example.ecommerce.member.dto.request.UpdateMemberRequest;
import com.example.ecommerce.member.dto.response.MemberResponse;

public interface MemberService {
    MemberResponse getProfile(Long memberId);

    MemberResponse updateProfile(Long memberId, UpdateMemberRequest request);

    void changePassword(Long memberId, ChangePasswordRequest request);
}

