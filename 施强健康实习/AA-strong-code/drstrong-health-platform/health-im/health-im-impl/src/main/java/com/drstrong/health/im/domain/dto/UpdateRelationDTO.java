package com.drstrong.health.im.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @desc 消息模板
 *
 * @author xushaohua
 * @date 2021-8-24
 */
@Data
@Accessors(chain = true)
public class UpdateRelationDTO {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;
}
