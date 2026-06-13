package com.naiterui.ehp.bs.cms.modules.doctorLabel.constants;

import java.math.BigDecimal;

/**
 * @author liping
 * @since 2022/1/12
 */
public class LabelConstant {

    /**
     * 标签状态：0 正常， 1 禁用
     */
    public static final Integer LABEL_STATUS_NORMAL = 0;

    public static final Integer LABEL_STATUS_FORBIDDON = 1;

    /**
     * 操作类型：1-新增，2-修改，3-删除
     */
    public static final Integer OPERATE_TYPE_ADD = 1;

    public static final Integer OPERATE_TYPE_UPDATE = 2;

    public static final Integer OPERATE_TYPE_DEL = 3;

    /**
     * 标签类型：0-系统标签，1-自定义标签
     */
    public static final Integer LABEL_TYPE_SYSTEM = 0;

    public static final Integer LABEL_TYPE_CUSTOM = 1;

    /**
     * 标签名中文长度阈值为10
     */
    public static final Integer LABEL_NAME_CHINESE_NUM = 10;

    /**
     * 标签定义中文长度阈值为20
     */
    public static final Integer LABEL_DEFINITION_CHINESE_NUM = 20;

    public static final Integer LABEL_COUNT_THRESHOLD = 0;

    /**
     * 转化率阈值为30
     */
    public static final BigDecimal CONVERSION_RATE = new BigDecimal("0.3");

}
