package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 患者详情随访相关发送记录
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/29 上午11:25
 * @since 1.0.0
 */
@Data
public class PatientSurveyInfoVO implements Serializable {
    private static final long serialVersionUID = 6562210136783784900L;


    /**
     * 记录ID
     */
    @ApiModelProperty(value = "记录ID")
    private Long id;
    /**
     * 填写时间
     */
    @ApiModelProperty(value = "问卷填写时间")
    private String writeAt;
    /**
     * 发送时间
     */
    @ApiModelProperty(value = "问卷发送时间")
    private String sendAt;
    /**
     * 名称
     */
    @ApiModelProperty(value = "计划/量表 名称")
    private String name;
    /**
     * 发送次数
     */
    @ApiModelProperty(value = "发送次数")
    private String sendNumber;
    /**
     * 填写完成次数
     */
    @ApiModelProperty(value = "完成次数")
    private String writeNumber;
    /**
     * 类型:1,计划;2,问卷
     */
    @ApiModelProperty(value = "类型:1,计划;2,问卷;3,新的随访量表")
    private Integer type;

    /**
     * 会话ID
     */
    @ApiModelProperty(value = "会话ID")
    private Long sessionId;

    /**
     * 问卷量表跳转链接
     */
    @ApiModelProperty(value = "会话ID")
    private String linkUrl;

    /**
     * 计划ID
     */
    @ApiModelProperty(value = "计划ID")
    private Long planId;
}
