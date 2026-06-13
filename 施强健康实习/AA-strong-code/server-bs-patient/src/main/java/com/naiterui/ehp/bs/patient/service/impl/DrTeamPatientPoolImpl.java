package com.naiterui.ehp.bs.patient.service.impl;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.DrTeamPatientPool;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.mapper.DrTeamPatientPoolMapper;
import com.naiterui.ehp.bs.patient.service.IDrTeamPatientPoolService;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamInfoVO;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;


@Service
@Slf4j
public class DrTeamPatientPoolImpl extends ServiceImpl<DrTeamPatientPoolMapper, DrTeamPatientPool> implements IDrTeamPatientPoolService {

    @Override
    public PageVO<DrTeamVO> patientJoinDoctorTeamList(Long ucPatientId, PageParamVO paramVO) {
        Page<DrTeamVO> drTeamVOPage = this.baseMapper.patientJoinDoctorTeamList(ucPatientId, new Page<>(paramVO.getPage(), paramVO.getNum()));
        return PageVO.newBuilder()
                .totalCount((int) drTeamVOPage.getTotal())
                .pageSize((int) drTeamVOPage.getSize())
                .pageNo((int) drTeamVOPage.getCurrent())
                .result(drTeamVOPage.getRecords()).build();
    }

    @Override
    public DrTeamInfoVO getDoctorTeamInfoByTeamIdAndUcPatientId(Long teamId, Long ucPatientId) {
        Wrapper<DrTeamPatientPool> wrapper = Wrappers.<DrTeamPatientPool>lambdaQuery()
                .eq(DrTeamPatientPool::getUcPatientId, ucPatientId)
                .eq(DrTeamPatientPool::getTeamId, teamId)
                .in(DrTeamPatientPool::getDelFlag, DelFlagEnum.NO.getValue());
        if(this.count(wrapper) <= 0){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未加入该团队!");
        }
        DrTeamInfoVO drTeamInfoVO = baseMapper.getDoctorTeamInfoByTeamIdAndUcPatientId(teamId, ucPatientId);
        return drTeamInfoVO;
    }

    @Override
    public List<Long> getDoctorTeamMemberUcId(Long teamId) {
        return baseMapper.getDoctorTeamMemberUcId(teamId);
    }
}
