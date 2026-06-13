package com.drstrong.health.common.constant;

public class ConsultConstant {

    /**
     * 问诊id key
     */
    public static final String CONSULT_ID_KEY = "consultId";
    /**
     * 问诊状态 key
     */
    public static final String CONSULT_STATUS_KEY = "consultStatus";
    /**
     * 问诊类型 key
     */
    public static final String CONSULT_TYPE_KEY = "consultType";
    /**
     * 问诊费用 key
     */
    public static final String CONSULT_PRICE_KEY = "consultPrice";
    /**
     * 问诊发起人 key
     */
    public static final String CONSULT_CREATOR_TYPE_KEY = "creatorType";

    /**
     * 问诊时间戳,用来计算待接诊和问诊中倒计时
     * 如果是待接诊，表示患者成功发起问诊时对应的时间戳
     * 如果是问诊中，表示问诊正式开始时对应的时间戳
     */
    public static final String CONSULT_CONSULT_TIMESTAMP_KEY = "consultTimeStamp";

    /**
     * 问诊次数(原始) key
     */
    public static final String CONSULT_ORIGINAL_TIMES_KEY = "consultOriginalTimes";

    /**
     * 问诊次数(剩余) key
     */
    public static final String CONSULT_REMAIN_TIMES_KEY = "consultRemainTimes";

    /**
     * 问诊时长(单位/分)
     */
    public static final String CONSULT_DURATION_KEY = "consultDuration";
}
