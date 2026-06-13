package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description MedicalGuideAIReplayVO
 * @since 2024/11/27
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("导诊群AI回复VO对象")
public class MedicalGuideAIReplayVO implements Serializable {

    public static final String HAS_GUIDE_RESULT = "无";

    private Boolean success;

    private String code;

    private String message;

    private MedicalGuideResponse data;

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MedicalGuideResponse implements Serializable {

        @ApiModelProperty("AI会话ID")
        private String conversation_id;

        @ApiModelProperty("回复内容")
        private FollowUpQuestionContent follow_up_question_content;

        @ApiModelProperty("导诊结果")
        private MedicalGuideResult result;
    }

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FollowUpQuestionContent implements Serializable {

        @ApiModelProperty("回复内容")
        private String question;

        @ApiModelProperty("问答选项")
        private String options;

        @ApiModelProperty("问题类型:1-问答,2-选择")
        private Integer question_type;
    }

    @Data
    public static class MedicalGuideResult implements Serializable {

        @ApiModelProperty("现居住地")
        private String address;

        @ApiModelProperty("现居住地ID(p_city)")
        private Long address_id;

        @ApiModelProperty("现病史")
        private String current_medical_history;

        @ApiModelProperty("既往史")
        private String antecedent_history;

        @ApiModelProperty("过敏史")
        private String allergy_history;

        @ApiModelProperty("就诊情况")
        private String medical_history;

        @ApiModelProperty("意向就诊医院")
        private String intention_medical_hospital;

        @ApiModelProperty("意向就诊科室")
        private String intention_medical_department;

        @ApiModelProperty("意向就诊医生")
        private String intention_medical_doctor;

        @ApiModelProperty("所需药品")
        private String required_drugs;

        @ApiModelProperty("睡眠质量")
        private String sleep_quality;

        @ApiModelProperty("大便情况")
        private String stool_condition;

        @ApiModelProperty("推荐就诊科室")
        private String recommend_department;

        @ApiModelProperty("推荐就诊科室ID(dr_department)")
        private Long department_id;
    }

}
