package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.user.dto.SearchDoctorDTO;
import com.naiterui.ehp.bs.cms.modules.user.dto.SearchDoctorQueryDTO;
import com.naiterui.ehp.bs.cms.modules.user.entity.Doctor;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorBaseInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorPageVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.LicenceVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordAgencyVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.ReocrdUserBaseInfoVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@DS(DsName.EHP)
@Repository
public interface DoctorMapper extends BaseMapper<Doctor> {
    @Transactional(readOnly = true)
    DoctorBaseInfoVO getById(@Param("doctorId") Long doctorId);

    @Transactional(readOnly = true)
    Page<DoctorPageVO> getPage(@Param("page") IPage<DoctorPageVO> page, @Param("ew") Wrapper<DoctorPageVO> entityWrapper);

    @Transactional(readOnly = true)
    List<DoctorBaseInfoVO> getByPatientId(@Param("patientId") Long patientId);

    @Transactional(readOnly = true)
    ReocrdUserBaseInfoVO getReocrdUserBaseInfo(@Param("doctorId") Long doctorId);

    /**
     * 查看要上传监管的医生是否符合要求
     * @param doctorIdList
     * @param health
     * @param educationCode
     * @param status
     * @return
     */
    @Transactional(readOnly = true)
    List<Long> checkUploadDoctor(@Param("doctorIdList")List<Long> doctorIdList, @Param("health")String health, @Param("educationCode")Integer educationCode,@Param("status")Integer status);

    /**
     * 查看不符合要求的医生姓名
     * @param doctorIdList
     * @return
     */
    @Transactional(readOnly = true)
    List<String> selectUserName(@Param("doctorIdList")List<Long> doctorIdList);

    /**
     * 获取医生互联网医院，取最新的
     * @param doctorId
     * @return
     */
    @Transactional(readOnly = true)
    RecordAgencyVO selectRecordRelation(@Param("doctorId") Long doctorId);

    /**
     *
     * @param doctorId
     * @return
     */
    @Transactional(readOnly = true)
    RecordAgencyVO getDocotAgencyRelation(@Param("doctorId") Long doctorId);

    /**
     * 获取指定的医生数据
     * @return
     */
    @Transactional(readOnly = true)
    List<DoctorVO> findList(@Param("ew") Wrapper<Doctor> entityWrapper);

    Long getDoctorUcUserIdById(@Param("doctorId") Long doctorId);

    Set<Long> getDoctorUcUserIdsByList(@Param("doctorIdList") Set<Long> doctorIdSet);

    DoctorInfoDTO getDoctorInfoById(@Param("doctorId") Long doctorId);

    List<DoctorInfoDTO> getDoctorInfoByIdList(@Param("doctorIdList") List<Long> doctorIdList);

    List<DoctorInfoDTO> getDoctorNameByIdList(@Param("doctorIdList") List<Long> doctorIdList);

    List<DoctorInfoDTO> getDdIds(@Param("doctorIds")List<Long> doctorIds);

    DoctorInfoDTO getDdId(@Param("doctorId")Long doctorId);

    List<Long> selectDoctorIdByErpId(@Param("erpId")String erpId);

    List<LicenceVO> getIdCardExpireMapByDoctorIdentityCardExpireDayList(@Param("doctorIdentityCardExpireDayList") List<Integer> doctorIdentityCardExpireDayList);

    IPage<SearchDoctorDTO> searchDoctorByCityInfo(Page<?> page, @Param("query") SearchDoctorQueryDTO query);

    List<UserQueryResponse> selectByUcUserIds(@Param("ucUserIds") List<Integer> ucUserIds);

    List<DoctorInfoVO> queryDoctorInfoByUcIds(@Param("ucUserIds") List<Long> ucUserIds);

    Long getIdByUcUserId(@Param("ucUserId")Long ucUserId);

    List<DoctorBaseInfoVO> getDoctorBaseInfos(@Param("doctorIds") List<Long> doctorIds);
}

