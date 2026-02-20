package com.miki.digitalequb.repository;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.EqubRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface EqubRoundRepository extends JpaRepository<EqubRound, Long> {
    boolean existsByEqubGroupAndRoundNumber(EqubGroup equbGroup, Integer roundNumber);
    List<EqubRound> findByEqubGroupOrderByRoundNumberDesc(EqubGroup equbGroup);

    @Modifying
    @Transactional
    void deleteByEqubGroup(EqubGroup equbGroup);
}