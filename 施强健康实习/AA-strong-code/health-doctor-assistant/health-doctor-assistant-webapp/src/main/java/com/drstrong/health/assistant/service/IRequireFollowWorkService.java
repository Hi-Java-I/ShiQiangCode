package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.RequireFollowRecord;
import com.drstrong.health.assistant.model.dto.RequireFollowHitSceneDTO;
import com.drstrong.health.assistant.model.dto.RequireFollowListDTO;
import com.drstrong.health.assistant.model.request.requireFollow.RequireFollowSubmitRecordRequest;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowEnumListVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowListVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowNavigationVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowResponseListVO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName IRequireFollowWorkService
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 17:15
 */
public interface IRequireFollowWorkService extends IService<RequireFollowRecord> {

    /**
     * 进度跟踪列表
     */
    List<RequireFollowListVO> pendingWorkOrderList(Long ucPatientId, Long ucDoctorId, Long workOrderId);

    /**
     * 跟踪结果枚举列表
     */
    List<RequireFollowEnumListVO> followResultEnumList(Long businessType);

    /**
     * 提交需求跟踪结果
     */
    Result<Void> submitFollowRecord(RequireFollowSubmitRecordRequest request);

    /**
     * 实际命中标签查询
     */
    List<RequireFollowHitSceneDTO> sceneRequireFollowForUcPatientIdAndUcDoctorId(List<RequireFollowRecord> sendRecordList);

    /**
     * 需求跟踪工单预生产，执行前一天的操作
     */
    void preGeneratedRequireFollow(LocalDateTime localDateTime, List<Long> ucPatientIds);

    /**
     * 预约单生成，取消推送需求跟踪数据定时任务，执行前一天数据
     */
    void cancelRequireFollowByCureReserve(LocalDateTime localDateTime, List<Long> ucPatientIds);

    /**
     * 实际生成需求跟踪后续操作
     */
    void createGeneratedRequireFollow(LocalDateTime localDateTime, List<Long> ucPatientIds);

    /**
     * 查询需求跟踪列表
     */
    List<RequireFollowResponseListVO> selectRequireFollowList(RequireFollowListDTO requireFollowListDTO);

    /**
     * 接受IM发送需求跟踪系统消息的回调逻辑
     */
    void requireFollowSendMsgCallback(String businessJSON, String msgId);

    /**
     * 更新需求跟踪话术
     */
    void updateRequireFollowRecord(RequireFollowRecord followRecord);

    /**
     * 查询是否可以填写补充诊疗记录
     */
    Boolean getPatientDiseaseForRequire(Long ucPatientId, Long ucDoctorId, Long workOrderId);
}
