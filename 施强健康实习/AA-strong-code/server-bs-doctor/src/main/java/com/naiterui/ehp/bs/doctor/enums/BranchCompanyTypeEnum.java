package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum BranchCompanyTypeEnum {

    //分公司类别， 0:大区 1:分公司  2:宣广处/办事处/营销处

    BIG_AREA(0,"宣广大区"),

    BRANCH_COMPANY(1,"分公司"),

    BRANCH_DEPARTMENT(2,"宣广处/办事处/营销处");

    private Integer code;
    private String value;
}
