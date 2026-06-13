package com.drstrong.health.cure.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/14 10:24
 */
@Data
public class HospitalStatisticsDTO {
    private List<Long> hospitalList;
    private List<Long> departmentList;
    private List<Long> doctorIdList;
    private Date beginTime;
    private Date endTime;
    private Integer type;
}
