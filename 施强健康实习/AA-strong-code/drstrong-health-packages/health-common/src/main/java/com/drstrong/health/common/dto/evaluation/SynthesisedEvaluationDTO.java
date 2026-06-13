package com.drstrong.health.common.dto.evaluation;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.annotation.PostConstruct;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author zzw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SynthesisedEvaluationDTO implements Serializable {

    private static final long serialVersionUID = 2343023236345296437L;

    /**
     * 系统创建
     */
    public static final Integer SYSTEM_CREATE_TYPE = 0;

    /**
     * BD创建
     */
    public static final Integer BD_CREATE_TYPE = 1;

    /**
     * 健管BD创建
     */
    public static final Integer DA_CREATE_TYPE = 2;

    @ApiModelProperty(value = "医生ucId")
    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty(value = "操作人ucId")
    private Long operatorUcId;

    @ApiModelProperty(value = "分数")
    @NotNull(message = "分数不能为空")
    @Max(value = 100, message = "分数不能大于100")
    @Min(value = 0, message = "分数不能小于0")
    private Integer score;

    @ApiModelProperty(value = "0-系统创建 1-BD手动添加 2-健管手动添加")
    private Integer evaluationRecordType;

    @ApiModelProperty(value = "统计日期")
    private LocalDate statisticsDate;

    public void fillParam() {
        Integer role = UserUtil.getRole();
        Integer evaluationRecordType = SYSTEM_CREATE_TYPE;
        this.operatorUcId = UserUtil.getUserId();
        if (ObjectUtil.isNull(this.evaluationRecordType)) {
            if (AccountTypeEnum.isDoctorAssistant(role)) {
                evaluationRecordType = DA_CREATE_TYPE;
            } else if (AccountTypeEnum.isAssistant(role)) {
                evaluationRecordType = BD_CREATE_TYPE;
            }
        }
        this.evaluationRecordType = evaluationRecordType;
        this.statisticsDate = LocalDate.now();
    }
}
