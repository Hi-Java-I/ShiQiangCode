package com.naiterui.ehp.bs.doctor.mapper;



import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.vo.team.DoctorTeamDataRequest;
import com.drstrong.health.common.vo.team.DoctorTeamPatientRequest;
import com.drstrong.health.common.vo.team.DoctorTeamPatientResponse;
import com.naiterui.ehp.bp.domain.DrTeam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface DrTeamMapper  extends BaseMapper<DrTeam> {



    /**
     * 悲观锁
     * @param teamId
     * @return
     */
    DrTeam selectOneDrTeam(Long teamId);


    /**
     * 判断是否加入其他团队
     * @param memberId
     * @param teamId
     * @return
     */
    Integer judgeIsJoin(@Param("memberId")Long memberId, @Param("teamId")String teamId);

    String getLeaderName(@Param("memberId")Long memberId, @Param("teamId")String teamId);

    /**
     * 根据用户Id获取团队数据
     *
     * @param teamId
     * @param doctorId
     * @return
     */
    DrTeam selectByUserId( @Param("doctorId") Long doctorId,@Param("teamId")Long teamId,@Param("memberType")Long memberType);

    /**
     * 根据用户Id获取团队数据
     *
     * @param teamId
     * @param doctorId
     * @return
     */
    DrTeam selectByUserIdAndTeamId(@Param("doctorId") Long doctorId, @Param("teamId") Long teamId, @Param("verificationIdentity") Integer verificationIdentity);

    /**
     * 获取加入的团队（不包括自己创建的）
     *
     * @param ucUserId
     * @return {@link List}<{@link DrTeam}>
     */
    List<DrTeam> getJoinedTeam(@Param("ucUserId") Long ucUserId);

    /**
     * 获取加入的团队（不包括自己创建的）
     *
     * @param ucUserId
     * @return {@link List}<{@link DrTeam}>
     */
    IPage<DrTeam> getJoinedTeamPage(Page<?> page, @Param("ucUserId") Long ucUserId);


    /**
     * 根据医生id查询团队id
     *
     * @param doctorId
     * @return
     */
    Long getTeamIdByDoctorId( @Param("doctorId") Long doctorId);

    IPage<Long> getTeamIdByLeaderIdAndName(Page<Long>page, @Param("leaderId") Long leaderId, @Param("leaderName") String leaderName);

    IPage<DoctorTeamPatientResponse> selectDoctorTeamPatientList(Page<?> page, @Param("request") DoctorTeamPatientRequest request);

    List<DrTeam> getByUcDoctorIdAndMemberType(@Param("ucDoctorId") Long ucDoctorId, @Param("memberTypes") List<Integer> memberType);

}
