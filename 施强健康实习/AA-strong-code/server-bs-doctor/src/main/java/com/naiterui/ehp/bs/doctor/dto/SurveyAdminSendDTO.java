package com.naiterui.ehp.bs.doctor.dto;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.exception.BusinessException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

/**
 * 随访系统发送
 *
 * @author zws
 */
@Data
@Slf4j
public class SurveyAdminSendDTO {

    @ApiModelProperty("医生ucId")
    private Long doctorId;

    @ApiModelProperty("患者ucId")
    private Long patientId;

    @ApiModelProperty("群聊id")
    private Long groupId;

    @ApiModelProperty("问卷ID，批量发送量表使用")
    private List<Long> surveyIds;

    @ApiModelProperty("处方笺")
    private String serialNumber;

    @ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
    private Integer surveySource;

    @ApiModelProperty("子随访ID 即flow表ID")
    private Long fuPlanRelationId;

    private Long surveyId;

    /**
     * 参数校验
     */
    public void checkParam() {
        if (CharSequenceUtil.isEmpty(serialNumber) || Objects.isNull(doctorId) || Objects.isNull(patientId) || Objects.isNull(groupId)) {
            log.error("参数为空:{}", this);
            throw new BusinessException("参数为空");
        }
    }
}
