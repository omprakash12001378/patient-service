package com.hcs.patientService.client;

import com.hcs.patientService.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;
import java.util.UUID;

/**
 * Feign Client for UserService
 */
@FeignClient(name = "userservice", path = "/api/users")
public interface UserServiceClient {

    @GetMapping("/{userId}")
    ResponseEntity<Map<String, Object>> getUserById(@PathVariable("userId") UUID userId);

    @GetMapping("/username/{username}")
    ResponseEntity<Map<String, Object>> getUserByUsername(@PathVariable("username") String username);

    @PostMapping("/register")
    ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, Object> userRequest);
}

