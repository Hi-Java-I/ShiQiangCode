package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2023/9/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SuggestJoinGroupMqMsg extends BaseMessage {

    /**
     * 处方id
     */
    private Long recomId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

}