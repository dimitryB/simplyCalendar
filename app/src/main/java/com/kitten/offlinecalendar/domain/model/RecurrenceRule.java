package com.kitten.offlinecalendar.domain.model;

import java.util.ArrayList;
import java.util.List;

public class RecurrenceRule {
    public enum Frequency {
        DAILY,
        WEEKLY,
        MONTHLY,
        YEARLY
    }

    public enum EndCondition {
        NONE,
        UNTIL,
        COUNT
    }

    public Frequency frequency = Frequency.DAILY;
    public int interval = 1;
    public List<Integer> byWeekDays = new ArrayList<Integer>();
    public Integer byMonthDay;
    public Integer byMonth;
    public EndCondition endCondition = EndCondition.NONE;
    public Long untilUtcMillis;
    public Integer count;
}
