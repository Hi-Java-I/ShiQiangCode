package com.drstrong.health.cure.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description DoctorCureRecordQueryReq
 * @since 2025/9/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctorCureRecordQueryReq {

    @ApiModelProperty("自定义开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("自定义结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty("搜索关键字")
    private String searchKey;

    /**
     *  就诊人搜索字段
     */
    @ApiModelProperty("就诊人搜索关键字")
    private String patientProfileSearchKey;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生id")
    private Long doctorUcId;

    @ApiModelProperty("1-已接诊,2-未接诊")
    private Integer status;

    @ApiModelProperty("就诊人IDs")
    private List<Long> patientProfileIds;
}
