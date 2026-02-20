package com.miki.digitalequb.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "equb_group_id", nullable = false)
    private EqubGroup equbGroup;

    @Column(nullable = false)
    private Integer roundNumber; // ለስንተኛው ዙር ነው የከፈለው?

    @Column(nullable = false)
    private Double amount;

    @CreationTimestamp
    private LocalDateTime paymentDate; // ስሙ እዚህ ጋር paymentDate ነው
}