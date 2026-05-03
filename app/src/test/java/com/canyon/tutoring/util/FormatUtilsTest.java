package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class FormatUtilsTest {

    @Test
    public void formatMoney_positiveAmount_returnsDollarPrefixTwoDecimals() {
        assertThat(FormatUtils.formatMoney(12.5)).isEqualTo("$12.50");
    }

    @Test
    public void formatMoney_zero_returnsZeroWithTwoDecimals() {
        assertThat(FormatUtils.formatMoney(0)).isEqualTo("$0.00");
    }

    @Test
    public void formatDuration_lessThan60_returnsMinLabel() {
        assertThat(FormatUtils.formatDuration(45)).isEqualTo("45 min");
    }

    @Test
    public void formatDuration_exactly60_returnsOneHourLabel() {
        assertThat(FormatUtils.formatDuration(60)).isEqualTo("1 hr");
    }

    @Test
    public void formatDuration_90minutes_returnsOneHourThirtyMin() {
        assertThat(FormatUtils.formatDuration(90)).isEqualTo("1 hr 30 min");
    }

    @Test
    public void getGreeting_currentHour_returnsKnownGreetingValue() {
        String greeting = FormatUtils.getGreeting();
        assertThat(greeting).isAnyOf("Good morning", "Good afternoon", "Good evening");
    }
}
