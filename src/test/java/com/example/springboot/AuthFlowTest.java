package com.example.springboot;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, LockedController.class, SimpleStorageController.class})
@Import({SecurityConfig.class, AuthService.class})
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
        when(simpleStorageService.getAllItems()).thenReturn(List.of());
    }

    @Test
    void lockedEndpointRequiresValidJwt_andExistingStorageStaysPublic() throws Exception {
        mockMvc.perform(get("/api/storage"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/locked"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/locked").header("Authorization", "Bearer not-a-real-jwt"))
                .andExpect(status().isUnauthorized());

        String regBody = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"afif\",\"password\":\"password\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String regToken = JsonPath.read(regBody, "$.token");

        mockMvc.perform(get("/api/locked").header("Authorization", "Bearer " + regToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Auth success"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"afif\",\"password\":\"bukanpassword\"}"))
                .andExpect(status().isUnauthorized());

        String loginBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"afif\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String loginToken = JsonPath.read(loginBody, "$.token");

        mockMvc.perform(get("/api/locked").header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Auth success"));
    }
}
