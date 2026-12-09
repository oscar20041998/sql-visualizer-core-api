package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.service.AuthenticationService;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthAuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SignoutControllerTest {

    private final AuthenticationService service = mock(AuthenticationService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(
                        new AuthenticationController(service, mock(OAuthAuthenticationService.class)))
                .setValidator(validator)
                .build();
    }

    @Test
    void signoutDoesNotRequireAccessToken() throws Exception {
        mvc.perform(post("/api/auth/signout").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"token\"}"))
                .andExpect(status().isNoContent());
        verify(service).signout("token");
    }

    @Test
    void rejectsMissingBlankAndNonStringTokens() throws Exception {
        for (String json : new String[]{"{}", "{\"refreshToken\":\" \"}", "{\"refreshToken\":123}",
                "{\"refreshToken\":null}"}) {
            mvc.perform(post("/api/auth/signout").contentType(MediaType.APPLICATION_JSON).content(json))
                    .andExpect(status().isBadRequest());
        }
        verify(service, never()).signout(org.mockito.ArgumentMatchers.any());
    }
}
