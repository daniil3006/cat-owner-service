package org.daniil3006.ownerservice.mapper;

@FunctionalInterface
public interface Mapper<F, T> {
    T map(F object);
}
