package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DrTeamMemberMapper extends BaseMapper<DrTeamMember> {

    /**
     * 查找BD绑定的医生所创建的团队
     *
     * @param ids
     * @param bdMemberId
     * @return
     */
    List<Long> selectTeamIdByUserIdAndDoctorIds(@Param("doctorIds") List<Long> ids, @Param("userId") Long bdMemberId);

    List<DrTeamMember> selectByTeamId(@Param("teamId") Long teamId);

    List<DrTeamMember> selectAssistantByTeamId(@Param("teamId") Long teamId);

    List<DrTeamMember> selectByTeamIds(@Param("teamIds") List<Long> teamIds);

    List<DrTeamMember> selectByTeamIdsAndTeamRoles(@Param("teamIds") List<Long> teamIds, @Param("teamRoles") List<Integer> groupRoles);
}
