package ua.viit.shield.assessment;

public interface MetricCalculator {
    String getCode();
    String getName();
    double getWeight();
    MetricResult calculate(Long systemId);
}
