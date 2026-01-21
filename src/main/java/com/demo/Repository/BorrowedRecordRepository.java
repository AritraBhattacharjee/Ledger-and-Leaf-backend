package com.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.Model.BorrowedRecord;

@Repository
public interface BorrowedRecordRepository extends JpaRepository<BorrowedRecord, Long> {

}
