package lab.service;

import lab.model.CheckResult;
import lab.model.Point;
import lab.model.PointForm;
import lab.storage.ResultStore;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PointService {
    private final Validator validator;
    private final Checker checker;
    private final ResultStore resultStore;

    public PointService(Validator validator, Checker checker, ResultStore resultStore) {
        this.validator = validator;
        this.checker = checker;
        this.resultStore = resultStore;
    }

    public void check(PointForm form) {
        List<Point> points = validator.validate(form.getX(), form.getY(), form.getR());

        for (Point point : points) {
            long start = System.nanoTime();

            boolean hit = checker.checkHit(point);

            double duration = (System.nanoTime() - start) / 1_000_000.0;

            resultStore.addResult(
                    new CheckResult(
                            point,
                            hit,
                            LocalDateTime.now(),
                            duration
                    )
            );
        }
    }

    public List<Boolean> recalculate(String r) {
        BigDecimal validatedR = validator.validateR(r);

        return resultStore.findAll()
                .stream()
                .map(result -> checker.checkHit(new Point(result.getPoint().getX(), result.getPoint().getY(), validatedR)))
                .toList();
    }
}
