package org.daniil3006.catservice.repository;

import jakarta.persistence.criteria.Predicate;
import org.daniil3006.catservice.entity.Cat;
import org.daniil3006.commonlib.dto.CatFilter;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;

public class CatSpecification {
    public static Specification<Cat> filter(CatFilter catFilter) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<>();

            if (catFilter.name() != null && !catFilter.name().isBlank()) {
                predicates.add(cb.equal(root.get("name"), catFilter.name()));
            }
            if (catFilter.color() != null) {
                predicates.add(cb.equal(root.get("color"), catFilter.color()));
            }
            if (catFilter.breed() != null) {
                predicates.add(cb.equal(root.get("breed"), catFilter.breed()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
