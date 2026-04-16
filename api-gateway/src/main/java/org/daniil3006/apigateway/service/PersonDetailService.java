package org.daniil3006.apigateway.service;

import org.daniil3006.apigateway.entity.Person;
import org.daniil3006.apigateway.exception.PersonNotFoundException;
import org.daniil3006.apigateway.repository.PersonRepository;
import org.daniil3006.apigateway.security.PersonDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class PersonDetailService implements UserDetailsService {

    @Autowired
    private PersonRepository personRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Person owner = personRepository.findByUsername(username)
                .orElseThrow(PersonNotFoundException::new);
        return new PersonDetails(owner);
    }
}
