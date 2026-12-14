package com.restaurant.repository;

import com.restaurant.entity.BillRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillRecordRepository extends JpaRepository<BillRecord, Long> {
    List<BillRecord> findAllByOrderByBilledAtDesc();
}
