package com.example.ecommerce.member.service.impl;

import com.example.ecommerce.member.dto.request.ChangePasswordRequest;
import com.example.ecommerce.member.dto.request.UpdateMemberRequest;
import com.example.ecommerce.member.dto.response.MemberResponse;
import com.example.ecommerce.member.service.MemberService;
import org.springframework.stereotype.Service;

@Service
public class MemberServiceImpl implements MemberService {
    @Override
    public MemberResponse getProfile(Long memberId) {
        throw new UnsupportedOperationException("TODO: query member by memberId");
    }

    @Override
    public MemberResponse updateProfile(Long memberId, UpdateMemberRequest request) {
        throw new UnsupportedOperationException("TODO: update own member profile");
    }

    @Override
    public void changePassword(Long memberId, ChangePasswordRequest request) {
        throw new UnsupportedOperationException("TODO: verify old password and save encrypted new password");
    }
}

