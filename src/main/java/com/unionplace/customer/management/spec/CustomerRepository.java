package com.unionplace.customer.management.spec;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerNo(String customerNo);

    Optional<Customer> findByEmail(String email);

    List<Customer> findByStatus(CustomerStatus status);

    long countByStatus(CustomerStatus status);

    List<Customer> findByTier(CustomerTier tier);

    long countByTier(CustomerTier tier);
    List<Customer> findByBlockedTrue();

    @Query(value = "SELECT * FROM CUSTOMER WHERE NAME LIKE '%" + "${keyword}" + "%'",
           nativeQuery = true)
    List<Customer> searchByNameKeyword(@Param("keyword") String keyword);

    @Query(value = "SELECT * FROM CUSTOMER WHERE PHONE_NUMBER LIKE %:tail",
           nativeQuery = true)
    List<Customer> findByPhoneTail(@Param("tail") String tail);

    @Query("SELECT c FROM Customer c WHERE c.status = :status ORDER BY c.id DESC")
    List<Customer> findRecentByStatus(@Param("status") CustomerStatus status);

    @Query("SELECT c FROM Customer c " +
           "WHERE (:nameKeyword IS NULL OR c.name LIKE CONCAT(:nameKeyword, '%')) " +
           "  AND (:status IS NULL OR c.status = :status) " +
           "  AND (:birthDateFrom IS NULL OR c.birthDate >= :birthDateFrom) " +
           "  AND (:birthDateTo IS NULL OR c.birthDate <= :birthDateTo) " +
           "ORDER BY c.id DESC")
    List<Customer> searchByCriteria(
            @Param("nameKeyword") String nameKeyword,
            @Param("status") CustomerStatus status,
            @Param("birthDateFrom") java.time.LocalDate birthDateFrom,
            @Param("birthDateTo") java.time.LocalDate birthDateTo);
}
