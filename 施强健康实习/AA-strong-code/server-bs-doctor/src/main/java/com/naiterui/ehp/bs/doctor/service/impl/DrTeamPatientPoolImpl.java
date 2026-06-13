package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.DrTeamPatientPool;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bs.doctor.mapper.DrTeamPatientPoolMapper;
import com.naiterui.ehp.bs.doctor.service.IDrTeamPatientPoolService;
import com.naiterui.ehp.bs.doctor.vo.DrTeamVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DrTeamPatientPoolImpl extends ServiceImpl<DrTeamPatientPoolMapper, DrTeamPatientPool> implements IDrTeamPatientPoolService {


    @Override
    public boolean patientExistDoctorTeam(Long ucPatientId) {
        return this.baseMapper.getJoinDrTeamCountByUcPatientId(ucPatientId) > 0;
    }

    @Override
    public List<DrTeamVO> patientJoinDoctorTeamList(Long ucPatientId) {
        return this.baseMapper.patientJoinDoctorTeamList(ucPatientId);
    }

    @Override
    public boolean patientJoinDoctorTeam(Long ucPatientId, Long teamId) {
        try {
            Wrapper<DrTeamPatientPool> wrapper = Wrappers.<DrTeamPatientPool>lambdaQuery()
                    .eq(DrTeamPatientPool::getUcPatientId, ucPatientId)
                    .eq(DrTeamPatientPool::getTeamId, teamId)
                    .eq(DrTeamPatientPool::getDelFlag, DelFlagEnum.NO.getValue());

            List<DrTeamPatientPool> result = this.list(wrapper);

            if (CollUtil.isEmpty(result)) {
                DrTeamPatientPool drTeamPatientPool = new DrTeamPatientPool();
                drTeamPatientPool.setTeamId(teamId);
                drTeamPatientPool.setUcPatientId(ucPatientId);
                drTeamPatientPool.setChangedBy(ucPatientId);
                drTeamPatientPool.setChangedBy(ucPatientId);
                drTeamPatientPool.setDelFlag(YesNoEnum.NO.getValue());
                save(drTeamPatientPool);
            }
            return true;
        } catch (Exception e) {
            log.error("患者加入医生团队失败", e);
            return false;
        }
    }
}
