package com.pointmobile.scanneraudit.entity.repository;

import com.pointmobile.scanneraudit.entity.TerminalLog;
import com.pointmobile.scanneraudit.rest.dto.TestGroupCountDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface TerminalLogRepository extends JpaRepository<TerminalLog, Long> {

    @Query(
            value = " SELECT t.test_id AS testId, COUNT(t) AS logCount\n" +
                    "            FROM terminal_log t\n" +
                    "            GROUP BY t.test_id ",
            countQuery = "SELECT COUNT(DISTINCT t.test_id) FROM terminal_log ",
            nativeQuery = true)

    Page<TestGroupCountDto> countGroupByTestId(Pageable pageable);

    Page<TerminalLog> findByTestId(String testId, Pageable pageable);
}
