package org.daniil3006.apigateway.controller;

import lombok.RequiredArgsConstructor;
import org.daniil3006.apigateway.entity.Person;
import org.daniil3006.apigateway.repository.PersonRepository;
import org.daniil3006.commonlib.dto.*;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Optional;


@RestController
@RequestMapping("/cats")
@RequiredArgsConstructor
public class CatController {

    private final RabbitTemplate rabbitTemplate;
    private final PersonRepository personRepository;

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.getById", id);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping
    public ResponseEntity<?> findByFilter(
            @ModelAttribute CatFilter catFilter,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        CatFilterRequest catFilterRequest = new CatFilterRequest(catFilter, pageable.getPageNumber(), pageable.getPageSize());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.getByFilter", catFilterRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/owner/{id}")
    public ResponseEntity<?> findCatsByOwnerId(@PathVariable Long id) {
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.getByOwnerId", id);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }


    @GetMapping("/{id}/friends")
    public ResponseEntity<?> getFriends(@PathVariable Long id) {
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.getFriends", id);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/make-friends")
    public ResponseEntity<?> makeFriends(@RequestBody MakeFriendsDto dto, Principal principal) {
        Optional<Person> person = personRepository.findByUsername(principal.getName());
        AuthenticatedRequest<MakeFriendsDto> authenticatedRequest = new AuthenticatedRequest<>(dto, person.get().getOwnerId(), person.get().getRoles());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.makeFriends", authenticatedRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> create(@RequestBody RequestCatDto catDto, Principal principal) {
        Optional<Person> person = personRepository.findByUsername(principal.getName());
        AuthenticatedRequest<RequestCatDto> authenticatedRequest = new AuthenticatedRequest<>(catDto, person.get().getOwnerId(), person.get().getRoles());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.create", authenticatedRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody RequestCatDto catDto, Principal principal) {
        Optional<Person> person = personRepository.findByUsername(principal.getName());
        AuthenticatedRequest<RequestCatDto> authenticatedRequest = new AuthenticatedRequest<>(catDto, person.get().getOwnerId(), person.get().getRoles());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.update", authenticatedRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Principal principal) {
        Optional<Person> person = personRepository.findByUsername(principal.getName());
        AuthenticatedRequest<Long> authenticatedRequest = new AuthenticatedRequest<>(id, person.get().getOwnerId(), person.get().getRoles());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("cat.delete", authenticatedRequest);
        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error(HttpStatus.SERVICE_UNAVAILABLE, "Cat service unavailable"));
        }
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}