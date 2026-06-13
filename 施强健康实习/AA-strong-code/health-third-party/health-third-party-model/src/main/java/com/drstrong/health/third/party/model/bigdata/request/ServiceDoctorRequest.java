package com.drstrong.health.third.party.model.bigdata.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu@cnstrong
 */
@Data
@Builder
public class ServiceDoctorRequest implements Serializable {

    private static final long serialVersionUID = -675935865273007542L;

    /**
     * 查询月份
     */
    @ApiModelProperty("查询月份")
    private String start_date;

    /**
     * 医生uc_id列表
     */
    @ApiModelProperty("医生uc_id列表")
    private List<Long> uc_doctor_id;

    /**
     * 医生id列表
     */
    @ApiModelProperty("医生id列表")
    private List<Long> doctor_id;
}
