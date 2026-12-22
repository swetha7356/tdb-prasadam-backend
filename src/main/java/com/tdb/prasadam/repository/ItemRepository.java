package com.tdb.prasadam.repository;

import com.tdb.prasadam.entity.PrasadamItem;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<PrasadamItem, Long> {

    List<PrasadamItem> findByTempleCodeOrderByIdAsc(String templeCode);

    /**
     * Loads the items with a database row lock (SELECT ... FOR UPDATE) held until the transaction ends, so two
     * orders for the same item check the daily limit one after the other, even across app instances.
     * Rows are locked in id order so two orders with the same items cannot deadlock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from PrasadamItem i where i.id in :ids order by i.id")
    List<PrasadamItem> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);
}
