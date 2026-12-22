package com.tdb.prasadam.repository;

import com.tdb.prasadam.dto.ItemCollection;
import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.PrasadamOrder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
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

    /** Quantity and amount per item for a temple's orders placed in [from, to), summed exactly in the database. */
    @Query("""
            select new com.tdb.prasadam.dto.ItemCollection(l.itemId, i.name, sum(l.quantity), sum(l.lineTotal))
            from OrderLine l join l.order o join PrasadamItem i on i.id = l.itemId
            where o.templeCode = :templeCode and o.status = :status
              and o.createdAt >= :from and o.createdAt < :to
            group by l.itemId, i.name
            order by l.itemId
            """)
    List<ItemCollection> collectionByItem(@Param("templeCode") String templeCode, @Param("status") OrderStatus status,
                                          @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select count(o) from PrasadamOrder o
            where o.templeCode = :templeCode and o.status = :status and o.createdAt >= :from and o.createdAt < :to
            """)
    long countOrders(@Param("templeCode") String templeCode, @Param("status") OrderStatus status,
                     @Param("from") Instant from, @Param("to") Instant to);
}
