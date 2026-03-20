package com.hanaro.common.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class BusinessDayUtils {

    private BusinessDayUtils() {
    }

    public static LocalDate nextBusinessDay(LocalDate date) {
        LocalDate result = date;

        while (isWeekend(result)) {
            result = result.plusDays(1);
        }

        return result;
    }

    public static LocalDate calculateMaturityDate(LocalDate startDate, int periodMonths) {
        return nextBusinessDay(startDate.plusMonths(periodMonths));
    }

    private static boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }
}
