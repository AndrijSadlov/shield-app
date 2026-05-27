package ua.viit.shield.model;

import jakarta.persistence.*;
import lombok.*;
import ua.viit.shield.model.enums.PermissionAction;

@Entity
@Table(name = "sod_conflicts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SodConflict {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "system_id", nullable = false)
    private AccessSystem system;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_a", nullable = false, length = 16)
    private PermissionAction actionA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_a_id", nullable = false)
    private Resource resourceA;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_b", nullable = false, length = 16)
    private PermissionAction actionB;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_b_id", nullable = false)
    private Resource resourceB;

    @Column(length = 512)
    private String description;
}
