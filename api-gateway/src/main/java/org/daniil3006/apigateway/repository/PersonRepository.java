package org.daniil3006.apigateway.repository;

import org.daniil3006.apigateway.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    Optional<Person> findByUsername(String username);

    void deleteByUsername(String username);

    void deleteByOwnerId(Long ownerId);
}
