package com.naiterui.ehp.bs.doctor.service;


import cn.strong.common.base.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorTeamRequest;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.vo.team.*;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dto.AssistantDrTeamDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorInTeamTimeDTO;
import com.naiterui.ehp.bs.doctor.dto.DrTeamDTO;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorTeamDataResponse;
import com.naiterui.ehp.bs.doctor.request.DoctorInTeamTimeListRequest;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.team.DoctorTeamMemberV3VO;
import com.naiterui.ehp.bs.doctor.vo.team.MyJoinedTeamVO;
import com.naiterui.ehp.bs.doctor.vo.team.MyRelatedTeamVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
* 医生团队
*
* @author lyc
* @date 2021-08-23 14:35:48
*/

public interface IDrTeamService extends IService<DrTeam> {

    /**
     * 新增医生团队
     * @param drTeamDT
     * @param doctorId
     */
    String addOrUpdate(DrTeamDTO drTeamDT, Long doctorId) throws BusinessException;

    Result addOrUpdateV3(DrTeamDTO drTeamDTO, Long doctorId, Integer doctorTeamType);

    /**
     * 创建或者编辑医生团队 @Since 2025-5-14 更年期项目
     *
     * @param drTeamDTO
     * @param doctorId
     * @return
     */
    Result addOrUpdateDoctorTeam(DrTeamDTO drTeamDTO, Long doctorId);

    /**
     * 和我相关团队：我加入的和我创建的
     *
     * @return {@link Result}<{@link List}<{@link MyRelatedTeamVO}>>
     */
    Result<List<MyRelatedTeamVO>> myRelatedTeam(boolean sharePermission);

    /**
     * 我加入的团队
     * @return
     */
    PageResult<MyJoinedTeamVO> myJoinedTeam(Integer current, Integer size);

    /**
     * 医生团队头像上传
     * @param doctorId
     * @param file
     * @return
     */
    String uploadFile(Long doctorId, MultipartFile file) throws BusinessException;

    /**
     * 医生自己团队详情
     * @param doctorId
     * @param type
     * @return
     */
    DrTeamVO teamDetail(Long doctorId, Integer type);

    /**
     * 医生加入团队
     * @param doctorId
     * @param teamId
     * @return
     */
    DrTeamVO joinTeam(Long doctorId, String teamId,Integer type,Integer isNeedApproval) throws BusinessException;


    Result<DrTeamVO> joinTeamV3(Long memberId, String teamId, Integer type, Integer isNeedApproval) throws BusinessException;


    /**
     * 自己加入的团队详情
     * @param doctorId

     * @return
     */
    DrTeamVO joinedTeamDetail(Long doctorId,Long teamId);

    DrTeamVO joinedTeamDetailByAssistant(Long userId, Long teamId, Integer verificationIdentity);


    /**
     * 成员信息列表
     *
     * @param id
     * @param pageNo
     * @param teamId
     * @param type
     * @return
     */
    List<DrTeamMemberVO> memberList(Long id, Integer pageNo, Integer teamId,Integer type);


    DoctorTeamMemberV3VO memberListV3(Long id, Integer pageNo, Integer teamId, Integer type, String searchName);

    /**
     * 成员详情
     *
     * @param id
     * @param type
     * @param teamId
     * @return
     */
    DrTeamMemberVO memberDetail(Long id, Integer type, Long teamId, Integer memberType, Long userId);


    DrTeamMemberVO memberGroupDetail(String memberId, Long groupId, Integer type, Integer memberType, Long userId);

    /**
     * 被移除团队
     * @param memberId
     * @param teamId
     * @param userType
     */
    void removeMember( Long userId, Integer userType,Long memberId, Integer memberType, Long teamId) throws BusinessException;


    Result removeMemberV3( Long userId, Integer userType,Long memberId, Integer memberType, Long teamId) throws BusinessException;


    Result<Void> setManager(Integer action, Long memberId, Long teamId, Integer override) throws BusinessException;

    /**
     * 处理入团申请
     * @param noticeId
     * @param result
     * @param groupId
     * @param type
     * @param userId
     */
    void handleApply(Integer noticeId, Integer result, String groupId, Integer type, Long userId) throws BusinessException;

    Result handleApplyV3(Long noticeId, Integer result, String groupId, Integer type, Long userId) throws BusinessException;

    /**
     * 医生解散团队
     * @param doctorId
     * @param teamId
     */
    void dismissTeam(Long doctorId, Long teamId) throws BusinessException;

    /**
     * 团队通知列表
     * @param ucUserId
     * @param userType
     */
    PageResult<GroupNoticeVO> pageMyNotice(Long ucUserId, Integer userType, Integer current, Integer size);

    /**
     * 主动退群
     * @param teamId
     * @param memberId
     * @param memberType
     */
    void exitGroup(Long memberId, Long teamId, Integer memberType) throws BusinessException;


    Result exitGroupV3(Long memberId, Long teamId, Integer memberType) throws BusinessException;

    /**
     * 未读消息数量
     * @param doctorId
     * @return
     */
    DrTeamNoReadCountVO unReadMessageCount(Long doctorId);

    /**
     * 团队数据对应医生列表
     * @param teamId
     * @param type
     * @param datatype
     * @return
     */
    List<DrTeamDataVO> teamDataDoctorList(Long teamId, Integer datatype,Integer type);

    /**
     * 获取BD群ID
     * @param memberId
     * @param doctorIds
     * @return
     */
    List<Long> getBdTeamIds(Long memberId, List<Long> doctorIds);

    /**
     * 通知变更已读
     * @param noticeIds
     * @return
     */
    void makeNoticeReadByIds(List<Long> noticeIds);

    /**
     * 通知全部已读
     */
    void makeNoticeAllRead();

    /**
     * 医生入团不需要审批
     * @param teamId
     * @param doctorId
     */
    DrTeamVO joinTeamWithoutApproval(Long doctorId, String teamId) throws BusinessException;


    Result joinTeamWithoutApprovalV3(Long doctorId, String teamId) throws BusinessException;


    /**
     * 查询医助的所有医生团队列表
     * @param userId
     * @param assistantDrTeamDTO
     */
    List<AssistantDrTeamVO> getMyDoctorTeamList(Long userId, AssistantDrTeamDTO assistantDrTeamDTO);

    TeamDataResponse getTeamData(DoctorTeamDataRequest doctorTeamDataRequest);

    List<DoctorTeamDataResponse> getTeamDataInfoDetail(DoctorTeamDataRequest doctorTeamDataRequest);

    TeamDataDetailResponse getTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest);

    List<DrugListResponse> getDrugList(DoctorDrugRequest doctorDrugRequest);

    DrugDoctorListResponse getDrugDoctorListBySkuId(DoctorDrugRequest doctorDrugRequest);

    MyDataResponse getMyData(DoctorTeamDataRequest doctorTeamDataRequest);

    TeamDataInfoListResponse getMyDataDetail(DoctorTeamDataRequest doctorTeamDataRequest);

    /**销售端调用 */

    /**
     * 暂弃
     */
    AllTeamDataByByAssistantResponse getAllTeamDataByDoctorIds(TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest);

    /**
     * 暂弃
     */
    TeamDataInfoListByAssistant getTeamDataByTeamId(TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest);

    TeamDataByAssistantResponse getTeamDataByAssistant(Long teamId);

    DrugDoctorListByAssistantResponse getDrugDoctorListAndTrendBySkuId(DoctorDrugRequest doctorDrugRequest);

    DrugDoctorListByAssistantResponse getDrugXdfListAndTrendBySkuCode(DoctorDrugRequest doctorDrugRequest);


    /**
     * 获取是否自己的团队
     * @param userId
     * @param assistantDrTeamDTO
     * @return
     */
    List<AssistantDrTeamVO> getMyTeamList(Long userId, AssistantDrTeamDTO assistantDrTeamDTO);

    List<DrTeam> getTeamList(List<Long> doctorIds);

    List<DoctorInTeamTimeDTO> getDoctorInTeamTimeList(DoctorInTeamTimeListRequest doctorInTeamTimeListRequest);

    /**
     * 获取团队名称
     * @param teamId
     * @return
     */
    String getTeamNameById(Long teamId);


    /**
     * 获取团队邀请患者二维码
     * @param teamId
     * @return
     */
    String getTeamSpreadCode(Long teamId, Long doctorId);


    /**
     * 不能查询出 上级专家
     *
     * @param doctorId
     * @return
     */
    Long getTeamIdByDoctorId(Long doctorId);

    PageResult<TeamAndTeamLeadInfoResponse> getTeamIdByLeaderIdAndName(Long leaderId, String leaderName,Integer pageNo,Integer pageSize);

    DoctorTeamDetailResponse getTeamByTeamId(Long teamId);

    /**
     * 根据id查询 不过滤已解散的团队   只过滤删除的团队
     *
     * @param teamIds
     * @return
     */
    List<DoctorTeamDetailResponse> listTeamInfos(List<Long> teamIds);

    PageResult<DoctorTeamPatientResponse> listDoctorTeamPatient(DoctorTeamPatientRequest request);

    PageResult<DoctorTeamDetailResponse> listDoctorTeam(DoctorTeamRequest request);

    String addInstructor(DoctorTeamAddInstructorRequest request);

    String initDoctorTeamAffiliation(String request);

    DoctorTeamDataInfoResponse getDoctorTeamDataInfo(DoctorTeamDataRequest doctorTeamDataRequest);

    DoctorTeamDataDetailResponse getDoctorTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest);

    TeamIndicatorsAllResponse getNewDoctorTeamDataInfo(DoctorTeamDataRequest doctorTeamDataRequest);

    List<TeamIndicatorsDetailResponse> getNewDoctorTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest);

    Page<DoctorTeamCureConsultResponse> doctorTeamCureConsultList(DoctorTeamCommonRequest request);

    Page<DoctorTeamScaleResponse> doctorTeamScaleList(DoctorTeamCommonRequest request);

    Page<DoctorTeamRecommendResponse> doctorTeamRecommendList(DoctorTeamCommonRequest request);

    Page<DoctorTeamPatientCaseResponse> doctorTeamPatientCaseList(DoctorTeamCommonRequest request);
}