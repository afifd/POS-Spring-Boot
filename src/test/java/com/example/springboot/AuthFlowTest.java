package com.example.springboot;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthController.class, LockedController.class, SimpleStorageController.class})
@Import({SecurityConfig.class, AuthService.class, GlobalExceptionHandler.class})
class AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppUserRepository userRepository;

    @MockitoBean
    private SimpleStorageService simpleStorageService;

    private final Map<String, AppUser> users = new ConcurrentHashMap<>();

    @BeforeEach
    void setUp() {
        users.clear();
        when(userRepository.existsByUsername(anyString())).thenAnswer(i -> users.containsKey(i.getArgument(0)));
        when(userRepository.findByUsername(anyString())).thenAnswer(i -> Optional.ofNullable(users.get(i.getArgument(0))));
        when(userRepository.save(any(AppUser.class))).thenAnswer(i -> {
            AppUser u = i.getArgument(0);
            users.put(u.getUsername(), u);
            return u;
        });
        when(simpleStorageService.getAllItems()).thenReturn(List.of(new SimpleStorage(1, "Apple", 5)));
        when(simpleStorageService.addAnItem("Apple", 5)).thenReturn(new SimpleStorage(1, "Apple", 5));
        when(simpleStorageService.getItemById(999))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Item 999 not found"));
    }

    @Test
    void jwtGuardsLockedAndStorage_andValidatesRequests() throws Exception {
        mockMvc.perform(get("/api/locked")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/storage")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/storage").header("Authorization", "Bearer bad-token"))
                .andExpect(status().isUnauthorized());

        String regBody = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(regBody, "$.token");

        mockMvc.perform(get("/api/locked").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("Auth success"));

        mockMvc.perform(get("/api/storage").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Items retrieved"))
                .andExpect(jsonPath("$.data[0].itemName").value("Apple"));

        mockMvc.perform(post("/api/storage")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\":\"\",\"count\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.itemName").value("itemName is required"))
                .andExpect(jsonPath("$.data.count").value("count must be >= 0"));

        mockMvc.perform(post("/api/storage")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\":\"Apple\",\"count\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Item created"))
                .andExpect(jsonPath("$.data.id").value(1));

        mockMvc.perform(patch("/api/storage/1")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"count\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.count").value("count must be >= 0"));

        mockMvc.perform(delete("/api/storage/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Item deleted"))
                .andExpect(jsonPath("$.data").doesNotExist());

        mockMvc.perform(get("/api/storage/999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Item 999 not found"));
    }
}
