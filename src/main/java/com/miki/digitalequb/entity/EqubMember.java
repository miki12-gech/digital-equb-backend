package com.miki.digitalequb.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "equb_members")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EqubMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    // የአባሉን ስም እና ስልክ ብቻ እንዲያሳይ፣ Passwordን እንዲተው
    @JsonIgnoreProperties({"password", "createdAt", "updatedAt", "role", "active"})
    private User user;

    @ManyToOne
    @JoinColumn(name = "equb_group_id", nullable = false)
    @JsonIgnore // ይህ ወሳኝ ነው! Loop እንዳይፈጠር የቡድኑን ዝርዝር እዚህ ጋር አያሳይም
    private EqubGroup equbGroup;

    private boolean hasWon = false;

    @CreationTimestamp
    private LocalDateTime joinedAt;
}