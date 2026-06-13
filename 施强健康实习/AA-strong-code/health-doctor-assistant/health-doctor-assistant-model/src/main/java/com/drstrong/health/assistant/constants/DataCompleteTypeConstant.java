package com.drstrong.health.assistant.constants;

import lombok.Data;

/**
 * 数据完善操作类型
 * @see com.naiterui.ehp.bs.emr.enums.DataCompleteOperationEnum
 */
@Data
@Deprecated
public  class DataCompleteTypeConstant {
    /**
     * 数据完善操作类型：完善基本信息
     */
    public static final int BASE_INFO_OR_CUSTOM_COMPLETE = 1;
    /**
     * 数据完善操作类型：病历信息
     */
    public static final int HISTORY_CUSTOM_COMPLETE = 2;
    /**
     * 数据完善操作类型：生活习惯修改
     */
    public static final int LIFE_STYLE_RECORD_COMPLETE = 3;
    /**
     * 数据完善操作类型：线下病历上传
     */
    public static final int OFFLINE_CASE_COMPLETE = 4;
    /**
     * 数据完善操作类型：完成检查单
     */
    public static final int CHECK_LIAT_COMPLETE = 5;
}
