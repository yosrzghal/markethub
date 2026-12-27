package com.markethub.order.repository;

import com.markethub.order.domain.CustomerOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    @EntityGraph(attributePaths = "lines")
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<CustomerOrder> findWithLines(@Param("id") Long id);

    @EntityGraph(attributePaths = "lines")
    @Query("select distinct o from CustomerOrder o order by o.id")
    List<CustomerOrder> findAllWithLines();
}