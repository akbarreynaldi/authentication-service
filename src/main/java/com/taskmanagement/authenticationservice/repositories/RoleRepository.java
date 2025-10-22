package com.taskmanagement.authenticationservice.repositories;

import com.taskmanagement.authenticationservice.models.entity.MRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<MRoleEntity, Long> {
	Optional<MRoleEntity> findByRoleName(String roleName);
}
