package com.drstrong.health.assistant.model.request.ai.chatSummary;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AiWorkOrderCreateReq
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 11:44
 */
@Data
public class AiChatSummeryCreateReq implements Serializable {
    private static final long serialVersionUID = 202510161400523523L;
    private String chatSummaryContent;
    private String finalPrivateGroupId;
    private Long ucPatientId;
    private Long ucDoctorId;
}
