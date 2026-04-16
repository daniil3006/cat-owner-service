package org.daniil3006.catservice.mapper;

import org.daniil3006.catservice.entity.Cat;
import org.daniil3006.commonlib.dto.ResponseCatDto;
import org.springframework.stereotype.Component;

@Component
public class CatDtoMapper implements Mapper<Cat, ResponseCatDto> {
    @Override
    public ResponseCatDto map(Cat object) {
        return new ResponseCatDto(
                object.getId(),
                object.getName(),
                object.getBirthday(),
                object.getColor(),
                object.getBreed(),
                object.getOwnerId()
        );
    }
}
