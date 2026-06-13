package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DoctorPrescriptionRecordReq
 * @since 2025/9/3
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生端处方记录请求参数")
public class DoctorPrescriptionRecordReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("1-今日,2-昨日,3-本周,4-上周,5-本月,6-上月")
    private Integer dateType;

    @ApiModelProperty("0-全部,1-已购买,2-已售后,3-未购买,4-已失效,5-已作废")
    private Integer status;

    @ApiModelProperty("自定义开始时间")
    private String startTime;

    @ApiModelProperty("自定义结束时间")
    private String endTime;

    @ApiModelProperty("搜索关键字")
    private String searchKey;

    @ApiModelProperty("处方类型 0全部 1智能处方 2其他处方")
    private Integer prescriptionType;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;
}
