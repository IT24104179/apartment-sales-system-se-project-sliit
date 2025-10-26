package com.SLIIT.apartment_sales_system.specification;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.payload.PropertySearchCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PropertySpecification {

    public Specification<Property> filterByCriteria(PropertySearchCriteria criteria) {
        return (Root<Property> root, CriteriaQuery<?> query, CriteriaBuilder builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Price Range Filter
            if (criteria.getMinPrice() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("price"), criteria.getMinPrice()));
            }
            if (criteria.getMaxPrice() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("price"), criteria.getMaxPrice()));
            }

            // 2. Bedrooms Filter (Exact Match)
            if (criteria.getBedrooms() != null) {
                predicates.add(builder.equal(root.get("bedrooms"), criteria.getBedrooms()));
            }

            // 3. Bathrooms Filter (At least this many)
            if (criteria.getBathrooms() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("bathrooms"), criteria.getBathrooms()));
            }

            // 4. Square Footage Filter (Minimum)
            if (criteria.getMinSquareFootage() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("squareFootage"), criteria.getMinSquareFootage()));
            }

            // 5. General Text Search (Search Title OR Address)
            if (criteria.getSearchText() != null && !criteria.getSearchText().isEmpty()) {
                String likePattern = "%" + criteria.getSearchText().toLowerCase() + "%";
                Predicate textPredicate = builder.or(
                        builder.like(builder.lower(root.get("title")), likePattern),
                        builder.like(builder.lower(root.get("locationAddress")), likePattern)
                );
                predicates.add(textPredicate);
            }

            // 6. Only show AVAILABLE properties (default for buyers)
            predicates.add(builder.equal(root.get("status"), com.SLIIT.apartment_sales_system.modal.PropertyStatus.AVAILABLE));

            // Combine all predicates with AND
            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
