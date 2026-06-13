package com.drstrong.health.cure.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.TrTcRecordStatusEnum;
import com.drstrong.health.cure.entity.TrtcRecordTask;
import com.drstrong.health.cure.mapper.TrtcRecordTaskMapper;
import com.drstrong.health.cure.service.ITrtcRecordTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * TRTC 录制任务表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-12-16
 */
@Service
@Slf4j
public class TrtcRecordTaskServiceImpl extends ServiceImpl<TrtcRecordTaskMapper, TrtcRecordTask> implements ITrtcRecordTaskService {

    @Override
    public List<TrtcRecordTask> getByRoomIdAndRecordStatus(String roomId, Integer recordStatus) {
        return this.list(Wrappers.<TrtcRecordTask>lambdaQuery()
                .eq(TrtcRecordTask::getRoomId, roomId)
                .eq(TrtcRecordTask::getRecordStatus, recordStatus)
                .eq(TrtcRecordTask::getDelFlag, DelFlagEnum.NO.getValue())
        );
    }

    @Override
    public Integer getCountByRoomIdAndRecordStatus(String roomId, Integer recordStatus) {
        return this.count(Wrappers.<TrtcRecordTask>lambdaQuery()
                .eq(TrtcRecordTask::getRoomId, roomId)
                .eq(TrtcRecordTask::getRecordStatus, recordStatus)
                .eq(TrtcRecordTask::getDelFlag, DelFlagEnum.NO.getValue())
        );
    }

    @Override
    public TrtcRecordTask getByTaskId(String taskId) {
        return this.getOne(Wrappers.<TrtcRecordTask>lambdaQuery()
                .eq(TrtcRecordTask::getTaskId, taskId)
                .eq(TrtcRecordTask::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1")
        );
    }

    @Override
    public void updateFileByTaskId(String taskId, String fileName) {
        TrtcRecordTask trtcRecordTask = getByTaskId(taskId);
        if (ObjectUtil.isNotNull(trtcRecordTask)) {
            String fileUrl = trtcRecordTask.getFileUrl() + fileName;
            trtcRecordTask.setFileUrl(fileUrl);
            trtcRecordTask.setChangedAt(LocalDateTime.now());
        }
        this.updateById(trtcRecordTask);
    }

    @Override
    public void updateRecordStatusByTaskId(String taskId, Integer recordStatus) {
        TrtcRecordTask trtcRecordTask = getByTaskId(taskId);
        if (trtcRecordTask == null) {
            return;
        }
        Integer durationSecond = null;
        // 只有结束才尝试计算时长
        if (ObjectUtil.equals(recordStatus, TrTcRecordStatusEnum.ENDED.getValue()) && StrUtil.isNotEmpty(trtcRecordTask.getFileUrl())) {
            try {
                durationSecond = getM3u8DurationSecond(trtcRecordTask.getFileUrl());
            } catch (Exception e) {
                log.warn("[TRTC录制] m3u8时长计算失败，taskId={}, url={}",
                        taskId, trtcRecordTask.getFileUrl(), e);
            }
        }

        // 更新状态 +（如果有）时长
        this.update(Wrappers.<TrtcRecordTask>lambdaUpdate()
                .set(TrtcRecordTask::getRecordStatus, recordStatus)
                .set(TrtcRecordTask::getEndTime, LocalDateTime.now())
                .set(durationSecond != null, TrtcRecordTask::getDuration, durationSecond)
                .eq(TrtcRecordTask::getTaskId, taskId));
    }

    @Override
    public List<TrtcRecordTask> getByRoomIdsAndRecordStatus(List<String> roomIds, Integer recordStatus) {
        return this.list(Wrappers.<TrtcRecordTask>lambdaQuery()
                .in(TrtcRecordTask::getRoomId, roomIds)
                .eq(TrtcRecordTask::getRecordStatus, recordStatus)
                .eq(TrtcRecordTask::getDelFlag, DelFlagEnum.NO.getValue())
        );
    }

    public static int getM3u8DurationSecond(String m3u8Url) {
        if (StrUtil.isEmpty(m3u8Url)) return 0;
        double totalDuration = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new URL(m3u8Url).openStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#EXTINF:")) {
                    String durationStr = line.substring(8, line.indexOf(","));
                    totalDuration += Double.parseDouble(durationStr);
                }
            }
        } catch (Exception e) {
            log.error("获取录音文件时长异常", e);
        }
        return (int) totalDuration;
    }
}
