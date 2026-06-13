package com.naiterui.ehp.bs.doctor.service;

import cn.strong.common.base.Page;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.dto.DoctorCooperationStatusDTO;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.DoctorRequest;
import com.drstrong.health.common.vo.DrOutpatientSimpleVO;
import com.drstrong.health.common.vo.doctor.CareerPermissionVO;
import com.drstrong.health.common.vo.doctor.DoctorCommonVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalMappingVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.cooperation.hospital.model.request.doctor.DoctorListRequest;
import com.drstrong.health.cooperation.hospital.model.response.PageVO;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorHosDepResponse;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorListResponse;
import com.drstrong.health.cooperation.hospital.model.response.hospital.CooperativeHospitalDoctorInformationVO;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyListRequest;
import com.drstrong.health.finance.model.response.policy.DoctorPolicyListResponse;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.naiterui.ehp.bp.bo.doctor.*;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.bo.AppletsDoctorQueryRequest;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigPageDoctorBO;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoCommonDTO;
import com.naiterui.ehp.bs.doctor.enums.DoctorLevelScoreRangeEnum;
import com.naiterui.ehp.bs.doctor.request.DoctorReserveSettingRequest;
import com.naiterui.ehp.bs.doctor.request.DoctorUpdateConsultationTimeRequest;
import com.naiterui.ehp.bs.doctor.vo.*;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IDoctorService {

    /**
     * 用户中心
     * DoctorServiceImpl.getUserCenter()
     *
     * @param doctorId
     *
     * @param type
     * @return
     *
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 2.0.0
     */
    UserCenterVO getUserCenter(Long doctorId) throws BusinessException;

    /**
     * <根据医生ID获取医生信息>
     *
     * @param doctorId
     *
     * @return DoctorVO <医生VO>
     *
     * @Throws 异常信息
     * @History 2015-6-20 下午3:24:22 by guoyongxiang
     */
    DoctorVO getDoctor(Long doctorId, boolean stagingFlag) throws BusinessException;

    /**
     * <修改医生--添加医生擅长和个人简介删除>
     * <详细描述>
     *
     * @param doctor     医生数据
     * @param verifyCode 验证码
     * @param password   密码
     * @param delType    删除参数类型 1擅长2个人简介
     *
     * @throws BusinessException void <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月25日 下午3:55:30 by chenlin
     * 2015年12月10日 下午3:55:30 by chenlin 修改
     */
    void saveDoctor(DoctorParaRequestVO doctor, String verifyCode, String password, Integer delType) throws BusinessException;

    /**
     * <根据医生ID获取医生认证信息>
     * <详细描述>
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException Doctor <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月24日 下午7:24:25 by chenlin
     */
    DoctorAuthVO getDoctorAuthByDoctorId(Long doctorId, boolean stagingFlag) throws BusinessException;

    /**
     * <获取doctor的基本信息，刚注册的医生信息不全>
     * <详细描述>
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException Doctor <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月25日 下午11:40:36 by chenlin
     */
    Doctor getDoctorById(Long doctorId);

    /**
     * <获取doctor的基本信息，刚注册的医生信息不全>
     * <详细描述>
     *
     * @param userId
     *
     * @return
     *
     * @throws BusinessException Doctor <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月25日 下午11:32:09 by chenlin
     */
    Doctor findDoctorByUserId(Long userId);

    /**
     * <根据医生电话,查询医生信息>
     *
     * @param phoneNum
     *
     * @return
     *
     * @throws BusinessException Doctor <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月2日 下午6:37:45 by chenlin
     */
    Doctor getDoctorByPhone(String phoneNum);

    /**
     * 医生端2.0,新注册用户、老用户新版本首登，初始化公告信息
     * IDoctorService.getNewDoctorNotice()
     *
     * @param doctorId
     * @param initType
     *
     * @throws Exception
     * @Date 2016年1月12日
     * @since 2.0.0
     */
    void getNewDoctorNotice(Long doctorId, Integer initType) throws Exception;



    /**
     * 医生个人资料(必填资料)提交
     * IDoctorService.saveDoctorBase()
     *
     * @param doctorParaRequestVO 医生参数vo
     *
     * @throws BusinessException
     * @Date 2016年2月27日
     * @since 2.2.0
     */
    void saveDoctorBase(DoctorParaRequestVO doctorParaRequestVO) throws BusinessException;

    /**
     * 获取医生map(id,实体)
     * IDoctorService.getDoctorMap()
     *
     * @param doctorIds
     *
     * @return
     *
     * @Date 2016年3月24日
     * @since 2.2.1
     */
    Map<Long, Doctor> getDoctorMap(Set<Long> doctorIds);

    /**
     * 获取医生的价格区域id
     *
     * @param doctorId
     *
     * @return
     *
     * @Author fanjiandong
     * @Date 2016年5月4日
     * @since 1.0.0
     */
    Integer getDoctorCityIdById(Long doctorId) throws BusinessException;

    /**
     * 获取医生的区域id
     * IDoctorService.getDoctorAreaId()
     *
     * @param doctorId
     * @param doctor
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年2月26日
     * @since 1.0.0
     */
    Integer getDoctorAreaCityId(Long doctorId, Doctor doctor) throws BusinessException;


    /**
     * 根据医生ID获取医生信息，如果没有查询到医生，或者医生账户被禁用，那么就抛出异常
     *
     * @param doctorId 医生id
     *
     * @return
     *
     * @throws BusinessException 用户不存在和账户状态不正确
     */
    Doctor get(Long doctorId) throws BusinessException;

    /**
     * 更新医生
     *
     * @param doctor 医生
     */
    void update(Doctor doctor);

    /**
     * 内部接口获取医生信息
     *
     * @param doctorId 医生ID
     *
     * @return
     */
    RecomDoctorBO getInnerDoctor(Long doctorId) throws BusinessException;




    void updateAccountStatus(Long doctorId, Integer status, String operator);

    /**
     * 获取医生列表
     *
     * @param doctorIds
     * @return
     * @throws BusinessException
     */
    Map<Long, DoctorBO> getDoctorsByIds(List<Long> doctorIds) throws BusinessException;

    /**
     * 发送病情
     * @param doctorId
     * @param patientId
     */
    void sendPatientSendCondition(Long doctorId,Long patientId);

    /**
     * 授权或关闭授权医助
     * @param authorizeAssistentBO
     */
    Boolean authorizeAssistent(AuthorizeAssistentBO authorizeAssistentBO);

    /**
     * 是否授权医助
     * @param doctorId
     * @return
     */
    Boolean whetherAuthorizeAssistent(Long doctorId) throws BusinessException;

    /**
     * 邀请患者授权医助
     * @param doctorId
     * @param patientId
     */
    void invitePatientAuthorizeAssistant(Long doctorId,Long patientId) throws BusinessException;

    /**
     * 获取医生的所有患者
     * @param doctorId
     */
    List<Long> getDoctorPatient(Long doctorId);

    /**
     * 获取医生工作相关信息，累计患者，诊疗，审核通过处方数
     * @param doctorId
     * @return
     */
    DoctorWorkDetailBO workDetail(Long doctorId) throws BusinessException;

    /**
     * 根据ucId查询doctor
     * @param doctorUcId
     * @return
     */
    Doctor getDoctorByUcId(Long doctorUcId);

    /**
     * 查询doctors
     * @param ucDoctorIds
     * @return
     */
    List<Doctor> getDoctorByUcIds(List<Long> ucDoctorIds);

    /**
     * 查询医生绑定的数量
     * @param doctorId 医生id
     * @return 绑定数
     */
    Long bindingCount(Long doctorId);

    /**
     * 查询医生绑定的bd map
     */
    Map<Long, Long> queryUcUserInfoId(List<Long> doctorIdList);

    /**
     * 获取医生的互联网医院
     *
     * @param doctorId
     * @return
     */
    Integer getDoctorAgencyId(Long doctorId);

    /**
     * 获取医生的互联网医院
     *
     * @param ucUserId
     * @return
     */
    Integer getDoctorAgencyIdByUcUserId(Long ucUserId);

    /**
     * 根据医院 id 或部门 id,获取医生信息
     * @param departmentIdList
     * @param hospitalId
     * @return
     */
    List<CooperativeHospitalDoctorVo> getDoctorByHospitalIdOrDepartmentId(List<Integer> departmentIdList,Integer hospitalId);


    /**
     * 根据AppletsDoctorQueryRequest,获取医生信息
     * @param appletsDoctorQueryRequest
     * @return
     */
    Page<CooperativeHospitalDoctorVo> getDoctorByAppletsDoctorQueryRequest(AppletsDoctorQueryRequest appletsDoctorQueryRequest);

    /**
     * 分页条件查询医生列表
     * @param request
     * @return
     */
    PageVO<DoctorListResponse> doctorPage(DoctorListRequest request);


    /**
     * 通过Ids 获取医生姓名
     * @param ids
     * @return
     */
    List<CooperativeHospitalDoctorInformationVO> getDocByIds(@RequestBody List<Long> ids);

    /**
     * 通过patientId获取关联医生信息
     * @param patientId
     * @return
     */
    List<DoctorHosDepResponse> getByPatientId(Long patientId);

    /**
     * 获取患者在某个医院绑定的医生 id 集合
	 *
	 * @param hospitalId 医院 id
	 * @param patientId 患者 id (注意是客户中心的 id)
	 * @return 医生 id 集合
     * @author liuqiuyi
     * @date 2022/4/12 21:05
     */
    List<Long> getPatientBindDoctorIdByHospitalId(Long patientId, Long hospitalId);

    /**
     * 获取医生和绑定bd信息
     * @param ucDoctorId
     * @return
     */
    BsUserInfo getDoctorBindBd(Long ucDoctorId) throws BusinessException;

    /**
     * 保存预约限号数量
     * @param doctorId
     * @param registerLimit
     */
    void updateRegisterLimit(Long doctorId, Integer registerLimit);

    /**
     * 保存预约挂号开关
     * @param doctorId
     * @param registerLimit
     */
    void updateRegisterFlag(Long doctorId, Integer registerLimit);

    /**
     * 修改线下出诊时间
     * @param request
     */
    void updateConsultationTime(DoctorUpdateConsultationTimeRequest request);

    void saveReserveSetting(DoctorReserveSettingRequest request);

    /**
     * 获取预约开关状态和限号数量
     *
     * @param doctorId
     * @param multiHandleType  null 或者 0 原逻辑  1 处理所有坐诊机构
     * @return
     */
    ReserveFlagAndNumVO getReserveFlagAndNum(Long doctorId, Integer multiHandleType);

    void checkReserve(Long doctorId);

    Boolean checkReserveFlag(Long doctorId);

    List<DrOutpatientSimpleVO> batchCheckReserveFlag(DrOutpatientInfoCommonDTO dto);

    List<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoById(List<Long> doctorIdList);

    BankCardInfoH5VO selectDoctorBankCardInfoByUcUserId(Long ucDoctorId);

    PageResult<Long> getValid(PageRequestDTO pageRequestDTO);

    Boolean isBindMedicalCode(Long doctorId);

    /**
     * 根据医生id 获取所属医院的id和城市信息
     *
     * @author liuqiuyi
     * @date 2023/4/24 17:07
     */
    DoctorCityInfo queryDoctorCityInfoById(Long doctorId, Long ucDoctorId);

    /**
     * 根据医生id 批量获取所属医院的id和城市信息
     *
     * @author liuqiuyi
     * @date 2024/2/20 17:01
     */
    List<DoctorCityInfo> listDoctorCityInfoById(Set<Long> ucDoctorIds);

    /**
     * 获取医生绑定的BD信息
     * @param doctorId
     * @return
     */
    InnerBindBdInfoVO getDoctorBindBdByDoctorId(Long doctorId);

    /**
     * @title 复诊预约优化迭代
     * @description 筛选出诊时间未设置且复诊预约开关未打开的医生id
     * @author liping
     * @create 2023/8/25
     * @version 1.0
     * @param[1] doctorIdList
     * @return List<Long>
     */
    List<Long> filterNoOpenSwitchDoctorIdList(List<Long> doctorIdList);

    PageResult<DoctorPoolVO> getDoctorPoolList(DoctorPoolParam doctorPoolParam);

    PageResult<DoctorPolicyListResponse> getCertifiedDoctorInfoListPage(DoctorPolicyListRequest request);

    List<DoctorPolicyListResponse> getCertifiedDoctorInfoList(DoctorPolicyListRequest request);

    Boolean isOpenReserve(Long doctorId);

    /**
     * 医生服务记录和评价统计
     */
    void serviceRecordAndEvaluationStatistics(String param);

    /**
     * 医生评价统计
     * @param yearMonth
     * @param rangeEnumMap
     * @param doctorIds
     */
    void doctorEvaluationStatist(String yearMonth, Map<Long, DoctorLevelScoreRangeEnum> rangeEnumMap, List<Long> doctorIds);

    /**
     * 医生服务记录统计
     * @param yearMonth
     * @param doctorIds
     */
    void doctorServiceRecordStatist(String yearMonth, List<Long> doctorIds);


    /**
     * 测试统计接口
     * @param doctorId
     * @param level
     */
    void testEvaluationStatistics(Long doctorId, String level, String month) throws BusinessException;

    /**
     * 医生收益提醒
     *
     * @param param
     */
    void doctorSunshineIncomeRemind(String param);


    String updateByDoctorCooperationStatusDTO(DoctorCooperationStatusDTO dto);

    List<DoctorInfoVO> getDoctorInfoByIds(Set<Long> doctorIds);

    List<DoctorInfoVO> getDoctorInfoByName(String name);

    List<ConfigPageDoctorBO> findByCondition(Long realHospitalId, String condition);

    List<DoctorInfoVO> getDoctorInfoByNameV2(DoctorQueryRequest doctorQueryRequest);

    JSONArray getDoctorIdAndNameByHospAndDepart(Long departmentId , Long hospitalId);
    String getHospitalName(Long hospitalId);

    String getDepartmentName(Long departmentId);
    JSONArray selectDoctorInfoById(List<Long> ownerIdList);


    /**
     * 根据ucDoctorId或者 doctorId 查询医生号源配置信息
     * @param ucDoctorId
     * @param doctorId
     * @return
     */
    DoctorHospitalNumberSourceVO queryHospitalNumberSourceSetting(Long ucDoctorId, Long doctorId);

    /**
     * 根据hospitalId 查询医生号源配置信息
     * @param hospitalId
     * @return
     */
    DoctorHospitalNumberSourceVO queryHospitalNumberSourceSettingByHospitalId(Long hospitalId);

    PageResult<DoctorCommonVO> queryDoctorPage(DoctorRequest doctorRequest);

    List<DoctorHospitalMappingVO> queryDoctorHospitalMapping(DoctorHospitalMappingRequest doctorRequest);

    /**
     * 根据医生ID或ucUserId查医生信息
     * @param ucDoctorId
     * @param doctorId
     * @return
     */
    DoctorInfoVO getDoctorByIdOrUcId(Long ucDoctorId, Long doctorId);

    /**
     * 根据医生电话,查询正常的医生数据
     *
     * @param phoneNum
     *
     */
    Doctor getNormalDoctorByPhone(String phoneNum);

    /**
     * 获取医生医院是否推送
     * @return
     * @param ucDoctorId
     */
    Boolean queryHospitalPushFollowup(Long ucDoctorId);

    CareerPermissionVO getCareerPermissionInfo();

    String getCareer(Integer careerType);

}