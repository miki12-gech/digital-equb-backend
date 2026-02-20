package com.miki.digitalequb.repository;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.Payment;
import com.miki.digitalequb.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    boolean existsByUserAndEqubGroupAndRoundNumber(User user, EqubGroup equbGroup, Integer roundNumber);
    long countByEqubGroupAndRoundNumber(EqubGroup equbGroup, Integer roundNumber);
    List<Payment> findByUserOrderByPaymentDateDesc(User user);

    @Query("SELECT SUM(p.amount) FROM Payment p")
    Double sumAllPayments();

    // አዲስ፡ እቁቡ ሲጠፋ ክፍያዎቹን ለማጥፋት
    @Modifying
    @Transactional
    void deleteByEqubGroup(EqubGroup equbGroup);
}