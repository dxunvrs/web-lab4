package lab.service;

import lab.model.Point;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Component
public class Validator {
    private static final BigDecimal MIN_X =
            new BigDecimal("-5");

    private static final BigDecimal MAX_X =
            new BigDecimal("5");

    private static final BigDecimal MIN_Y =
            new BigDecimal("-3");

    private static final BigDecimal MAX_Y =
            new BigDecimal("5");

    private static final Set<BigDecimal> ALLOWED_R =
            Set.of(
                    BigDecimal.ONE,
                    new BigDecimal("1.5"),
                    new BigDecimal("2"),
                    new BigDecimal("2.5"),
                    new BigDecimal("3")
            );

    public List<Point> validate(String xString, String yString, List<String> rStrings) {
        if (xString == null || yString == null || rStrings == null || rStrings.isEmpty()) {
            throw new IllegalArgumentException("Должны быть переданы X, Y и хотя бы один R");
        }

        BigDecimal x = parse(xString, "X");
        BigDecimal y = parse(yString, "Y");

        if (x.compareTo(MIN_X) < 0 || x.compareTo(MAX_X) > 0) {
            throw new IllegalArgumentException("X должен принадлежать диапазону [-5; 5]");
        }

        if (y.compareTo(MIN_Y) <= 0 || y.compareTo(MAX_Y) >= 0) {
            throw new IllegalArgumentException("Y должен принадлежать интервалу (-3; 5)");
        }

        return rStrings.stream()
                .map(this::validateR)
                .distinct()
                .map(r -> new Point(x, y, r))
                .toList();
    }

    public BigDecimal validateR(String raw) {
        BigDecimal r = parse(raw, "R");

        boolean validR = ALLOWED_R.stream().anyMatch(value -> value.compareTo(r) == 0);

        if (!validR) {
            throw new IllegalArgumentException("Допустимые значения R: 1, 1.5, 2, 2.5, 3");
        }

        return r;
    }

    private BigDecimal parse(
            String raw,
            String name
    ) {
        if (raw == null || raw.length() > 64 || !raw.trim().matches("[+-]?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+)")) {
            throw new IllegalArgumentException(name + " должен быть действительным числом");
        }

        return new BigDecimal(raw.trim().replace(',', '.'));
    }
}
