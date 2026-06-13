package com.drstrong.health.im.domain.em;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @desc 补发回调存储信息接口返回接收响应实体类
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
public class CallbacksStorageRetryResponse {

    /**
     * 请求路径
     */
    private String path;

    /**
     * 请求路径的 URI。
     */
    private String uri;

    /**
     * 环信 IM 服务器接收到此消息的 Unix 时间戳，单位为毫秒。
     */
    private Long timestamp;

    /**
     * 你在环信 IM 管理后台注册的 App 唯一标识。
     */
    private String organization;

    /**
     * 请求方法。 post  get
     */
    private String action;

    /**
     * 请求耗时，单位为毫秒。
     */
    private Long duration;

    /**
     * 你在环信 IM 管理后台注册的 App 名称
     */
    private String applicationName;

    /**
     * 响应数据内容。包括以下三个参数：date、size 和 retry。
     */
    private String data;

    /**
     * 开发者已经重试补发的次数。考虑到补发也可能失败，服务器会继续存储。最开始是 0。
     */
    private Integer retry;
}
