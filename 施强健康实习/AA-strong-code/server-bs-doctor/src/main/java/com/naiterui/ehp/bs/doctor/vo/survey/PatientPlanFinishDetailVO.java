package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/29 上午11:30
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientPlanFinishDetailVO implements Serializable {
    private static final long serialVersionUID = -1599649994988932602L;

    /**
     * 计划名称
     */
    @ApiModelProperty(value = "计划名称")
    private String planName;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private String createdAt;
    /**
     * 计划发送次数详情
     */
    @ApiModelProperty(value = "计划发送次数详情")
    private List<PatientPlanNumberVO> planNumbers;
}
