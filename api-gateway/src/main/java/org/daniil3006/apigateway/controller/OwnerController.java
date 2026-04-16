package org.daniil3006.apigateway.controller;

import lombok.RequiredArgsConstructor;
import org.daniil3006.apigateway.entity.Person;
import org.daniil3006.apigateway.repository.PersonRepository;
import org.daniil3006.apigateway.service.PersonService;
import org.daniil3006.commonlib.dto.ApiResponse;
import org.daniil3006.commonlib.dto.AuthenticatedRequest;
import org.daniil3006.commonlib.dto.OwnerCreateUpdateDto;
import org.daniil3006.commonlib.dto.OwnerDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Optional;

@RestController
@RequestMapping("/owners")
@RequiredArgsConstructor
public class OwnerController {

    private final RabbitTemplate rabbitTemplate;
    private final PersonRepository personRepository;
    private final PersonService personService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        ApiResponse<OwnerDto> response = (ApiResponse<OwnerDto>) rabbitTemplate.convertSendAndReceive("owner.getById", id);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Owner service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping
    public ResponseEntity<?> findAll() {
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("owner.findAll", "");
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Owner service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> create(@RequestBody OwnerCreateUpdateDto ownerDto) {
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("owner.create", ownerDto);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Owner service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody OwnerCreateUpdateDto ownerDto, Principal principal) {
        Optional<Person> person = personRepository.findByUsername(principal.getName());
        AuthenticatedRequest<OwnerCreateUpdateDto> authenticatedRequest = new AuthenticatedRequest<>(ownerDto, person.get().getOwnerId(), person.get().getRoles());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("owner.update", authenticatedRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Owner service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Principal principal) {
        Optional<Person> person = personRepository.findByUsername(principal.getName());
        AuthenticatedRequest<Long> authenticatedRequest = new AuthenticatedRequest<>(id, person.get().getOwnerId(), person.get().getRoles());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("owner.delete", authenticatedRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Owner service unavailable"));
        }
        if (response.isSuccess()) {
            personService.deleteByOwnerId(id);
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
