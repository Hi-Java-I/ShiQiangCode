package com.drstrong.health.datasync.manage;

import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;

import java.util.List;
import java.util.Set;

public interface TransitionManage<T> {

    /**
     * 获取对应实体类
     * @param message 监听源数据
     * @return 对应实体类
     */
     List<T> getData(CloudCanalMqBaseModel message);

    /**
     * 是否为海南数据
     * @param data 源数据
     * @return 是否为海南数据
     */
     boolean isHainan(T data);

    /**
     * 是否为海南数据
     * @param data 源数据
     * @return 是否为海南数据
     */
    boolean isHainan(T data, Set<Long> doctorIdSet);

    /**
     * 同步数据
     * @param message 监听源数据
     * @return 是否同步成功
     */
     boolean syncDataByMessage(CloudCanalMqBaseModel message);

    /**
     * 同步数据
     * @param dataList 监听源数据
     * @return 是否同步成功
     */
    boolean syncDataByList(List<T>  dataList);

    /**
     * 获取海南数据
     * @param dataList 源数据
     * @return 海南数据
     */
    List<T> getHaiNanData(List<T>  dataList);

    /**
     * 获取海南数据
     * @param message 源数据
     * @return 海南数据
     */
    List<T> getHaiNanData(CloudCanalMqBaseModel message);



    String getHaiNanDataString(CloudCanalMqBaseModel message);

    void sendHttpToHm(SyncDataMessage<T> syncDataMessage);
}
