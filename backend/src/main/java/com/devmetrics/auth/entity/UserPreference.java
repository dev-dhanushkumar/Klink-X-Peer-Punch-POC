package com.devmetrics.auth.entity;

import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preferences", indexes = {
    @Index(name = "idx_user_pref", columnList = "user_id, preference_key")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "preference_key", nullable = false, length = 100)
    private String preferenceKey;

    @Column(name = "preference_value", columnDefinition = "TEXT")
    private String preferenceValue;

    @Column(name = "preference_type", length = 50)
    private String preferenceType; // STRING, BOOLEAN, JSON, etc.
}
