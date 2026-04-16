package org.daniil3006.commonlib.dto;

import lombok.Value;

@Value
public class CatFilterRequest {
    CatFilter catFilter;
    int page;
    int size;
}
