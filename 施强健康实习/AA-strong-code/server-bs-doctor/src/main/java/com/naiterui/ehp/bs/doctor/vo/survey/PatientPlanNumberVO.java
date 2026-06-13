package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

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
 * @date 2020/6/29 上午11:33
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientPlanNumberVO implements Serializable {
    private static final long serialVersionUID = 8059824391925569294L;

    /**
     * 问卷名称
     */
    @ApiModelProperty(value = "问卷名称")
    private String surveyName;
    /**
     * 第(N)天
     */
    @ApiModelProperty(value = "第 ? 天执行")
    private Integer day;
    /**
     * 发送时间
     */
    @ApiModelProperty(value = "发送时间")
    private String sendTime;
    /**
     * 状态：0，未发送；1，已发送；2，已完成
     */
    @ApiModelProperty(value = "状态：0，未发送；1，已发送；2，已完成")
    private Integer status;

    /**
     * 计划类型：1:问诊结束，2:药品签收
     */
    @ApiModelProperty(value = "计划类型：1:问诊结束，2:药品签收")
    private Integer planType;
    /**
     * 跳转链接
     */
    @ApiModelProperty(value = "跳转链接")
    private String linkUrl;
}
