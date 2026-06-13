package com.drstrong.health.cure.dto.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * redis中问诊存在的问诊信息，hashMap
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Consult {

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
     */
    private Integer consultStatus;

    /**
     * 问诊类型：问诊类型：0图文问诊、1音视频问诊
     */
    private Integer consultType;

    /**
     * 价格，以分为单位
     */
    private Integer consultPrice;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private Integer creatorType;

    /**
     * 问诊时间戳,用来计算待接诊和问诊中倒计时
     * 如果是待接诊，表示患者成功发起问诊时对应的时间戳
     * 如果是问诊中，表示问诊正式开始时对应的时间戳
     */
    private Long consultTimeStamp;
}
