package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author  zhangzhenwu
 * @date 2025/05/22
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class RecomSignRetryMsg extends BaseMessage{

    /**
     * 处方实例ID
     */
    private Long recommendId;

    /**
     * 处方父编号
     */
    private String parentSn;

}
