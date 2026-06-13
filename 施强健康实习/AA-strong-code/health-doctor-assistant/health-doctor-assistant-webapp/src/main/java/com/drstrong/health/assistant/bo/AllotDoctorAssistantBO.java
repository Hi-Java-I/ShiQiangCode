package com.drstrong.health.assistant.bo;

import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @version 1.0
 * @title AllotDoctorAssistantBO
 * @description
 * @create 2023/11/16
 */
@Data
public class AllotDoctorAssistantBO {

    /**
     * 待分配健管乐号
     */
    private Long letaoUserId;

    /**
     * 待分配健管姓名
     */
    private String realName;

    /**
     * 待分配健管erp编号
     */
    private String erpId;

    /**
     * 待分配健管切换坐班（接收）时间
     */
    private Date onDutyDateTime;

    /**
     * 是否可以推送至缓存池
     */
    private Boolean canPushPoolFlag;

    /**
     * 医助类型：1-医生医助，2-测试医生医助
     */
    private Integer workOrderType;

}
