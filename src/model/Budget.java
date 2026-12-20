package model;

import java.time.YearMonth;

public class Budget {

    private Category category;
    private double limit;
    private YearMonth period;
    

    public Budget(Category category, double limit, YearMonth period) {
        this.category = category;
        this.limit = limit;
        this.period = period;
    }

    public Category getCategory() {
        return category;
    }

    public double getLimit() {
        return limit;
    }

    public YearMonth getPeriod() {
        return period;
    }

    public void setLimit(double limit) {
        this.limit = limit;
    }
}
