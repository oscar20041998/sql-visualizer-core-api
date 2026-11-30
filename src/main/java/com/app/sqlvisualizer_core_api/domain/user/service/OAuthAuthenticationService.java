package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthAuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthIdentityLinkResponse;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;

public interface OAuthAuthenticationService {

    AuthenticationResponse authenticate(OAuthAuthenticationRequest request);

    OAuthIdentityLinkResponse linkIdentity(User user, OAuthAuthenticationRequest request);
}
