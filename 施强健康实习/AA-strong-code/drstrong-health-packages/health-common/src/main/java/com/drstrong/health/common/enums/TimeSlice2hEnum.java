package com.drstrong.health.common.enums;

/**
 * @author liping
 * @since 2023/3/23
 */
public enum TimeSlice2hEnum {

    ZERO_TO_TWO_CLOCK(0, "00:00:00"),

    TWO_TO_FOUR_CLOCK(2, "02:00:00"),

    FOUR_TO_SIX_CLOCK(4, "04:00:00"),

    SIX_TO_EIGHT_CLOCK(6, "06:00:00"),

    EIGHT_TO_TEN_CLOCK(8, "08:00:00"),

    TEN_TO_TWELVE_CLOCK(10, "10:00:00"),

    TWELVE_TO_FOURTEEN_CLOCK(12, "12:00:00"),

    FOURTEEN_TO_SIXTEEN_CLOCK(14, "14:00:00"),

    SIXTEEN_TO_EIGHTEEN_CLOCK(16, "16:00:00"),

    SIXTEEN_TO_TWENTY_CLOCK(18, "18:00:00"),

    TWENTY_TO_TWENTYTWO_CLOCK(20, "20:00:00"),

    TWENTYTWO_TO_TWENTYFOUR_CLOCK(22, "22:00:00");

    private final Integer value;

    private final String timeClock;

    TimeSlice2hEnum(Integer value, String timeSlot) {
        this.value = value;
        this.timeClock = timeSlot;
    }

    public Integer getValue() {
        return value;
    }

    public String getTimeClock() {
        return timeClock;
    }

}
