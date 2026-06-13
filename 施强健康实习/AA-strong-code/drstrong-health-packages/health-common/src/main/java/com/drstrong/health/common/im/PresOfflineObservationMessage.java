package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.Data;

/**
 * 线下处方观察 消息体
 */
@Data
public class PresOfflineObservationMessage implements ImMessage {

    /**
     * 线下处方id
     */
    private Long prescriptionOfflineId;

    /**
     * 处方图片列表
     */
    private String prescriptionPicUrls;

    /**
     * 提交时间
     */
    private String createdAt;

    /**
     * 处方笺编号
     */
    private String serialNumber;

}
