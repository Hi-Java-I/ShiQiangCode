package com.naiterui.ehp.bs.patient.mapper;

import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bs.patient.vo.BdGroupMemberInfoVO;
import com.naiterui.ehp.bs.patient.vo.BsUserInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
@Mapper
public interface InnerMapper {
    /**
     * 获取医药代表信息
     * @param doctorId
     */
    GroupMembers selectAuthorizeAssistantInfo(@Param("doctorId") Long doctorId);


    /**
     * 【用户中心】获取医药代表信息
     * @param doctorId
     */
    BsUserInfoVO selectAuthorizeAssistantInfoByUserCenter(@Param("doctorId") Long doctorId);
    /**
     * 获取医药代表信息
     * @param doctorIds
     */
    List<GroupMembers> selectAuthorizeAssistantInfos(@Param("doctorIds") List<Long> doctorIds);

    /**
     * 获取医药代表负责的医生
     * @param assistentId
     * @return
     */
    List<Long> getAssistentDoctorIds(Long assistentId);

    /**
     * 获取医生医助（不关心是否授权）
     * @param doctorId
     * @return
     */
    GroupMembers selectAuthorizeAssistantInfoWithoutStatus(@Param("doctorId") Long doctorId);

    Long selectUserIdByErpId(String erpId);

    /**
     *根据用户中心id获取医助姓名
     * @param ucUserId
     * @return
     */
    BsUserInfoVO selectByUcUserId(@Param("ucUserId")Long ucUserId);

    List<Long> getBoundDoctorByBdId(@Param("bdId") Long bdId);

    List<PatientPoolVO> getBoundDoctorByPatientIds(@Param("patientIds") List<Long> patientIds);

    BdGroupMemberInfoVO getDoctorBindBdBaseInfo(@Param("doctorId") Long doctorId);
}
