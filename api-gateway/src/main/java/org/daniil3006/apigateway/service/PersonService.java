package org.daniil3006.apigateway.service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.daniil3006.apigateway.dto.RegisterDto;
import org.daniil3006.apigateway.entity.Person;
import org.daniil3006.apigateway.exception.PersonNotFoundException;
import org.daniil3006.apigateway.repository.PersonRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    public Person register(RegisterDto registerDto) {
        Person person = new Person();
        person.setUsername(registerDto.getUsername());
        person.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        person.setRoles("USER");
        return personRepository.save(person);
    }

    @Transactional
    public void deleteByOwnerId(Long id) {
        personRepository.deleteByOwnerId(id);
    }

    public void assignOwner(Long personId, Long ownerId) {
        Person person = personRepository.findById(personId)
                .orElseThrow(PersonNotFoundException::new);
        person.setOwnerId(ownerId);
        personRepository.save(person);
    }
}
