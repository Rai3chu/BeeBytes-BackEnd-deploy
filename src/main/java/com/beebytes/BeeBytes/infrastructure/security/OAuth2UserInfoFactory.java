package com.beebytes.BeeBytes.infrastructure.security;


import com.beebytes.BeeBytes.application.dto.oauth.OAuth2UserInfo;
import org.springframework.security.oauth2.core.user.OAuth2User;
import java.util.Map;

public class OAuth2UserInfoFactory {

    public static OAuth2UserInfo getOAuth2UserInfo(String registrationId, OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();

        if (registrationId.equalsIgnoreCase("github")) {
            String name = (String) attributes.get("name");
            if (name == null || name.isBlank()) {
                name = (String) attributes.get("login");
            }

            return new OAuth2UserInfo(
                    String.valueOf(attributes.get("id")),
                    name,
                    (String) attributes.get("email"),
                    "GITHUB",
                    (String) attributes.get("avatar_url"),
                    (String) attributes.get("html_url")
            );
        }

        throw new IllegalArgumentException("Provedor de login não suportado: " + registrationId);
    }
}
