package org.daniil3006.apigateway.controller;

import lombok.RequiredArgsConstructor;
import org.daniil3006.apigateway.dto.RegisterDto;
import org.daniil3006.apigateway.entity.Person;
import org.daniil3006.apigateway.service.PersonService;
import org.daniil3006.commonlib.dto.ApiResponse;
import org.daniil3006.commonlib.dto.OwnerCreateUpdateDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/persons")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;
    private final RabbitTemplate rabbitTemplate;

    @PostMapping("/register")
    public void register(@RequestBody RegisterDto registerDto) {
        Person person = personService.register(registerDto);
        OwnerCreateUpdateDto ownerDto = new OwnerCreateUpdateDto(null, registerDto.getName(), registerDto.getBirthDate());
        ApiResponse<?> response = (ApiResponse<?>) rabbitTemplate.convertSendAndReceive("owner.create", ownerDto);

        Object data = response.getData();
        Map<String, Object> map = (Map<String, Object>) data;

        Long ownerId = ((Number) map.get("id")).longValue();

        personService.assignOwner(person.getId(), ownerId);
    }
}
