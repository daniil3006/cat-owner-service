package org.daniil3006.catservice.rabbit;

import lombok.RequiredArgsConstructor;
import org.daniil3006.catservice.exception.CatNotFoundException;
import org.daniil3006.catservice.exception.CatsAlreadyFriendsException;
import org.daniil3006.catservice.service.CatService;
import org.daniil3006.commonlib.dto.*;
import org.daniil3006.commonlib.exception.PersonNotOwnerException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CatListener {

    private final CatService catService;

    @RabbitListener(queues = "cat.create")
    public ApiResponse<ResponseCatDto> createCat(AuthenticatedRequest<RequestCatDto> catDto) {
        ResponseCatDto createdCat = catService.create(catDto);
        return ApiResponse.success(createdCat, HttpStatus.OK);
    }

    @RabbitListener(queues = "cat.getById")
    public ApiResponse<ResponseCatDto> getCatById(Long id) {
        try {
            ResponseCatDto catDto = catService.findById(id);
            return ApiResponse.success(catDto, HttpStatus.OK);
        } catch (CatNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Cat not found");
        }
    }

    @RabbitListener(queues = "cat.update")
    public ApiResponse<ResponseCatDto> updateCat(AuthenticatedRequest<RequestCatDto> catDto) {
        try {
            ResponseCatDto updatedCat = catService.update(catDto);
            return ApiResponse.success(updatedCat, HttpStatus.OK);
        } catch (CatNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Cat not found");
        } catch (PersonNotOwnerException ex) {
            return ApiResponse.error(HttpStatus.FORBIDDEN, "Person not owner");
        }
    }

    @RabbitListener(queues = "cat.delete")
    public ApiResponse<?> deleteCat(AuthenticatedRequest<Long> authenticatedRequest) {
        try {
            catService.delete(authenticatedRequest);
            return ApiResponse.success(null, HttpStatus.OK);
        } catch (CatNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Cat not found");
        } catch (PersonNotOwnerException ex) {
            return ApiResponse.error(HttpStatus.FORBIDDEN, "Person not owner");
        }
    }

    @RabbitListener(queues = "cat.getFriends")
    public ApiResponse<List<ResponseCatDto>> getFriends(Long id) {
        List<ResponseCatDto> friends = catService.getFriends(id);
        return ApiResponse.success(friends, HttpStatus.OK);
    }

    @RabbitListener(queues = "cat.makeFriends")
    public ApiResponse<?> makeCatsFriend(AuthenticatedRequest<MakeFriendsDto> dto) {
        try {
            catService.makeFriends(dto);
            return ApiResponse.success(null, HttpStatus.OK);
        } catch (CatNotFoundException ex) {
            return ApiResponse.error(HttpStatus.NOT_FOUND, "Cat not found");
        } catch (CatsAlreadyFriendsException ex) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, "Cats already friends");
        } catch (PersonNotOwnerException ex) {
            return ApiResponse.error(HttpStatus.FORBIDDEN, "Person not owner");
        }
    }

    @RabbitListener(queues = "cat.getByFilter")
    public ApiResponse<PageDto<ResponseCatDto>> getByFilter(CatFilterRequest catFilterRequest) {
        CatFilter catFilter = catFilterRequest.getCatFilter();
        Pageable pageable = PageRequest.of(catFilterRequest.getPage(), catFilterRequest.getSize());

        Page<ResponseCatDto> page = catService.findAllByFilter(catFilter, pageable);
        PageDto pageDto = new PageDto(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements());

        return ApiResponse.success(pageDto, HttpStatus.OK);
    }

    @RabbitListener(queues = "cat.getByOwnerId")
    public ApiResponse<List<ResponseCatDto>> getByOwnerId(Long id) {
        List<ResponseCatDto> cats = catService.findCatsByOwnerId(id);
        return ApiResponse.success(cats, HttpStatus.OK);
    }
}
