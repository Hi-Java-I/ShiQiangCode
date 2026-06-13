package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.model.dto.FollowupFeedbackPlanSendDTO;
import com.drstrong.health.assistant.model.dto.ThirdPartyCallBackSendDTO;
import com.drstrong.health.assistant.model.request.BacklogDoctorTeamConsultRequest;
import com.drstrong.health.assistant.model.request.BacklogRequest;
import com.drstrong.health.assistant.model.request.InvalidHealthTaskBacklogRequest;
import com.drstrong.health.assistant.model.response.BacklogExtVO;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogCountStatisticsVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogDoctorConsultVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogDoctorTeamConsultVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.OtherBacklogReq;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.common.response.doctorassistant.BacklogCategoryTypeVO;
import com.drstrong.health.common.response.doctorassistant.DoctorWorkbenchBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.OtherBacklogInfoVO;
import org.springframework.web.bind.annotation.RequestParam;
import com.drstrong.health.common.mq.BacklogMqMsg;

import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 待办日程表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2022-06-30
 */
public interface IBacklogService extends IService<BacklogEntity> {

    /**
     * 医生待办列表
     *
     * @param backlogRequest
     * @return
     */
    Result<PageResult<BacklogVO>> doctorBacklogList(BacklogRequest backlogRequest);

    /**
     * 医生数统计
     *
     * @param ucDoctorId
     * @return
     */
    Result<Integer> doctorBacklogCount(Long ucDoctorId);

    /**
     * 医生待办数统计,包括超时和未超时
     *
     * @param ucDoctorId 医生用户中心id
     * @return {@link Result}<{@link BacklogCountStatisticsVO}>
     */
    Result<BacklogCountStatisticsVO> doctorBacklogCountStatistics(Long ucDoctorId);

    Result<Void> doctorBacklogRepair();

    Result<Void> repairBusinessTypeRemark();

    void closeBacklog(Long backlogId);

    void invalidBacklog(FollowupFeedbackPlanSendDTO dto);

    /**
     * 失效三方调用健康接口生成的医生待办
     */
    void invalidThirdPartyHealthTaskBacklogJob(String param);

    /**
     * 失效三方调用健康接口生成的医生待办（CMS端待办开关）
     */
    void invalidThirdPartyHealthTaskBacklogForCms(InvalidHealthTaskBacklogRequest request);

    DoctorWorkbenchBacklogInfoVO workbenchHomepage(Long ucUserId);

    List<BacklogVO> doctorBacklogInfo(QueryDoctorBacklogReq queryDoctorBacklogReq);

    PageResult<BacklogVO> pageQueryDoctorBacklogInfo(QueryDoctorBacklogReq queryDoctorBacklogReq);

    PageResult<BacklogVO> pageQueryDoctorBacklogInfoV2(QueryDoctorBacklogReq queryDoctorBacklogReq);

    PageResult<OtherBacklogInfoVO> workbenchOtherBacklogInfo(OtherBacklogReq otherBacklogReq);

    BacklogVO getNextBackLogInfo(Integer bussinessType, Long previousBackLogId);

    List<String> getBackLogByDate(Integer businessType, Integer backlogStatus, String startDateStr, String endDateStr) throws ParseException;

    Long getNextBackLogBussinessId(Integer bussinessType, Long previousBussinessId);

    List<BacklogCategoryTypeVO> getBacklogCategoryTypeEnumList();

    BacklogDoctorTeamConsultVO getBacklogDoctorTeamConsultById(Long backlogId);

    BacklogDoctorConsultVO processPendingConsult(BacklogDoctorTeamConsultRequest request);

    void invalidDoctorTeamConsultBacklog(FollowupFeedbackPlanSendDTO dto);

    void refreshDoctorTasks(BacklogMqMsg message);

    BacklogExtVO getNextBackLogInfoExt(Integer bussinessType, Long previousBackLogId);
}
