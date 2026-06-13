package com.drstrong.health.imapi.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author liping
 * @since 2022/9/16
 */
@Data
@Accessors(chain = true)
public class UpdateEvaluationVO {

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 群组ID
     */
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群
     */
    private Integer groupType;

    /**
     * 是否私聊群
     */
    private boolean privateGroupFlag;

}
