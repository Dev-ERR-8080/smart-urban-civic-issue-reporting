package org.example.user_profile_service.repository;

import org.example.user_profile_service.model.Authority;
import org.example.user_profile_service.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthorityProfileRepository extends JpaRepository<Authority,Long> {
    List<Authority> findByWardId(String wardId);

    List<Authority> findByRole(Role role);

    List<Authority> findByRoleAndWardId(Role role, String wardId);

    List<Authority> findByEmailIn(List<String> emails);

    List<Authority> findByPhoneIn(List<String> phones);
}
