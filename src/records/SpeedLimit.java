package records;
import java.math.BigDecimal;

public record SpeedLimit(
    Road road,
    double startMeasure,
    double endMeasure,
    int maxKmPerHour
) {}
