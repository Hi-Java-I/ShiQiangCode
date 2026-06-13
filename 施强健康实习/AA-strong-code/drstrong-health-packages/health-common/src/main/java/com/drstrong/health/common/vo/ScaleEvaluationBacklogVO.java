package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description ScaleEvaluationBacklogVO
 * @since 2025/8/6
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者工作台量表测评待办VO对象")
public class ScaleEvaluationBacklogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("量表记录id")
    private Long scaleRecordId;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("项目编码")
    private String projectCode;

    @ApiModelProperty("量表模版名称")
    private String scaleName;

    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("量表url")
    private String scaleUrl;

    @ApiModelProperty("量表来源")
    private String scaleSource;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date sendTime;
}
