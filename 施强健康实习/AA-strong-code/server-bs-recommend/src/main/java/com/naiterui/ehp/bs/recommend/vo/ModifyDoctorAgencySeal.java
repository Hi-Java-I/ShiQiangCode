package com.naiterui.ehp.bs.recommend.vo;

import lombok.Data;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/5
 * @Description:
 */
@Data
public class ModifyDoctorAgencySeal {
    private List<Long> doctorIdList;
    private Integer agencyId;
}