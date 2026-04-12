package com.bank.demo.service;

import com.bank.demo.config.TestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfig.class)
public class UserServiceImplTest {

    @Autowired
    private UserService userService;

    @Test
    public void getCurrentUser_shouldReturnUserFromDb() {
        Map<String, Object> result = userService.getCurrentUser();

        assertNotNull(result);
        assertEquals("A123456789", result.get("user_id"));
        assertEquals("王大明", result.get("user_name"));
        assertEquals("test@email.com", result.get("email"));
    }
}