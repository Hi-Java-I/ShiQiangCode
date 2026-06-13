package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录导医导诊消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginMedicalGuideMqMsg extends BaseMessage {


    private Long ucPatientId;


}
