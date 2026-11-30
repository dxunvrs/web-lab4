package lab.service;

import jakarta.servlet.http.HttpSession;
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

    public void check(PointForm form, HttpSession session) {
        long start = System.nanoTime();
        Point point = validator.validate(form.getX(), form.getY(), form.getR());
        boolean hit = checker.checkHit(point);
        double duration = (System.nanoTime() - start) / 1_000_000.0;

        resultStore.addResult(session, new CheckResult(
                point,
                hit,
                LocalDateTime.now(),
                duration
        ));
    }

    public List<Boolean> recalculate(String r, HttpSession session) {
        BigDecimal validatedR = validator.validateR(r);

        return resultStore.findAll(session)
                .stream()
                .map(result -> checker.checkHit(new Point(result.getPoint().getX(), result.getPoint().getY(), validatedR)))
                .toList();
    }
}
