package com.tdb.prasadam.repository;

import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.PrasadamOrder;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

/** Search filters for orders. Only filters the caller actually sends are added to the WHERE clause. */
public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<PrasadamOrder> search(String templeCode, LocalDate collectionDate,
                                                      OrderStatus status, String phone) {
        Specification<PrasadamOrder> spec = (root, query, cb) -> cb.equal(root.get("templeCode"), templeCode);
        if (collectionDate != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("collectionDate"), collectionDate));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (phone != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("phone"), phone));
        }
        return spec;
    }
}
