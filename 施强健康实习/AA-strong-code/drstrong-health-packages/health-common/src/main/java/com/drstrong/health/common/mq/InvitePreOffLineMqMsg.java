package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2023/7/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvitePreOffLineMqMsg extends BaseMessage {

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     * 2024-07-10新增入参
     */
    private Long ucPatientId;

    /**
     * 私聊群ID
     */
    private String privateGroupId;

}