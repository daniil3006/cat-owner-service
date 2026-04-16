package org.daniil3006.catservice.mapper;

import lombok.RequiredArgsConstructor;
import org.daniil3006.catservice.entity.Cat;
import org.daniil3006.commonlib.dto.RequestCatDto;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CatCreateMapper implements Mapper<RequestCatDto, Cat> {

    public Cat map(RequestCatDto object) {
        Cat cat = new Cat();
        cat.setName(object.getName());
        cat.setBirthday(object.getBirthDate());
        cat.setColor(object.getColor());
        cat.setBreed(object.getBreed());
        return cat;
    }
}
