package com.drstrong.health.im.domain.em;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @desc 查询回调储存详情接口返回接收实体类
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
public class CallbacksStorageInfoResponse {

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
    private List<CallbacksStorageInfoDataResponse> data;

}
