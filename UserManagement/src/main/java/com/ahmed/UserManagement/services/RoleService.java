package com.ahmed.UserManagement.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import com.ahmed.UserManagement.entities.Role;
import com.ahmed.UserManagement.dto.RoleResponseDto;
import com.ahmed.UserManagement.repositories.roleRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RoleService {

    private final roleRepository roleRepository;

    public RoleService(roleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<RoleResponseDto> getAllRoles() {
        return this.roleRepository.findAll().stream()
                .map(this::toRepsoneDto)
                .collect(Collectors.toList());
    }

    private RoleResponseDto toRepsoneDto(Role role) {
        return new RoleResponseDto(
                role.getId(),
                role.getName());
    }
}