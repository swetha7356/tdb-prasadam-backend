package com.tdb.prasadam.repository;

import com.tdb.prasadam.entity.PrasadamItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<PrasadamItem, Long> {

    List<PrasadamItem> findByTempleCodeOrderByIdAsc(String templeCode);
}
