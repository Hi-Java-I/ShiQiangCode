package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.bo.BsUserDoctorBo;
import com.naiterui.ehp.bs.doctor.domain.BsUserDoctor;
import com.naiterui.ehp.bs.doctor.vo.InnerBindBdInfoVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface BsUserDoctorMapper extends BaseMapper<BsUserDoctor> {

    List<Long> getMyDoctorIds(@Param("businessId") Long businessId);

    @Select("<script>" +
            " select ud.doctor_id as doctorId,ud.business_id as businessId,ui.uc_user_id as ucUserId" +
            " from bs_user_doctor ud inner join bs_user_info ui on ud.business_id=ui.id" +
            " where ud.doctor_id in " +
            "<foreach item='item'  collection='doctorIdList' open='(' separator=',' close=')' >" +
                "#{item}" +
            "</foreach>" +
            "  and ud.ud_status=0"+
            "</script>")
    List<BsUserDoctorBo> queryUcUserInfoId(@Param("doctorIdList") List<Long> doctorIdList);

    @Select("select ui.uc_user_id from bs_user_doctor ud inner join bs_user_info ui " +
            "on ud.business_id=ui.id where ud.doctor_id=#{doctorId} and ud.ud_status=0 and ui.account_status=0")
    Long queryBdByDoctorId(@Param("doctorId") Long doctorId);

    BsUserDoctor getByDoctorId(@Param("doctorId") Long doctorId);

    Long getUcAssistantIdByDoctorId(@Param("doctorId") Long doctorId);

    InnerBindBdInfoVO getDoctorBindBdByDoctorId(@Param("doctorId") Long doctorId);

    List<InnerBindBdInfoVO> getDoctorBindBdByDoctorIds(@Param("doctorIds") List<Long> doctorIds);

}
