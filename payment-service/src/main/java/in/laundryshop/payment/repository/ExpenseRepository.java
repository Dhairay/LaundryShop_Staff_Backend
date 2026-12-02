package in.laundryshop.payment.repository;

import in.laundryshop.payment.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExpenseRepository extends JpaRepository<ExpenseEntity, UUID> {
    List<ExpenseEntity> findAllByOrderByExpenseDateDesc();

    List<ExpenseEntity> findByBranchIdOrderByExpenseDateDesc(String branchId);

    @Query("SELECT e FROM ExpenseEntity e WHERE (:branchId IS NULL OR :branchId = 'ALL' OR e.branchId = :branchId) " +
           "AND (:category IS NULL OR :category = 'ALL' OR e.category = :category) " +
           "AND (:startDate IS NULL OR e.expenseDate >= :startDate) " +
           "AND (:endDate IS NULL OR e.expenseDate <= :endDate) " +
           "ORDER BY e.expenseDate DESC")
    List<ExpenseEntity> searchExpenses(
            @Param("branchId") String branchId,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
