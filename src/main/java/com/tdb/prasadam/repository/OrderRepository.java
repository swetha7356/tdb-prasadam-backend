package com.tdb.prasadam.repository;

import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.PrasadamOrder;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<PrasadamOrder, Long>,
        JpaSpecificationExecutor<PrasadamOrder> {

    /** Total quantity of an item on orders with the given status for one collection date. */
    @Query("""
            select coalesce(sum(l.quantity), 0) from OrderLine l join l.order o
            where l.itemId = :itemId and o.collectionDate = :collectionDate and o.status = :status
            """)
    long sumQuantity(@Param("itemId") Long itemId, @Param("collectionDate") LocalDate collectionDate,
                     @Param("status") OrderStatus status);
}
