package com.hanaro.common.util;

import java.time.LocalDate;

public final class ProductScheduleUtils {

    private ProductScheduleUtils() {
    }

    public static LocalDate calculateSubscriptionStartDate() {
        return BusinessDayUtils.nextBusinessDay(LocalDate.now());
    }

    public static LocalDate calculateSubscriptionMaturityDate(Integer periodMonths) {
        return BusinessDayUtils.calculateMaturityDate(calculateSubscriptionStartDate(), periodMonths);
    }
}
