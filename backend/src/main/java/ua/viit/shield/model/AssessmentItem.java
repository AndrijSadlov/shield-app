package ua.viit.shield.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "assessment_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @Column(name = "metric_code", nullable = false, length = 8)
    private String metricCode;

    @Column(name = "metric_name", nullable = false, length = 128)
    private String metricName;

    @Column(name = "raw_value", nullable = false)
    private double rawValue;

    @Column(nullable = false)
    private double weight;

    @Column(nullable = false)
    private double score;

    @Column(columnDefinition = "TEXT")
    private String details;
}
