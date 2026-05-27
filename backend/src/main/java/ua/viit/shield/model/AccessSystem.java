package ua.viit.shield.model;

import jakarta.persistence.*;
import lombok.*;
import ua.viit.shield.model.enums.AccessModelType;

import java.time.LocalDateTime;

@Entity
@Table(name = "access_systems")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessSystem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 256)
    private String name;

    @Column(length = 1024)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "model_type", nullable = false, length = 16)
    private AccessModelType modelType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        var now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
