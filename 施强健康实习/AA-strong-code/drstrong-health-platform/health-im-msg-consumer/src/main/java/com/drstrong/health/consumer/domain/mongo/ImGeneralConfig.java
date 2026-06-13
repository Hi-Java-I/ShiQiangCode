package com.drstrong.health.consumer.domain.mongo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/8 11:10
 * @ClassName: ImGeneralConfig
 * @Description : IM消息通用配置
 */
@Data
public class ImGeneralConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 各端是否可见
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    private List<Integer> imVisibleSetting;

    /**
     * 各端红点是否可见
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    private List<Integer> imRedDotReminderSetting;
}
