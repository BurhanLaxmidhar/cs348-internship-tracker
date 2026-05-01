package com.example.demo.repository;

import com.example.demo.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {

    // Used when status filter is applied (no company filter)
    List<Application> findByStatusAndDateAppliedBetween(
            String status, LocalDate start, LocalDate end
    );

    // Used when no status filter
    List<Application> findByDateAppliedBetween(
            LocalDate start, LocalDate end
    );

    // Used when company filter is applied
    List<Application> findByCompanyIdAndStatusAndDateAppliedBetween(
            int companyId, String status, LocalDate start, LocalDate end
    );

    List<Application> findByCompanyIdAndDateAppliedBetween(
            int companyId, LocalDate start, LocalDate end
    );
}
