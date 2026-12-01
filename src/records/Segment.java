package records;
import java.math.BigDecimal;

public record Segment(
    Road road,
    double startMeasure,
    double endMeasure,
    String streetClass,
    int numLanes,
    boolean oneWay
) {}
