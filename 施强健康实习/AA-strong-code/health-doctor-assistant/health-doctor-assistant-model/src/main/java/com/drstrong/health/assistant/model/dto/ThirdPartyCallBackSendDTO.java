package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/3 9:58
 * @ClassName: ThirdPartyCallBackSendDTO
 * @Description : 三方回调修改待办定时任务DTO
 */
@Data
public class ThirdPartyCallBackSendDTO {

    /**
     * 定时任务固定入参
     */
    private String param;

    /**
     * 供CMS所用的入参
     */
    private List<Long> ucDoctorIds;
}
