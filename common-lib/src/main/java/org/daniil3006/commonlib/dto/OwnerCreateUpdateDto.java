package org.daniil3006.commonlib.dto;

import lombok.Value;

import java.time.LocalDate;

@Value
public class OwnerCreateUpdateDto {
    Long id;
    String name;
    LocalDate birthDate;
}
