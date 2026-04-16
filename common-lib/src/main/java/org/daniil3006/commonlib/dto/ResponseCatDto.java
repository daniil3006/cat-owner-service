package org.daniil3006.commonlib.dto;

import lombok.Value;
import org.daniil3006.commonlib.enums.Breeds;
import org.daniil3006.commonlib.enums.Colors;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

@Value
public class ResponseCatDto {
    Long id;
    String name;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDate birthDate;
    Colors color;
    Breeds breed;
    Long ownerId;
}
