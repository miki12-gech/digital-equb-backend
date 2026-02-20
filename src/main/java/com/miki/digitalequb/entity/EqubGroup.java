package com.miki.digitalequb.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "equb_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EqubGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Double amountPerRound;

    @Column(nullable = false)
    private Integer maxMembers;

    @Enumerated(EnumType.STRING)
    private EqubType equbType;

    @Enumerated(EnumType.STRING)
    private EqubStatus status = EqubStatus.PENDING;

    private LocalDate startDate;

    @Column(nullable = false)
    private Integer currentRound = 0;

    @ManyToOne
    @JoinColumn(name = "created_by_user_id")
    @JsonIgnoreProperties({"password", "createdAt", "updatedAt", "role", "active"})
    private User createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // አዲስ፡ እጣው ለመጨረሻ ጊዜ የወጣበትን ቀን ለመመዝገብ (ለ Scheduling ይጠቅማል)
    private LocalDateTime lastDrawDate;
}