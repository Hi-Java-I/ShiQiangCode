package com.drstrong.health.user.dto;


import lombok.Data;

import java.util.List;

/**
 * 活动组的规则分组
 */
@Data
public class ActivitySendRuleTypeDTO {


/*    sendType 发送类型
1，患者        天未推送相同量表；
2，用药周期大于等于
3， 用药周期大于等于        周
4， 两次用药间隔小于        天*/


    /**
     * 规则类型列表
     */
    private Integer sendRuleType;

    /**
     * 时间数量
     */
    private Integer timeNum;



}
