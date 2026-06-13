package com.drstrong.health.message.ai;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/7/6
 */
@Data
public class AIResultRequest {

    private String question;

    private Long ucUserId;

    private String uui;

    private Integer style;

    private Boolean refresh;

    private Integer groupType;

    private Long ucDoctorId;

    private Long ucPatientId;

    private String groupId;

    private String modifyQuestion;
}
