package com.miki.digitalequb.repository;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.EqubMember;
import com.miki.digitalequb.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface EqubMemberRepository extends JpaRepository<EqubMember, Long> {
    boolean existsByUserAndEqubGroup(User user, EqubGroup equbGroup);
    long countByEqubGroup(EqubGroup equbGroup);
    List<EqubMember> findByEqubGroupAndHasWonFalse(EqubGroup equbGroup);
    List<EqubMember> findByUser(User user);
    List<EqubMember> findByEqubGroup(EqubGroup equbGroup);

    @Modifying
    @Transactional
    void deleteByEqubGroup(EqubGroup equbGroup);
}