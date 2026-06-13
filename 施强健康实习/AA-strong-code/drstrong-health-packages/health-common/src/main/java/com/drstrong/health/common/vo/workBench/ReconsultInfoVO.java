package com.drstrong.health.common.vo.workBench;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.cure.CompleteReserveDetailResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 复诊信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconsultInfoVO {

    @ApiModelProperty("线上复诊数")
    private Integer onlineReconsultCnt;

    @ApiModelProperty("复诊且开方数")
    private Integer reconsultPreCnt;

    @ApiModelProperty("复诊无开方数")
    private Integer reconsultNoPreCnt;

    @ApiModelProperty("线下复诊数")
    private Integer offlineReconsultCnt;
    @ApiModelProperty("线下有后续复诊数")
    private Integer effectiveReconsultCnt;
    @ApiModelProperty("线下无后续复诊数")
    private Integer noFollowUpReconsultCnt;
    @ApiModelProperty("线上有后续复诊数")
    private Integer onlineEffectiveRevisit;
    @ApiModelProperty("线上无后续复诊数")
    private Integer onlineNoEffectiveRevisit;
    @ApiModelProperty("复诊医生列表")
    private PageResult<ReconsultDoctorVO> doctorDataList;
    @ApiModelProperty("复诊患者列表")
    private PageResult<ReconsultPatientInfoVO> patientDataList;
}