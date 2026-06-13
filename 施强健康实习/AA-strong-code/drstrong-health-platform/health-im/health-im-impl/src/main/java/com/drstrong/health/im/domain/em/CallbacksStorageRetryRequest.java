package com.drstrong.health.im.domain.em;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @desc 查询回调储存详情接口返回具体数据接收实体类
 * 200	请求成功。
 * 400	请求参数错误，请根据返回提示检查。
 * 401	用户权限错误。
 * 403	服务未开通或权限不足。
 * 429	单位时间内请求过多。
 * 500	服务器内部错误。
 *
 * @author xushaohua
 * @date 2022-9-26
 */
@Data
@Accessors(chain = true)
public class CallbacksStorageRetryRequest {

    /**
     * 代表本次可以发送的补发的一个十分钟 date key，key 为十分钟的起点。
     */
    private String date;

    /**
     * date key时间内缓存的回调失败的数量
     * 本时段消息数量。
     */
    private Integer size;

    /**
     * 开发者已经重试补发的次数。考虑到补发也可能失败，服务器会继续存储。最开始是 0。
     */
    private Integer retry;

    /**
     * 补发消息的回调地址，如果为空，则使用原回调规则的回调地址。
     */
    private String targetUrl;

}
