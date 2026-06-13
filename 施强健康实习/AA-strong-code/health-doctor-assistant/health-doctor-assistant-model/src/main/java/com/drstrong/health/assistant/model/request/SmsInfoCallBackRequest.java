package com.drstrong.health.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 短信回调request
 *
 * @Author ：leonis wu
 * @Date ： Created in 20:42 2024/10/10
 * @Description： 短信回调request
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class SmsInfoCallBackRequest {

    /**
     * 短信唯一标识
     */
    private String smsMsgId;

    /**
     * 长短信拆分后的短信条数。
     */
    private String total;

    /**
     * 长短信拆分后的短信序号，当total参数取值大于1时，该参数才有效。
     */
    private String sequence;

    /**
     * 短信状态报告枚举值
     */
    private String status;

    /**
     * 错误码描述
     */
    private String statusDesc;

    /**
     * 短信状态报告来源：
     *
     * 1：短信平台自行产生的状态报告。
     * 2：短信中心返回的状态报告。
     * 3：华为平台产生的状态报告。
     */

    private String source;

    /**
     * 短信资源的更新时间，通常为短信平台接收短信状态报告的时间
     */
    private String updateTime;

    /**
     * 扩展字段，由用户在发送短信的请求中携带。
     */
    private String extend;

    /**
     * 本条状态报告对应的短信的接收方号码，仅当状态报告中携带了extend参数时才会同时携带该参数。
     */
    private String to;
}
