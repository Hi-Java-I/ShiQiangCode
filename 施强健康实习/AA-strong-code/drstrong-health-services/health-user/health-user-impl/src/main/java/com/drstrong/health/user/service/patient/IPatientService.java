package com.drstrong.health.user.service.patient;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.user.dto.PatientBaseInfoDTO;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.dto.request.PatientBaseParam;
import com.drstrong.health.user.dto.request.QueryPatientReq;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.patient.LastUseDoctorRequest;
import com.drstrong.health.user.dto.response.DoctorStudioVO;
import com.drstrong.health.user.dto.response.FindDoctorTitleVO;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import com.drstrong.health.user.vo.patient.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:07:45
 */
public interface IPatientService extends IService<PatientEntity> {

    IPage<PatientEntity> queryPage(Page<PatientEntity> page, QueryWrapper<PatientEntity> queryWrapper);
    void batchSaveUnionId2(Integer agencyId, Integer size, Integer cancel) throws InterruptedException;

    /**
     * 患者获取个人信息
     * @return
     */
    Result getPatientBaseInfo();

    /**
     * 患者保存个人信息
     * @param patientBaseParam
     * @return
     */
    Result saveBaseInfo(PatientBaseParam patientBaseParam);

    /**
     * 患者认证
     * @param patientBaseParam
     * @return
     */
    Result patientVerified(PatientBaseParam patientBaseParam);

    void improveInformation(ImproveInformationRequest improveInformationRequest);

    void improveInformationNoBirthday(ImproveInformationRequest improveInformationRequest);

    void improveInformationFromProfile(ImproveInformationRequest improveInformationRequest);

    Result<List<PatientVO>> selectByUcUserIds(List<Long> ucUserId);

    /**
     * 通过patientId获取用户中心的患者id
     */
    Long getUcPatientIdByPatientId(Long patientId);

    /**
     * 通过用户中心的患者id、所属机构id获取patientId列表
     */
    List<Long> getPatientIdsByUcPatientIdAndAgencyId(Long ucPatientId, Integer agencyId);

    /**
     * 通过用户中心的患者id获取患者用户信息列表
     */
    List<SimplePatientVO> getPatientsByUcPatientId(Long ucPatientId);

    List<PatientEntity> selectByUcUserId(Long ucUserId);

    /**
     * 获取患者id   如果有2个取桐庐  该逻辑已失效
     * v2.2.0修改为：如果有2个优先取医患关联关系表中的 如果都有再优先取海南
     * @param ucPatientId
     * @param doctorUcId
     * @return
     */
    Long getPatientId(Long ucPatientId, Long doctorUcId);

    Map<Long, Long> getPatientIdAndUcPatientIdMap();

    /**
     * 根据患者id获取患者信息
     * @param patientIds
     * @return
     */
    Result<List<PatientVO>> selectByPatientIds(List<Long> patientIds);

    /**
     * 批量根据患者id获取患者用户中心id
     * @param patientIds
     * @return
     */
    Result<List<PatientIdVO>> selectUcPatientIdsByPatientIds(List<Long> patientIds);

    void resetUcUserData();

    void updateUcUserIdByUcUser();

    Map<String, Long> getWxUnionIdAndUcUserIdMap();

    Result<Void> updatePatientBaseInfo(PatientBaseInfoDTO baseInfoDTO);

    Result<PatientVO> selectOneByUcUserId(Long ucUserId);

    Result<PatientIdCardVO> selectByIdCardUnEncrypt(String idCard);

    Result<PatientVO> selectOneById(Long patientId);

    List<Long> getUcPatientIdListByPatientIdAndName(Long patientId, String patientName);

    Result<List<PatientBaseInfoDTO>> getByDoctorIdAndName(Long doctorId, String patientName);

    /**
     * 通过患者姓名(nikeName)(uc_user_id)模糊查询
     * @param name 模糊查询姓名
     * @return ucUserID
     */
    Result<List<Long>> selectUcUserIdByLikeName(String name);

    Result<PatientIdCardVO> selectByUcUserIdUnEncrypt(Long ucUserId);

    Boolean isImprovedInformation(Long ucUserId);

    void readFollowPage();

    Result<List<PatientVO>> selectByUnionIds(List<String> unionIdList);

    Result<List<PatientVO>> selectPatientUnBindingDoctorByDate(LocalDateTime createTime);

    Result<List<CureConsultPatientDateVO>> selectConsultUnRecommend(LocalDateTime createTime);
    /**
     * 查询患者信息
     * @param id
     * @return
     */
    PatientVO selectPatientById(Long id);

    /**
     * 健管帮助患者实名认证
     * @param patientBaseParam
     * @return
     */
    Result patientRealVerified(PatientBaseParam patientBaseParam);

    /**
     * 获取患者信息
     * @param id
     * @return
     */
    PatientVO selectPatientInfoById(Long id);

    /**
     * 患者活动信息
     *
     * @return
     */
    Result<PatientActivityInfoVO> getPatientActivityInfo(Long ucUserId);

    Result<Void> saveLastUseDoctor(LastUseDoctorRequest request);

    Result<DoctorStudioVO> getDoctorWork();

    Result<SkipFlagInfoVO> getSkipInfo(Long projectId);

    /**
     * 根据患者ucId和名称进行查询
     *
     * @return
     */
    List<PatientVO> selectUcUserIdByLikeNameAndUcId(NameAndUcIdListResponse response);

    FindDoctorTitleVO getFindDoctorBanner();


    /**
     * 根据患者手机号匹配新老患者
     *
     * @param request
     * @return
     */
    Map<String, OldOrNewPatientVO> matchOldOrNewPatientMapByPhoneList(OldOrNewPatientRequest request);

    /**
     * 根据手机号查询患者信息
     *
     * @param phones
     * @return
     */
    List<PatientIdCardVO> getPatientInfoByPhones(List<String> phones);

    /**
     * 根据手机号查询患者信息
     *
     * @param phone
     * @return
     */
    PatientVO selectPatientInfoByPhone(String phone);

    Result<List<PatientBaseInfoDTO>> getDoctorNameByKey(Long doctorId, String key);

    Result<ActivityManageInfoResponse> getWomenProjectJoinInfo();


    List<PatientVO> queryPatientByParame(QueryPatientReq queryPatientReq);

    PatientEntity getPatientByUcUserId(Long ucPatientId);
}

