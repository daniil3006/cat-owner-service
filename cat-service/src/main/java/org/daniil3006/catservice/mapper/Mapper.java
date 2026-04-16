package org.daniil3006.catservice.mapper;

@FunctionalInterface
public interface Mapper<F, T> {
    T map(F object);
}
