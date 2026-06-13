package com.drstrong.health.assistant.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class SatisfactionEvaluationBO {

    /**
     * im消息id
     */
    @NotNull(message = "消息id不能为空")
    private Long msgId;

    /**
     * 满意度id
     */
    @NotNull(message = "满意度id不能为空")
    private Long id;

    /**
     * 评价结果
     */
    @NotNull(message = "评价结果不能为空")
    private Integer evaluateResult;

    /**
     * 患者用户中心id
     */
    @NotNull(message = "患者id不能为空")
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 私聊群id
     */
    @NotNull(message = "私聊群id不能为空")
    private String privateGroupId;

}
