package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.doctor.constants.DBName;
import com.naiterui.ehp.bs.doctor.vo.DrTeamDataVO;
import com.naiterui.ehp.bs.doctor.vo.DrTeamMemberVO;
import com.naiterui.ehp.bs.doctor.vo.DrTeamVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


@Mapper
@DS(DBName.ANALYSE)
public interface DataAnalyMapper  {


    /**
     * 开团后患者数
     * @return
     * @param createdAt
     * @param doctorId
     * @param monthFirstDay
     * @param type
     */
    Integer selectPatientCount(@Param("date") Date createdAt, @Param("doctorId") Long doctorId, @Param("monthFirstDay") String monthFirstDay, @Param("type")Integer type);


    /**
     * 开团后患者数
     * @return
     * @param createdAt
     * @param doctorId
     * @param monthFirstDay
     * @param type
     */
    DrTeamVO selectRecommendCount(@Param("date") Date createdAt, @Param("doctorId") Long doctorId, @Param("monthFirstDay") String monthFirstDay, @Param("type")Integer type);


    /**
     * 开团后咨询数
     * @return
     * @param createdAt
     * @param doctorId
     * @param monthFirstDay
     * @param type
     */
    Integer selectIterviewCount(@Param("date") Date createdAt, @Param("doctorId") Long doctorId, @Param("monthFirstDay") String monthFirstDay, @Param("type")Integer type);


    /**
     * 获取团队数据
     * @param id
     * @param date
     * @param type
     * @return
     */
    DrTeamVO selectTeamData(@Param("teamId") Long id, @Param("date") String date,@Param("type")  Integer type);

    /**
     * 获取团员数据
     * @param teamId
     * @param date
     * @param type
     * @param teamId
     * @return
     */
    DrTeamMemberVO selectTeamMemberData(@Param("teamId") Long teamId, @Param("date") String date, @Param("type") Integer type, @Param("memberId") Long memberId);

    /**
     * 团队数据对应医生列表
     * @param teamId
     * @param type
     * @param month
     * @param datatype
     * @return
     */
    List<DrTeamDataVO> teamDataDoctorList(@Param("teamId") Long teamId, @Param("datatype") Integer datatype, @Param("date")String month,@Param("type") Integer type);

    /**
     * 获取当月处方数
     * @param monthFirstDay
     * @param doctorId
     * @return
     */
    Integer getRecommendCount(@Param("monthFirstDay")String monthFirstDay,@Param("doctorId")  Long doctorId);

}
