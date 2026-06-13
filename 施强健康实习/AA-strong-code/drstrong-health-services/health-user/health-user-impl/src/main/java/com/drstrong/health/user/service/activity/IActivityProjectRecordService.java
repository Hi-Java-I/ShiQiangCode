package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ScaleReminderMqMsg;
import com.drstrong.health.common.mq.ThirdPartyScaleReminderMqMsg;
import com.drstrong.health.common.mq.UpdatePatientScaleResultMqMsg;
import com.drstrong.health.common.mq.WomenReachSendPartitionMqMsg;
import com.drstrong.health.common.request.ClimactericScaleBannerRequest;
import com.drstrong.health.common.response.ScaleWhitelistResponse;
import com.drstrong.health.common.vo.ScaleEvaluationBacklogVO;
import com.drstrong.health.common.vo.scale.ScaleResultVO;
import com.drstrong.health.user.dto.ActivityOrgDTO;
import com.drstrong.health.user.dto.request.*;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.dto.request.activity.ActivityRecordInfoRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordListRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordSaveOrUpdateRequest;
import com.drstrong.health.user.dto.request.activity.ConsultRecommendDoctorRequest;
import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import com.drstrong.health.user.dto.response.activity.ActivityRecordDetailResponse;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.dto.response.activity.SurveyDetailResponse;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface IActivityProjectRecordService extends IService<ActivityProjectScaleRecordEntity> {
    List<ScaleEvaluationBacklogVO> getPatientScaleEvaluationInfo(List<Long> scaleIdList);

    ActivityRecordResponse initScaleRecord(ActivityRecordInfoRequest activityRecordInfoRequest, Long ucUserId);

    ActivityRecordResponse getUserScaleRecordInfo(ActivityRecordInfoRequest request);

    List<ActivityRecordResponse> getScaleRecordInfoList(ActivityRecordListRequest request);

    ActivityRecordResponse getUserScaleRecordInfoClimacteric(ActivityRecordInfoRequest request);

    List<ActivityRecordResponse> getScaleIdList(ClimactericScaleBannerRequest request);

    ActivityRecordResponse saveScaleResult(ActivityRecordSaveOrUpdateRequest activityRecordSaveOrUpdateRequest);

    Map<Long, Map<Long, ActivityOrgDTO>> mapOrgAndPatientScale(ActivityScaleQueryRequest request);

    ActivityRecordResponse getRecordByScaleResultId(Long scaleResultId);

    GroupBaseInfoVO consultRecommendDoctor(ConsultRecommendDoctorRequest request);
    /**
     * 根据患者id和量表id查询X天内量表已填写记录
     * @param patientId
     * @param scaleId
     * @param userType
     * @param beforeDay
     * @param status
     * @return
     */
    List<ActivityProjectScaleRecordEntity> queryScaleRecordByScaleIdAndPatientId(Long patientId, Long doctorId, Long scaleId, Integer userType, Integer beforeDay, Integer status, Long projectId);



    ScaleWhitelistResponse getScaleInfo(Long scaleId,Long phase);

    List<ActivityRecordDetailResponse> queryPatientWriteScaleByScaleId(ActivityRecordQueryRequest activityRecordQueryRequest);

    Result<ScaleResultVO> getScaleResult(ActivityRecordInfoRequest request);

    void professionalWomenScaleReminder(ScaleReminderMqMsg mqMsg);
    void climactericScaleReminder(ScaleReminderMqMsg mqMsg);
    ActivityRecordResponse push(ActivityProjectScaleRecordPushRequest pushRequest);

    ActivityRecordResponse getRecordById(Long id);

    ActivityProjectScaleRecordEntity getLastRecord(Long patientId, Long doctorId, Long scaleId);

    /**
     * 根据id查询量表记录信息
     * @param ids
     * @return
     */
    List<ActivityProjectScaleRecordEntity> queryScaleRecordByIds(List<Long> ids);

    ActivityRecordResponse fillScaleRecord(ActivityProjectScaleRecordFillRequest fillRequest);

    ActivityRecordResponse fillScaleRecordAi(Long scaleRecordId, String projectCode, MultipartFile[] files);

    Boolean checkPatientHealthByScale(Long scaleResultId);

    void sendScaleResultMsgToGroup(SendScaleResultMsgRequest request);

    void testScaleSendMsg(SendScaleResultMsgRequest request);

    @Deprecated
    void scaleResultInit(List<Long> scaleResultIds);

    @Deprecated
    void scaleResultRecommendDoctorInit(List<Long> scaleResultIds);

    void activityScaleRecordRemind(ActivityScaleRecordRemindMqMsg msg);

    PageResult<ActivityRecordResponse> getActivityRecordPage(ActivityRecordPageRequest pageRequest);

    List<ActivityRecordResponse> getRecordByIds(List<Long> ids);

    void sendScaleNotFillReminderMqMsgForClimacteric(Long ucUserId,Long scaleId,Integer phase);

    Integer getQueryTaskScaleCount(ActivityOrgQueryRequest request);

    /**
     * 分页查询机构的问卷填写情况详情
     *
     * @author liuqiuyi
     * @date 2025/4/23 15:12
     */
    PageResult<SurveyDetailResponse> pageQuerySurveyDetail(SurveyDetailRequest surveyDetailRequest);

    GroupBaseInfoVO menopauseConsultDoctor(BindDoctorRequest request);

    Long getCityIdByUserAndProject(ActivityRecordPageRequest request);

    List<ActivityProjectScaleRecordEntity> queryScaleRecordByPatientDoctorStatus(Long patientId, Long doctorId, Long scaleId, Integer userType, Integer status, Long projectId, Long orgId);

    void sendGnqScaleResultToMsg(Integer groupType, Long ucPatientId, Long ucDoctorId, Long scaleRecordId, String projectCode);

    ActivityRecordResponse saveDoctorScaleRecord(ActivityProjectScaleRecordPushRequest request);

    Long getProjectScaleRecordResultId(Long scaleId, Long projectId, Long patientId);

    ActivityRecordResponse getUserScaleRecordInfoForPatient(ActivityRecordInfoRequest request);

    void updateScaleGnqResult(UpdatePatientScaleResultMqMsg msg);

    SkipFlagInfoVO commonHandleSkipByBindInfo(Long projectId, Long ucPatientId);

    List<ActivityProjectScaleRecordEntity> queryScaleRecordByProjectIdList(List<Long> projectIdList);

    /**
     * 修复患者量表测评待办信息
     *
     * @param ucUserId
     */
    void repairScaleEvaluationBacklog(Long ucUserId);

    void thirdPartyScaleReminder(ThirdPartyScaleReminderMqMsg msg);

    void dealSendWomenReachMsg(ActivityInnerWomenReachMsgRequest msgRequest);

    void womenReachSendMsg(WomenReachSendPartitionMqMsg msg);

    void sendWomenReachMsgRight(ActivityInnerWomenReachMsgRequest msgRequest);
}
