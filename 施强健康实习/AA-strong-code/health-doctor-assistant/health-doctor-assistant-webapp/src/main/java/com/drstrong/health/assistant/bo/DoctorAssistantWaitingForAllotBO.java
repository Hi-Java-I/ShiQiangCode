package com.drstrong.health.assistant.bo;

import lombok.Data;
import java.util.List;

/**
 * @author liping
 * @version 1.0
 * @title DoctorAssistantWaitingForAllotBO
 * @description
 * @create 2023/11/28
 */
@Data
public class DoctorAssistantWaitingForAllotBO {

    /**
     * erpId
     */
    private String erpId;

    /**
     * 乐桃用户id
     */
    private Long letaoUserId;

    /**
     * 工单id集合
     */
    private List<Long> workOrderIdList;

}
