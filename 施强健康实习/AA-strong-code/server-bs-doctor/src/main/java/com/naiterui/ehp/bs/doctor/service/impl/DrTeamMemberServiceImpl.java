package com.naiterui.ehp.bs.doctor.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import com.naiterui.ehp.bs.doctor.mapper.DrTeamMemberMapper;
import com.naiterui.ehp.bs.doctor.service.IDrTeamMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 医生团队成员
 *
 * @author xushaohua
 * @date 2021-11-9 13:14:13
 */
@Service
@Slf4j
public class DrTeamMemberServiceImpl extends ServiceImpl<DrTeamMemberMapper, DrTeamMember> implements IDrTeamMemberService {

    @Override
    public List<DoctorTeamMemberResponse> listTeamMemberByTeamId(Long teamId) {
        if (Objects.isNull(teamId)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<DrTeamMember> memberQueryWrapper = Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getTeamId, teamId)
                .eq(DrTeamMember::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(DrTeamMember::getIsDeleted, YesNoEnum.NO.getValue());
        List<DrTeamMember> drTeamMembers = this.list(memberQueryWrapper);
        return drTeamMembers.stream().map(i -> {
            DoctorTeamMemberResponse doctorTeamResponse = new DoctorTeamMemberResponse();
            BeanUtils.copyProperties(i, doctorTeamResponse);
            return doctorTeamResponse;
        }).collect(Collectors.toList());
    }
}