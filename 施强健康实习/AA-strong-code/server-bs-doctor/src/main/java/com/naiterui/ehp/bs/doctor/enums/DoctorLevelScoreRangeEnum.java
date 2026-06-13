package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum DoctorLevelScoreRangeEnum {
    A_PLUS_PLUS("A++", 97, 100),
    A_PLUS("A+", 94, 97),
    A("A", 91, 94),
    A_MINUS("A-", 88, 91),
    A_MINUS_MINUS("A--", 85, 88),
    B_PLUS_PLUS("B++", 82, 85),
    B_PLUS("B+", 79, 82),
    B("B", 76, 79),
    B_MINUS("B-", 73, 76),
    B_MINUS_MINUS("B--", 70, 73),
    C_PLUS_PLUS("C++", 67, 70),
    C_PLUS("C+", 64, 67),
    C("C", 61, 64),
    C_MINUS("C-", 58, 61),
    C_MINUS_MINUS("C--", 55, 58),
    D("D", 52, 55);

    private String levleName;
    private int minScore;
    private int maxScore;

    public static DoctorLevelScoreRangeEnum getRangeByLevel(String levleName) {
        return Arrays.stream(values())
                .filter(grade -> grade.levleName.equals(levleName))
                .findFirst()
                .orElse(null);
    }
}
