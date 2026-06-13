package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支付消息 24000
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayInfoMessage implements ImMessage {

    /**
     * 问诊id
     */
    private String consultId;

    private String orderSn;

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 备注
     */
    private String remark;
    /**
     * 问诊类型：0图文问诊、1音视频问诊
     */
    private Integer consultType;
    /**
     * 价格,单位分
     */
    private Integer price;

    /**
     * 是否能够取消，0可以取消1不可再取消
     */
    private Integer canceled;

}
