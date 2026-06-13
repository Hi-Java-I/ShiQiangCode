package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MergeRecomListRequest extends PageRequestDTO {

    @ApiModelProperty("处方状态 0-未购买,1-已购买,2-已失效")
    private Integer recomStatus;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;


    /**
     *  就诊人搜索字段
     */
    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    @ApiModelProperty("就诊人IDs")
    private List<Long> patientProfileIds;

    @ApiModelProperty("列表类型 0我的处方 1续方提醒列表")
    private Integer listType;

    @ApiModelProperty("是否查询全部处方 包括未发送")
    private Boolean queryAll = Boolean.FALSE;

    @ApiModelProperty("来源 0我的处方 1续方购药")
    private Integer source;

}
