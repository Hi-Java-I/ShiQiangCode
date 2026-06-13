package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.TrtcRecordTask;

import java.util.List;

/**
 * <p>
 * TRTC 录制任务表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-12-16
 */
public interface ITrtcRecordTaskService extends IService<TrtcRecordTask> {

    /**
     * 通过roomId和RecordStatus获取最新记录
     *
     * @param roomId
     * @param recordStatus
     * @return
     */
    List<TrtcRecordTask> getByRoomIdAndRecordStatus(String roomId, Integer recordStatus);

    Integer getCountByRoomIdAndRecordStatus(String roomId, Integer recordStatus);

    /**
     * 通过taskId查询
     *
     * @param taskId
     * @return
     */
    TrtcRecordTask getByTaskId(String taskId);

    /**
     * 处理回调文件
     *
     * @param taskId
     * @param fileName
     */
    void updateFileByTaskId(String taskId, String fileName);

    /**
     * 修改录制状态
     *
     * @param taskId
     * @param recordStatus
     */
    void updateRecordStatusByTaskId(String taskId, Integer recordStatus);

    List<TrtcRecordTask> getByRoomIdsAndRecordStatus(List<String> roomIds, Integer recordStatus);
}
