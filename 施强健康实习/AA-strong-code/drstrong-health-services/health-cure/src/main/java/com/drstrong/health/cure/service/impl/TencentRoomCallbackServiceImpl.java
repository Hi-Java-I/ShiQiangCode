package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.TrtcRecordTask;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.third.party.enums.RoomRecordTypeEnum;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.VideoMeetingRoom;
import com.drstrong.health.cure.enums.CloseConsultConditionEnum;
import com.drstrong.health.cure.plus.ThirdPartyFeignPlus;
import com.drstrong.health.cure.service.cure.IConsultFeeConfigDetailService;
import com.drstrong.health.cure.service.handler.ConsultHandler;
import com.drstrong.health.cure.service.handler.SmsMqHandler;
import com.drstrong.health.third.party.enums.TencentRoomCallbackEnum;
import com.drstrong.health.third.party.enums.TrtcCloudRecordingEventTypeEnum;
import com.drstrong.health.third.party.model.meeting.tencent.request.*;
import com.drstrong.health.third.party.model.meeting.tencent.response.RoomRecordingResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Service
@Slf4j
public class TencentRoomCallbackServiceImpl implements ITencentRoomCallbackService {

    @Resource
    private IVideoMeetingRoomService videoMeetingRoomService;

    @Resource
    private IRoomAttendeeLogService roomAttendeeLogService;

    @Resource
    private IConsultReservationInfoService reservationInfoService;

    @Resource
    private IConsultFeeConfigDetailService consultFeeConfigDetailService;

    @Resource
    private ConsultHandler consultHandler;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private SmsMqHandler smsMqHandler;

    @Resource
    private ITrtcRecordTaskService recordTaskService;

    @Resource
    private ICureConsultService cureConsultService;

    @Resource
    private ConsultReservationProperties consultReservationProperties;

    @Override
    public Result<Void> roomActionCallback(TencentRoomCallbackRequest request) {
        log.info("腾讯会议room回调参数: {}", JSONUtil.toJsonStr(request));
        // 房间销毁回调 → 自动结束问诊
        if (TencentRoomCallbackEnum.DESTROY_ROOM_CALLBACK.getValue().equals(request.getCallbackCommand())) {
            String roomId = request.getRoomId();
            VideoMeetingRoom meetingRoom = videoMeetingRoomService.getByRoomId(roomId);
            Long consultId = Long.valueOf(meetingRoom.getBizId());
            log.info("房间销毁回调，自动结束问诊, roomId:{}, consultId:{}", roomId, consultId);
            reservationInfoService.update(Wrappers.<ConsultReservationInfo>lambdaUpdate()
                    .set(ConsultReservationInfo::getRealEndTime, LocalDateTime.now())
                    .eq(ConsultReservationInfo::getConsultId, consultId));
            videoMeetingRoomService.updateRoomStatusByRoomId(roomId, TencentRoomStatusEnum.FINISHED.getValue());
        } else if (TencentRoomCallbackEnum.CREAT_ROOM_CALLBACK.getValue().equals(request.getCallbackCommand())) {
            log.info("创建会议修改room状态: {}", JSONUtil.toJsonStr(request));
            TencentRoomCallbackRequest.RoomInfo roomInfo = request.getRoomInfo();
            videoMeetingRoomService.updateRoomStatusByRoomId(roomInfo.getRoomId(), roomInfo.getRoomStatus());
        }
        return Result.success();
    }

    @Override
    public Result<Void> roomMemberActionCallback(TencentRoomMemberCallbackRequest request) {
        log.info("腾讯会议用户回调参数,request:{}", JSONUtil.toJsonStr(request));

        String roomId = request.getRoomId();
        if (StrUtil.isBlank(roomId)) {
            log.warn("成员回调缺少 roomId");
            return Result.success();
        }
        if (StrUtil.isEmpty(request.getOperator_Account()) || StrUtil.equals(request.getOperator_Account(), consultReservationProperties.getRoomAdminAccount())) {
            log.warn("room成员非医患,account:{}", request.getOperator_Account());
            return Result.success();
        }
        VideoMeetingRoom meetingRoom = videoMeetingRoomService.getByRoomId(roomId);
        if (meetingRoom == null) {
            log.warn("成员回调会议不存在, roomId:{}", roomId);
            return Result.success();
        }

        Long consultId = Long.valueOf(meetingRoom.getBizId());

        ConsultReservationInfo reservationInfo = reservationInfoService.getByConsultId(consultId);
        if (ObjectUtil.isNull(reservationInfo)) {
            log.warn("视频咨询预约记录不存在,consultId:{}", consultId);
            return Result.success();
        }

        List<String> memberListAccount = request.getMemberList_Account();
        String account = memberListAccount.get(0);
        if (!StrUtil.equals(account, StrUtil.toString(reservationInfo.getUcDoctorId()))
                && !StrUtil.equals(account, UserUtil.getEmUserId(reservationInfo.getUcPatientId(), UserTypeEnum.PATIENT))) {
            log.warn("回调用户非视频问诊医患,consultId:{}, account:{}", consultId, account);
            return Result.success();
        }

        // 成员进出日志
        roomAttendeeLogService.saveAttendeeLog(request);

        // 医生首次进入提醒患者
        smsMqHandler.sendVideoMeetingPatientNotice(consultId, roomId, reservationInfo, CureConsultTypeEnum.VIDEO_CONSULTATION.getValue());

        // 当前房间成员数量
        int memberCount = Optional.of(request).map(TencentRoomMemberCallbackRequest::getMemberCount).orElse(0);
        String callbackCommand = request.getCallbackCommand();
        if (TencentRoomCallbackEnum.MEMBER_ENTER_CALLBACK.getValue().equals(callbackCommand)) {
            handleMemberEnterCallback(roomId, meetingRoom, reservationInfo, memberCount);
        } else if (TencentRoomCallbackEnum.MEMBER_LEAVE_CALLBACK.getValue().equals(callbackCommand)) {
            handleMemberLeaveCallback(roomId, reservationInfo, memberCount);
        } else {
            log.warn("未处理的成员回调类型: {}", callbackCommand);
        }
        return Result.success();
    }

    @Override
    public Result<Void> roomRecordingActionCallback(RecordingCallbackRequest request) {
        log.info("腾讯会议录制回调参数,request:{}", JSONUtil.toJsonStr(request));
        Integer eventType = request.getEventType();
        String taskId = request.getEventInfo().getTaskId();
        if (ObjectUtil.equals(eventType, TrtcCloudRecordingEventTypeEnum.CLOUD_RECORDING_FILE_SLICE.getCode())) {
            String fileName = Optional.ofNullable(request)
                    .map(RecordingCallbackRequest::getEventInfo)
                    .map(RecordingCallbackRequest.EventInfo::getPayload)
                    .map(payload -> {
                        return StrUtil.isNotBlank(payload.getFileName())
                                ? payload.getFileName()
                                : payload.getFileList();
                    }).orElse(StrUtil.EMPTY);
            if (StrUtil.isNotEmpty(fileName)) {
                recordTaskService.updateFileByTaskId(taskId, fileName);
            }
        } else if (ObjectUtil.equals(eventType, TrtcCloudRecordingEventTypeEnum.CLOUD_RECORDING_UPLOAD_STOP.getCode())) {
            recordTaskService.updateRecordStatusByTaskId(taskId, TrTcRecordStatusEnum.ENDED.getValue());
        } else {
            log.warn("暂不处理事件类型:{}", eventType);
            return Result.success();
        }
        return Result.success();
    }

    // 处理成员进入事件
    private void handleMemberEnter(ConsultReservationInfo reservationInfo, int memberCount) {
        if (memberCount >= 2 && ObjectUtil.equals(reservationInfo.getCommunicationStatus(), 0)) {
            log.info("当前会议医患会面，视频有效计时，memberCount:{},consultId:{}", memberCount, reservationInfo.getConsultId());
            reservationInfoService.update(Wrappers.<ConsultReservationInfo>lambdaUpdate()
                    .set(ConsultReservationInfo::getRealStartTime, LocalDateTime.now())
                    .set(ConsultReservationInfo::getCommunicationStatus, 1)
                    .eq(ConsultReservationInfo::getConsultId, reservationInfo.getConsultId()));
        }
    }

    // 计算总配置时长（秒）
    private long getTotalConfigDurationInSeconds(Long consultId) {
        return Optional.ofNullable(consultFeeConfigDetailService.listByConsultIdList(Collections.singletonList(consultId)))
                .orElse(Collections.emptyList())
                .stream()
                .mapToLong(cfg -> (long) cfg.getDuration() * 60)
                .sum();
    }

    private void handleMemberEnterCallback(String roomId,
                                           VideoMeetingRoom meetingRoom,
                                           ConsultReservationInfo reservationInfo,
                                           int memberCount) {

        // 医患首次会面，开始计时
        handleMemberEnter(reservationInfo, memberCount);

        // 满足条件才启动录制
        if (memberCount < 2) {
            return;
        }

        Integer count = recordTaskService.getCountByRoomIdAndRecordStatus(roomId, TrTcRecordStatusEnum.RECORDING_IN_PROGRESS.getValue());
        if (count > 0) {
            log.info("当前存在进行中的视频录制任务,roomId{}", roomId);
            return;
        }

        log.info("会议成员>=2，启动云端录制, roomId:{}", roomId);

        StartRecordingRequest request = new StartRecordingRequest();
        request.setRoomId(roomId);
        request.setRecordType(RoomRecordTypeEnum.AUDIO_MIX);
        request.setMaxIdleTime(5);
        RoomRecordingResponse response = thirdPartyFeignPlus.startRoomRecording(request);
        TrtcRecordTask task = new TrtcRecordTask();
        task.setBizId(meetingRoom.getBizId());
        task.setRoomId(roomId);
        task.setTaskId(response.getTaskId());
        task.setRecordUserId(response.getRecorderUserId());
        task.setRecordType(1);
        task.setRecordStatus(1);
        task.setStartTime(LocalDateTime.now());
        task.setFileUrl(response.getFileUrlPrefix());
        //保存录制任务
        recordTaskService.save(task);
    }

    private void handleMemberLeaveCallback(String roomId, ConsultReservationInfo reservationInfo, int memberCount) {
        if (memberCount < 2) {
            // 停止录制
            stopRecordingIfNeeded(roomId);
        }
        if (memberCount <= 0) {
            // 处理问诊结束逻辑
            handleConsultFinishIfNeeded(reservationInfo, roomId);
        }
    }

    private void stopRecordingIfNeeded(String roomId) {
        List<TrtcRecordTask> trtcRecordTasks = recordTaskService.getByRoomIdAndRecordStatus(roomId, TrTcRecordStatusEnum.RECORDING_IN_PROGRESS.getValue());
        if (CollUtil.isEmpty(trtcRecordTasks)) {
            return;
        }
        for (TrtcRecordTask trtcRecordTask : trtcRecordTasks) {
            log.info("会议无人，停止云端录制, roomId:{}, taskId:{}", roomId, trtcRecordTask.getTaskId());
            thirdPartyFeignPlus.stopRecording(trtcRecordTask.getTaskId());
        }
    }

    private void handleConsultFinishIfNeeded(ConsultReservationInfo reservationInfo, String roomId) {

        if (ObjectUtil.equals(reservationInfo.getCommunicationStatus(), 0)) {
            log.info("医患未会面，不处理结束, consultId:{}", reservationInfo.getConsultId());
            return;
        }

        LocalDateTime startTime = reservationInfo.getRealStartTime();
        long elapsedSeconds = Duration.between(startTime, LocalDateTime.now()).getSeconds();
        long totalSeconds = getTotalConfigDurationInSeconds(reservationInfo.getConsultId());

        log.info("视频有效时长 elapsed:{}, total:{}, roomId:{}", elapsedSeconds, totalSeconds, roomId);

        if (elapsedSeconds <= totalSeconds) {
            return;
        }

        log.info("视频时长耗尽关闭问诊, consultId:{}", reservationInfo.getConsultId());

        CureConsult cureConsult = cureConsultService.getById(reservationInfo.getConsultId());
        if (ObjectUtil.isNotNull(cureConsult) && ObjectUtil.equals(cureConsult.getConsultStatus(), CommonConsultStatusEnum.CONSULTING.getValue())) {
            //关闭问诊
            consultHandler.closeConsult(reservationInfo.getConsultId(), CloseConsultConditionEnum.AUTO_FINISHED_24H);
        }
    }


}
