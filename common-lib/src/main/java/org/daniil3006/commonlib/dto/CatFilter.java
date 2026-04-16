package org.daniil3006.commonlib.dto;

import org.daniil3006.commonlib.enums.Breeds;
import org.daniil3006.commonlib.enums.Colors;

public record CatFilter(String name,
                        Colors color,
                        Breeds breed) {
}
