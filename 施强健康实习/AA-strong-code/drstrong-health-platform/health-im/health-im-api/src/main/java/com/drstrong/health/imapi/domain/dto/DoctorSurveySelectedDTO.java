package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @desc 患者选择量表请求类
 * @author liping
 * @date 2023-07-21
 */
@Data
@Accessors(chain = true)
public class DoctorSurveySelectedDTO {

    /**
     * 消息id
     */
    @NotNull(message = "消息id不能为空")
    private Long msgId;

    /**
     * 选择疾病名称
     */
    private String illnessName;

}
