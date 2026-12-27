package com.example.AIOpen.Krikbuzz.auth.dto;

import com.example.AIOpen.Krikbuzz.auth.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
}