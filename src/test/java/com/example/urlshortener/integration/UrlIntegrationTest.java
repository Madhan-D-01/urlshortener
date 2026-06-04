package com.example.urlshortener.integration;

import com.example.urlshortener.TestCacheConfig;

import com.example.urlshortener.dto.UrlRequestDto;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.dto.auth.AuthResponse;
import com.example.urlshortener.dto.auth.LoginRequest;
import com.example.urlshortener.dto.auth.RegisterRequest;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.context.annotation.Import;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest                          // loads full Spring context
@AutoConfigureMockMvc                    // gives us MockMvc for HTTP calls
@ActiveProfiles("test") 
@Import(TestCacheConfig.class)  // uses application-test.properties
@TestMethodOrder(MethodOrderer.OrderAnnotation.class) // run tests in order
@DirtiesContext(classMode =
        DirtiesContext.ClassMode.AFTER_CLASS) // reset context after all tests
@DisplayName("URL Shortener Integration Tests")
class UrlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UrlMappingRepository urlMappingRepository;

    @Autowired
    private ClickAnalyticsRepository clickAnalyticsRepository;

    @Autowired
    private UserRepository userRepository;

    // Shared token across tests
    private static String jwtToken;
    private static String createdShortCode;

    // ==================================================
    // AUTH TESTS
    // ==================================================

    @Test
    @Order(1)
    @DisplayName("Should register a new user successfully")
    void shouldRegisterUser() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("integrationuser");
        request.setEmail("integration@test.com");
        request.setPassword("test123");

        MvcResult result = mockMvc.perform(
                post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username")
                        .value("integrationuser"))
                .andReturn();

        // Save token for subsequent tests
        String response = result.getResponse()
                .getContentAsString();
        AuthResponse authResponse = objectMapper
                .readValue(response, AuthResponse.class);
        jwtToken = authResponse.getToken();

        assertNotNull(jwtToken);

        // Verify user saved in DB
        assertTrue(userRepository
                .existsByUsername("integrationuser"));
    }

    @Test
    @Order(2)
    @DisplayName("Should fail registration with duplicate username")
    void shouldFailDuplicateRegistration() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("integrationuser"); // same username
        request.setEmail("other@test.com");
        request.setPassword("test123");

        mockMvc.perform(
                post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(3)
    @DisplayName("Should login successfully and return token")
    void shouldLoginSuccessfully() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setUsername("integrationuser");
        request.setPassword("test123");

        mockMvc.perform(
                post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username")
                        .value("integrationuser"));
    }

    @Test
    @Order(4)
    @DisplayName("Should fail login with wrong password")
    void shouldFailLoginWithWrongPassword() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setUsername("integrationuser");
        request.setPassword("wrongpassword");

        mockMvc.perform(
                post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ==================================================
    // URL SHORTENING TESTS
    // ==================================================

    @Test
    @Order(5)
    @DisplayName("Should shorten URL and return 201")
    void shouldShortenUrl() throws Exception {

        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("https://www.google.com");

        MvcResult result = mockMvc.perform(
                post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.google.com"))
                .andExpect(jsonPath("$.shortCode").isNotEmpty())
                .andExpect(jsonPath("$.shortUrl").isNotEmpty())
                .andReturn();

        // Save short code for subsequent tests
        String response = result.getResponse()
                .getContentAsString();
        UrlResponseDto urlResponse = objectMapper
                .readValue(response, UrlResponseDto.class);
        createdShortCode = urlResponse.getShortCode();

        assertNotNull(createdShortCode);

        // Verify saved in DB
        assertTrue(urlMappingRepository
                .existsByShortCode(createdShortCode));
    }

    @Test
    @Order(6)
    @DisplayName("Should shorten URL with custom alias")
    void shouldShortenUrlWithCustomAlias() throws Exception {

        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("https://www.youtube.com");
        request.setCustomAlias("yt-integration");

        mockMvc.perform(
                post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode")
                        .value("yt-integration"));

        // Verify in DB
        assertTrue(urlMappingRepository
                .existsByShortCode("yt-integration"));
    }

    @Test
    @Order(7)
    @DisplayName("Should fail with duplicate custom alias")
    void shouldFailDuplicateAlias() throws Exception {

        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("https://www.github.com");
        request.setCustomAlias("yt-integration"); // already exists

        mockMvc.perform(
                post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Custom alias already exists: "
                                + "yt-integration"));
    }

    @Test
    @Order(8)
    @DisplayName("Should fail with blank URL")
    void shouldFailWithBlankUrl() throws Exception {

        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("");

        mockMvc.perform(
                post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ==================================================
    // REDIRECT TESTS
    // ==================================================

    @Test
    @Order(9)
    @DisplayName("Should redirect to original URL with 302")
    void shouldRedirectToOriginalUrl() throws Exception {

        mockMvc.perform(
                get("/r/" + createdShortCode))
                .andExpect(status().isFound()) // 302
                .andExpect(header().string("Location",
                        "https://www.google.com"));

        // Verify click analytics saved in DB
        assertTrue(clickAnalyticsRepository.count() > 0);
    }

    @Test
    @Order(10)
    @DisplayName("Should return 404 for unknown short code")
    void shouldReturn404ForUnknownCode() throws Exception {

        mockMvc.perform(get("/r/unknowncode999"))
                .andExpect(status().isNotFound());
    }

    // ==================================================
    // ANALYTICS TESTS
    // ==================================================

    @Test
    @Order(11)
    @DisplayName("Should return analytics for valid short code")
    void shouldReturnAnalytics() throws Exception {

        mockMvc.perform(
                get("/api/v1/analytics/" + createdShortCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode")
                        .value(createdShortCode))
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.google.com"))
                .andExpect(jsonPath("$.totalClicks")
                        .value(1)); // we clicked once in test 9
    }

    @Test
    @Order(12)
    @DisplayName("Should return paginated top URLs")
    void shouldReturnTopUrls() throws Exception {

        mockMvc.perform(
                get("/api/v1/analytics/top")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements")
                        .value(2)); // google + yt-integration
    }

    @Test
    @Order(13)
    @DisplayName("Should return 404 for analytics of unknown code")
    void shouldReturn404ForAnalyticsUnknownCode() throws Exception {

        mockMvc.perform(
                get("/api/v1/analytics/doesnotexist"))
                .andExpect(status().isNotFound());
    }

    // ==================================================
    // DELETE TESTS
    // ==================================================

    @Test
    @Order(14)
    @DisplayName("Should return 401 when deleting without token")
    void shouldReturn401WhenDeletingWithoutToken() throws Exception {

        mockMvc.perform(
                delete("/api/v1/urls/"
                        + createdShortCode))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(15)
    @DisplayName("Should delete URL successfully with valid token")
    void shouldDeleteUrlWithToken() throws Exception {

        mockMvc.perform(
                delete("/api/v1/urls/"
                        + createdShortCode)
                        .header("Authorization",
                                "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Short URL deleted successfully"))
                .andExpect(jsonPath("$.shortCode")
                        .value(createdShortCode));

        // Verify deleted from DB
        assertFalse(urlMappingRepository
                .existsByShortCode(createdShortCode));
    }

    @Test
    @Order(16)
    @DisplayName("Should return 404 when deleting already deleted URL")
    void shouldReturn404WhenDeletingAlreadyDeletedUrl()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/urls/"
                        + createdShortCode)
                        .header("Authorization",
                                "Bearer " + jwtToken))
                .andExpect(status().isNotFound());
    }

    // ==================================================
    // HEALTH CHECK TEST
    // ==================================================

    @Test
    @Order(17)
    @DisplayName("Should return health check message")
    void shouldReturnHealthCheck() throws Exception {

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "URL Shortener Service is Running!"));
    }
}