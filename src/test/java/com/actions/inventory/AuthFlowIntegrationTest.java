package com.actions.inventory;

import com.actions.inventory.model.User;
import com.actions.inventory.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;


    private String registrationBody(String username, String email, String password, String role) {

        return """
                {
                    "username": "%s",
                    "email": "%s",
                    "password": "%s",
                    "role": "%s"
                }
                """.formatted(
                username,
                email,
                password,
                role
        );
    }


    private String loginBody(String email, String password) {

        return """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(
                email,
                password
        );
    }


    private String loginAndGetToken(String email, String password) throws Exception {

        String response = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        loginBody(
                                                email,
                                                password
                                        )
                                )
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(response);

        return json
                .get("accessToken")
                .asText();
    }



    @Test
    void shouldRegisterStandardUserSuccessfully() throws Exception {

        String request = registrationBody(
                "candidate01",
                "candidate_01@example.com",
                "Secure@12",
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated())
                .andExpect(
                        jsonPath("$.message")
                                .value("Registration successful")
                );
    }



    @Test
    void shouldRejectRegistrationFromRestrictedCountry() throws Exception {

        String request = registrationBody(
                "candidate02",
                "candidate_02@example.com",
                "Secure@12",
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IR")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }



    @Test
    void shouldRejectRegistrationWhenCountryHeaderIsMissing() throws Exception {

        String request = registrationBody(
                "candidate03",
                "candidate_03@example.com",
                "Secure@12",
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }



    @Test
    void shouldRejectInvalidUsername() throws Exception {

        String request = registrationBody(
                "short",
                "candidate_04@example.com",
                "Secure@12",
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }



    @Test
    void shouldRejectInvalidPassword() throws Exception {

        String request = registrationBody(
                "candidate05",
                "candidate_05@example.com",
                "password",
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }



    @Test
    void shouldRejectInvalidEmail() throws Exception {

        String request = registrationBody(
                "candidate06",
                "candidate@example.com",
                "Secure@12",
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }



    @Test
    void shouldStorePasswordAsHash() throws Exception {

        String username = "candidate07";
        String email = "candidate_07@example.com";
        String password = "Secure@12";

        String request = registrationBody(
                username,
                email,
                password,
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated());

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        assertNotEquals(
                password,
                user.getPasswordHash()
        );

        assertTrue(
                user.getPasswordHash().startsWith("$2")
        );
    }




    @Test
    void shouldLoginSuccessfully() throws Exception {

        String email = "candidate_08@example.com";
        String password = "Secure@12";

        String registration = registrationBody(
                "candidate08",
                email,
                password,
                "ROLE_USER"
        );

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registration)
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        loginBody(
                                                email,
                                                password
                                        )
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.accessToken")
                                .isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.tokenType")
                                .value("Bearer")
                )
                .andExpect(
                        jsonPath("$.expiresInSeconds")
                                .isNumber()
                );
    }




    @Test
    void shouldRejectInvalidLogin() throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        loginBody(
                                                "does_not_exist@example.com",
                                                "Wrong@123"
                                        )
                                )
                )
                .andExpect(status().isBadRequest());
    }




    @Test
    void shouldRejectDashboardWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/api/dashboard")
                )
                .andExpect(status().isUnauthorized());
    }



    @Test
    void shouldAllowAuthenticatedUserToAccessDashboard() throws Exception {

        String email = "candidate_11@example.com";
        String password = "Secure@12";

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        registrationBody(
                                                "candidate11",
                                                email,
                                                password,
                                                "ROLE_USER"
                                        )
                                )
                )
                .andExpect(status().isCreated());

        String token = loginAndGetToken(
                email,
                password
        );

        mockMvc.perform(
                        get("/api/dashboard")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.message")
                                .value("Welcome candidate11")
                );
    }




    @Test
    void standardUserShouldNotAccessSettings() throws Exception {

        String email = "candidate_12@example.com";
        String password = "Secure@12";

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        registrationBody(
                                                "candidate12",
                                                email,
                                                password,
                                                "ROLE_USER"
                                        )
                                )
                )
                .andExpect(status().isCreated());

        String token = loginAndGetToken(
                email,
                password
        );

        mockMvc.perform(
                        get("/api/settings")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isForbidden());
    }



    @Test
    void adminShouldAccessSettings() throws Exception {

        String token = loginAndGetToken(
                "admin_user@example.com",
                "Admin@123"
        );

        mockMvc.perform(
                        get("/api/settings")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "Administrator settings access granted"
                                )
                );
    }



    @Test
    void authenticatedUserCanLoginUseDashboardAndLogout() throws Exception {

        String email = "candidate_14@example.com";
        String password = "Secure@12";

        mockMvc.perform(
                        post("/api/auth/register")
                                .header("X-Country-Code", "IN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        registrationBody(
                                                "candidate14",
                                                email,
                                                password,
                                                "ROLE_USER"
                                        )
                                )
                )
                .andExpect(status().isCreated());

        String token = loginAndGetToken(
                email,
                password
        );

        mockMvc.perform(
                        get("/api/dashboard")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk());

        mockMvc.perform(
                        post("/api/auth/logout")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.message")
                                .value("candidate14 Logged Out")
                );

        mockMvc.perform(
                        get("/api/dashboard")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isUnauthorized());
    }
}