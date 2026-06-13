package com.drstrong.health.im.domain.mongo;

import com.drstrong.health.im.domain.em.CallbacksStorageRetryResponse;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

/**
 * @description: 回调补发记录mongo
 * @author: xushaohua
 * @date: 2022-9-26
 */
@Document(collection = "im_callbacks_storage_retry")
@Data
@Accessors(chain = true)
public class CallbacksStorageRetry implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 补发状态 0：待补发（默认）  1：补发成功  2：补发失败  3：补发异常
     */
    public static final Integer RETRY_STATUS_DEFAULT = 0;
    public static final Integer RETRY_STATUS_SUCCESS = 1;
    public static final Integer RETRY_STATUS_FAIL = 2;
    public static final Integer RETRY_STATUS_EXCEPTION = 3;

    /**
     * mongoId
     */
    private String _id;

    /**
     * 时间戳_下标  作为唯一标识
     */
    private String serialNum;

    /**
     * 可以补发的一个十分钟 date key，key 为十分钟的起点。
     */
    private String dateKey;

    /**
     * 消息状态 0：正常  -1 撤回
     */
    private Integer size;

    /**
     * date key时间内缓存的回调失败的数量
     * 本时段消息数量。
     */
    private Integer retry;

    /**
     * 补发状态 0：待补发（默认）  1：补发成功  2：补发失败  3：补发异常
     */
    private Integer retryStatus;

    /**
     * 补发响应结果
     */
    private CallbacksStorageRetryResponse retryResponse;

    /**
     * 补发失败 原因
     */
    private String failResult;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 更新时间
     */
    private String changeAt;

    /**
     * 备用标识字段 flag：0
     */
    private String flag;

}
