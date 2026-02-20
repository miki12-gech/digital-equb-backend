package com.miki.digitalequb.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "equb_rounds")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EqubRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equb_group_id", nullable = false)
    private EqubGroup equbGroup;

    @ManyToOne
    @JoinColumn(name = "winner_user_id", nullable = false)
    private User winner;

    @Column(nullable = false)
    private Integer roundNumber;

    @CreationTimestamp
    private LocalDateTime winDate;
}