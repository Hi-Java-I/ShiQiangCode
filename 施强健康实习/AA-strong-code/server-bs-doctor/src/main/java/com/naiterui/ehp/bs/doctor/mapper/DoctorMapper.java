package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.cooperation.hospital.model.request.doctor.DoctorListRequest;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorListResponse;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyListRequest;
import com.drstrong.health.finance.model.response.policy.DoctorPolicyListResponse;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bs.doctor.dto.DoctorIdCardDTO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoH5VO;
import com.naiterui.ehp.bs.doctor.vo.CooperativeHospitalDoctorVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

    Doctor getDoctorByPhone(@EncryptField @Param("phoneNum") String phoneNum);


    /**
     * 医生列表-查询所有医生
     * @param departmentList
     * @param hospitalId
     * @param doctorName
     * @param titleId
     * @param doctorIds
     * @return
     */
    List<CooperativeHospitalDoctorVo> getDoctorByAppletsDoctorQueryRequestComprehensiveSorting(List<Integer> departmentList, Integer hospitalId, String doctorName,Integer titleId,List<Long> doctorIds);





    /**
     * 分页条件查询医生列表
     */
    Page<DoctorListResponse> doctorPage( @Param("request") DoctorListRequest request, Page<DoctorListResponse> page);


    /**
     * 按医院以及科室批量查询医生信息
     * @param departmentIdList
     * @param hospitalId
     * @return
     */
    List<CooperativeHospitalDoctorVo> getDoctorByHospitalIdOrDepartmentId(List<Integer> departmentIdList, Integer hospitalId);


    List<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoById(@Param("doctorIdList") List<Long> doctorIdList);


    List<DoctorIdCardDTO> checkIdCardExist(@Param("idCardIdList") List<String> idCardIdList, @Param("doctorId") Long doctorId);

    BankCardInfoH5VO selectDoctorBankCardInfoByUcUserId(@Param("ucDoctorId") Long ucDoctorId);

    List<DoctorInfoVO> queryCooperationHospitalDoctorInfo(@Param("doctorIds") List<Long> doctorIds);

    List<Doctor> queryByHospitalIdAndDepartmentId(@Param("hospitalId") Long hospitalId, @Param("departmentId") Long departmentId);

    Long verifyDoctorIdentityCard(@Param("doctorId") Long doctorId);

    List<Doctor> selectByIds(@Param("doctorIds") List<Long> doctorIds);

    IPage<DoctorPoolVO> getDoctorPoolList(Page<?> page, @Param("doctorPoolParam") DoctorPoolParam doctorPoolParam);

    IPage<DoctorPolicyListResponse> getCertifiedDoctorInfoList(Page<DoctorPolicyListResponse> page, @Param("request") DoctorPolicyListRequest request);

    List<DoctorPolicyListResponse> getCertifiedDoctorInfoList(@Param("request") DoctorPolicyListRequest request);

    List<DoctorPoolVO> getBoundPatientNumByDoctorIds(@Param("doctorIds") List<Long> doctorIds);

    List<Long> getBoundDoctorByUcPatientId(@Param("ucPatientId") Long ucPatientId);

    List<DoctorInfoVO> getUcDoctorIdsByDoctorIds(@Param("doctorIds") List<Long> doctorIds);

    /**
     * 获取所有关闭授权医助的医生id
     * @return
     */
    List<Long> getAllDoctorCloseAuthorizeAssistant();

    IPage<Long> findPatientPageByDoctorId(Page<Object> objectPage, @Param("doctorId") Long doctorId, @Param("patientSearchKey") String patientSearchKey, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("projectId") Long projectId, @Param("onlySearchCompleteInfo") Boolean onlySearchCompleteInfo);

    List<Long> findProjectIdByPatientAndDoctor(@Param("doctorId") Long doctorId);

    List<ActivityManageInfoResponse> findDoctorJoinProjectInfo(@Param("ucDoctorId") Long ucDoctorId);

    List<ActivityManageInfoResponse> findPatientJoinProjectInfo(@Param("ucDoctorId") Long ucDoctorId);

    List<Long> findPatientIdByProjectId(@Param("projectId") Long projectId, @Param("projectIds") List<Long> projectIds,@Param("ucDoctorId") Long ucDoctorId);

    /**
     * 根据医生ID查询关联的机构ID
     * @param doctorId 医生ID
     * @return 机构ID列表
     */
    List<DoctorInfoVO> selectAgencyIdByDoctorId(@Param("doctorId") Long doctorId);

    IPage<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndRegisterTimeV2(Page<Object> objectPage, @Param("startDate") Date startDate, @Param("endDate") Date endDate, @Param("doctorId") Long doctorId, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("projectId") Long projectId, @Param("onlySearchCompleteInfo") Boolean onlySearchCompleteInfo);

    Doctor selectByUcId(@Param("ucDoctorId") Long ucDoctorId);

}