package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.MedicationDetailVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description QueryrecommendedList
 * @since 2024/8/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryrPrescriptionListReq implements Serializable {

    private Long ucDoctorId;

    private Long doctorId;

    private Integer agencyId;

    private List<Long> diagnosisIdList;

    private List<DiagnosisVO> diagnosisVOList;

    private List<String> prescriptionSnList;

    private Integer showCount;

    /**
     * 使用状态筛选
     */
    private Boolean useStateFlag = Boolean.TRUE;

    private Integer useStateCode;

    /**
     * 有效状态筛选
     */
    private Boolean efficientStatusFlag = Boolean.TRUE;

    private Integer efficientStatusValue;

    /**
     * 推荐方药品信息
     */
    private List<MedicationDetailVO> medicationDetailVOList;

    /**
     * 推荐方名称关键字
     */
    private String combinationPrescriptionNameKey;

    /**
     * 当前登录用户角色ID
     */
    private Integer currentRoleId;
}
