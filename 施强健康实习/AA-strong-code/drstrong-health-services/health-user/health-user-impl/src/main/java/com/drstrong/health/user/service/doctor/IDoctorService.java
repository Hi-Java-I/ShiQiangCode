package com.drstrong.health.user.service.doctor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.BankCardInfoDTO;
import com.drstrong.health.user.dto.DoctorUpdatePinyinDTO;
import com.drstrong.health.user.dto.request.DoctorTeamChatRecordRequest;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.response.DoctorContractUserInfoResponse;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.vo.DoctorTeamChatRecordResponse;
import com.drstrong.health.user.vo.StatusVO;
import com.drstrong.health.user.vo.doctor.*;

import java.util.List;
import java.util.Map;

/**
 * @author Mars
 * @description
 * @date 2021-09-01 22:23:02
 */
public interface IDoctorService extends IService<DoctorEntity> {

    /**
     * 根据dr_login中的id获取医生信息
     */
    DoctorEntity getDoctorByUserId(String userId);

    DoctorEntity getDoctorByPhone(String phone);


    /**
     * 通过doctorId获取用户中心的医生id
     */
    Long getUcDoctorIdByDoctorId(Long doctorId);

    /**
     * 通过用户中心的医生id获取业务医生id
     */
    Long getDoctorIdByUcDoctorId(Long ucDoctorId);

    /**
     * 通过用户中心的医生id集合获取map ucDoctorId -> doctorId
     */
    Map<Long,Long> getDoctorIdsByUcDoctorIds(List<Long> ucDoctorIds);

    /**
     * 通过用户中心的医生id获取业务医生
     */
    DoctorEntity getDoctorByUcUserId(Long ucDoctorId);

    Result<List<DoctorVO>> selectByUcUserIds(List<Long> ucUserIdList);

    Map<Long, Long> getDoctorIdAndUcDoctorIdMap();

    void resetUcUserData();

    Result<List<DoctorVO>> selectByIds(List<Long> doctorIds);

    Result<List<PartDoctorVO>> selectByDoctorName(String doctorName, Long ucAssistantId);

    DoctorVO selectByUcUserIdAndAccountStatus(Long ucUserId, Integer accountStatus);

    List<Long> getUcDoctorIdListByDoctorIdAndName(Long doctorId, String doctorName);

    List<Long> selectUcUserIDsByIds(List<Long> doctorIds);

    Map<String, List<Long>> selectDoctorUcUserIDsByIdCard(List<String> idCardList);

    List<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoByUcUserIds(List<Long> ucUserIdList);

    BankCardInfoDTO getBankCardInfo(Long doctorId);

    Result<List<DoctorCityVO>> getCityList();

    Result<List<DoctorDepartmentVO>> getDepartmentList();

    List<DoctorDepartmentVO> getDepartmentListNew(Integer careerType);

    List<StatusVO> getCareerTypeList();

    Result<PageResult<SearchDoctorResult>>  searchDoctor(SearchDoctorRequest request);

    DoctorContractUserInfoResponse selectDoctorContractUserInfoByUcUserId(Long ucUserId);

    DoctorVO queryDoctorByIdOrUcUserId(Long doctorId, Long ucDoctorId);

    Map<Long, DoctorVO> selectMapByUcUserIds(List<Long> ucUserIdList);

    List<DoctorVO> selectByDoctorNameAndUcIdList(NameAndUcIdListResponse response);

    List<ActivityCMSDoctorResponse> selectCMSDoctorSimpleUserInfoByUcUserIds(List<Long> ucUserIdList);

    DoctorVO queryDoctorInfoByPhone(String phone);

    List<DoctorVO> queryDoctorInfoListByPhoneList(List<String> phoneList);

    void updatePinyin(DoctorUpdatePinyinDTO request);

    DoctorTeamChatRecordResponse doctorTeamChatRecordTime(DoctorTeamChatRecordRequest request);

    DoctorTeamVestResponse doctorTeamVest(DoctorTeamVestRequest request);

    List<DoctorTeamVestResponse> batchDoctorTeamVest(List<DoctorTeamVestRequest> requests);

    List<DoctorVO> queryDoctorByContent(String content);

    /**
     * 获取医生对接门诊病历的医院
     * @param ucDoctorIds  医生ucUserId
     * @param type  门诊病历
     * @return  对接门诊病历医生医院信息
     */
    List<DoctorHospitalVO> queryDoctorMedicalRecordHospital(List<Long> ucDoctorIds, String type);

    /**
     * 获取不同科室下的医生人数
     *
     * @param departmentIdList 科室ID列表
     * @return 科室对应医生人数Map
     */
    Map<Long, Long> countDoctorsByDepartmentIds(List<Long> departmentIdList);
}

