package com.example.practice3.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void 인증없이_보호된_경로에_접근하면_거부() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/hello"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }

    @Test
    void api_auth_경로는_인증없이_Security를_통과() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/anything"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void BCrypt_암호화와_비교() {
        String raw = "1234";
        String encoded = passwordEncoder.encode(raw);
        System.out.println("ENCODED = " + encoded);

        assertNotEquals(raw,encoded);
        assertTrue(passwordEncoder.matches(raw, encoded));
        assertFalse(passwordEncoder.matches("wrong", encoded));
        assertNotEquals(encoded, passwordEncoder.encode(raw));
    }
}///