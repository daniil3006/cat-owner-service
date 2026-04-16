package org.daniil3006.commonlib.dto;

import lombok.Value;
import org.daniil3006.commonlib.enums.Breeds;
import org.daniil3006.commonlib.enums.Colors;

import java.time.LocalDate;

@Value
public class RequestCatDto {
    Long id;
    String name;
    LocalDate birthDate;
    Colors color;
    Breeds breed;
}
