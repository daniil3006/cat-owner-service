package org.daniil3006.ownerservice.mapper;

import org.daniil3006.commonlib.dto.OwnerCreateUpdateDto;
import org.daniil3006.ownerservice.entity.Owner;
import org.springframework.stereotype.Component;

@Component
public class OwnerCreateMapper implements Mapper<OwnerCreateUpdateDto, Owner> {
    @Override
    public Owner map(OwnerCreateUpdateDto object) {
        Owner owner = new Owner();
        owner.setName(object.getName());
        owner.setBirthday(object.getBirthDate());
        return owner;
    }
}
