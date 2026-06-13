package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalLogDO;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.CooperationHospitalLogDTO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalLogFacade;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalLogService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author zhangwenshe
 * 日志记录
 */
@Component
public class CooperationHospitalLogFacadeImpl implements CooperationHospitalLogFacade {

    @Resource
    private CooperationHospitalLogService cooperationHospitalLogService;

    @Override
    public CooperationHospitalLogDO recordLog(CooperationHospitalLogDTO cooperationHospitalLogDTO) {
        if (!this.checkCooperationHospitalLogDTO(cooperationHospitalLogDTO)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        CooperationHospitalLogDO cooperationHospitalLogDO = new CooperationHospitalLogDO();
        BeanUtil.copyProperties(cooperationHospitalLogDTO, cooperationHospitalLogDO, CopyOptions.create().ignoreError().ignoreNullValue());
        cooperationHospitalLogDO.setOptStr(Objects.nonNull(cooperationHospitalLogDTO.getOptData()) ? JSON.toJSONString(cooperationHospitalLogDTO.getOptData()) : null);
        cooperationHospitalLogService.save(cooperationHospitalLogDO);
        return cooperationHospitalLogDO;
    }

    /**
     * 校验参数
     */
    private boolean checkCooperationHospitalLogDTO(CooperationHospitalLogDTO cooperationHospitalLogDTO) {
        if (Objects.isNull(cooperationHospitalLogDTO)) {
            return false;
        }

        return !Objects.isNull(cooperationHospitalLogDTO.getRealHospitalId()) && !Objects.isNull(cooperationHospitalLogDTO.getConfigType())
                && !Objects.isNull(cooperationHospitalLogDTO.getOptType()) && !Objects.isNull(cooperationHospitalLogDTO.getCreatedBy());
    }
}
