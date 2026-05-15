package org.example.lab620202132.repository;

import org.example.lab620202132.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    public User  findByUsername(String username);
}
