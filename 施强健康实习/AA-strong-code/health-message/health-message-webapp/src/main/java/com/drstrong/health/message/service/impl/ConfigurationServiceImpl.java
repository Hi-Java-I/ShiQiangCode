package com.drstrong.health.message.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.message.enums.AnalyzeEnum;
import com.drstrong.health.message.model.response.dto.AnalyzeDTO;
import com.drstrong.health.message.remote.CureConsultFeignPlus;
import com.drstrong.health.message.service.IConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/12/15 11:33
 * @ClassName: ConfigurationServiceImpl
 * @Description : 配置ServiceImpl
 */
@Service
@Slf4j
public class ConfigurationServiceImpl implements IConfigurationService {

    @Resource
    private CureConsultFeignPlus cureConsultFeignPlus;

    @Override
    public AnalyzeDTO analyzeConsultReservationKey(Object consultReservationKey) {
        String consultReservationId = consultReservationKey.toString();
        // 查询咨询问诊信息
        ConsultReservationInfoResponse cureConsult = cureConsultFeignPlus.getConsultReservationInfoByConsultId(Long.valueOf(consultReservationId));
        if (ObjectUtil.isNull(cureConsult)) {
            return null;
        }
        return AnalyzeDTO.builder()
                .businessId(consultReservationId)
                .businessType(AnalyzeEnum.CONSULT_RESERVATION.getCode())
                .doctorId(cureConsult.getDoctorId())
                .build();
    }
}
