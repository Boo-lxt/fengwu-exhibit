package com.fengwu.exhibit.repository;
import com.fengwu.exhibit.entity.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {}
