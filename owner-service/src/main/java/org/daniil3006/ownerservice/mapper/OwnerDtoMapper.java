package org.daniil3006.ownerservice.mapper;

import org.daniil3006.commonlib.dto.OwnerDto;
import org.daniil3006.ownerservice.entity.Owner;
import org.springframework.stereotype.Component;

@Component
public class OwnerDtoMapper implements Mapper<Owner, OwnerDto> {
    @Override
    public OwnerDto map(Owner object) {
        return new OwnerDto(object.getId(), object.getName(), object.getBirthday());
    }
}
