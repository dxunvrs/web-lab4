package lab.model;

import java.util.ArrayList;
import java.util.List;

public class PointForm {
    private String x;
    private String y;
    private List<String> r = new ArrayList<>();

    public PointForm() {
    }

    public String getX() {
        return x;
    }

    public void setX(String x) {
        this.x = x;
    }

    public String getY() {
        return y;
    }

    public void setY(String y) {
        this.y = y;
    }

    public List<String> getR() {
        return r;
    }

    public void setR(List<String> r) {
        this.r = r;
    }

}
