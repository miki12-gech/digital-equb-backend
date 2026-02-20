package com.miki.digitalequb.repository;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.EqubStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EqubGroupRepository extends JpaRepository<EqubGroup, Long> {
    // ክፍት የሆኑ እቁቦችን ለማግኘት
    List<EqubGroup> findByStatus(EqubStatus status);

    // አዲስ፡ ለአድሚን ስታቲስቲክስ (በየአይነቱ ስንት እቁብ እንዳለ ለመቁጠር)
    long countByStatus(EqubStatus status);
}