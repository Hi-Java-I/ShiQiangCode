package com.naiterui.ehp.bs.doctor.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import com.naiterui.ehp.bs.doctor.mapper.DrTeamMapper;
import com.naiterui.ehp.bs.doctor.mapper.DrTeamMemberMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DrTeamImpl extends ServiceImpl<DrTeamMemberMapper, DrTeamMember> {
}
