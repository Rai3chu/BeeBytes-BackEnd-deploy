package com.beebytes.BeeBytes.application.dto.oauth;


public record OAuth2UserInfo(
        String providerId,
        String name,
        String email,
        String provider,
        String avatarUrl,
        String profileUrl
) {}
