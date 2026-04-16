package org.daniil3006.ownerservice.rabbit;

import lombok.RequiredArgsConstructor;
import org.daniil3006.commonlib.dto.ApiResponse;
import org.daniil3006.commonlib.dto.AuthenticatedRequest;
import org.daniil3006.commonlib.dto.OwnerCreateUpdateDto;
import org.daniil3006.commonlib.dto.OwnerDto;
import org.daniil3006.commonlib.exception.PersonNotOwnerException;
import org.daniil3006.ownerservice.exception.OwnerNotFoundException;
import org.daniil3006.ownerservice.service.OwnerService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OwnerListener {

    private final OwnerService ownerService;

    @RabbitListener(queues = "owner.create")
    @SendTo
    public ApiResponse<OwnerDto> createOwner(OwnerCreateUpdateDto ownerDto) {
        OwnerDto createdDto = ownerService.create(ownerDto);
        return ApiResponse.success(createdDto, HttpStatus.CREATED);
    }

    @RabbitListener(queues = "owner.getById")
    public ApiResponse<OwnerDto> getOwnerById(Long id) {
        try {
            OwnerDto ownerDto = ownerService.getById(id);
            return ApiResponse.success(ownerDto, HttpStatus.OK);
        } catch (OwnerNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Owner not found");
        }
    }


    @RabbitListener(queues = "owner.findAll")
    public ApiResponse<List<OwnerDto>> findAll() {
        List<OwnerDto> owners = ownerService.findAll();
        return ApiResponse.success(owners, HttpStatus.OK);
    }

    @RabbitListener(queues = "owner.update")
    public ApiResponse<OwnerDto> updateOwner(AuthenticatedRequest<OwnerCreateUpdateDto> authenticatedRequest) {
        try {
            OwnerDto updatedDto = ownerService.update(authenticatedRequest);
            return ApiResponse.success(updatedDto, HttpStatus.OK);
        } catch (OwnerNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Owner not found");
        } catch (PersonNotOwnerException ex) {
            return ApiResponse.error(HttpStatus.FORBIDDEN, "Person not owner");
        }
    }

    @RabbitListener(queues = "owner.delete")

    public ApiResponse<?> deleteOwner(AuthenticatedRequest<Long> authenticatedRequest) {
        try {
            ownerService.delete(authenticatedRequest);
            return ApiResponse.success(null, HttpStatus.OK);
        } catch (OwnerNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Owner not found");
        } catch (PersonNotOwnerException ex) {
            return ApiResponse.error(HttpStatus.FORBIDDEN, "Person not owner");
        }
    }
}
