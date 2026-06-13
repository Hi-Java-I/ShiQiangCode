package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.im.domain.dto.UpdateRelationDTO;
import com.drstrong.health.im.domain.entity.PatientPersonalDoctor;
import com.drstrong.health.im.mapper.PatientPersonalDoctorMapper;
import com.drstrong.health.im.service.IPatientPersonalDoctorService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
@Service
public class PatientPersonalDoctorServiceImpl extends ServiceImpl<PatientPersonalDoctorMapper, PatientPersonalDoctor> implements IPatientPersonalDoctorService {

    @Override
    public void updateRelationBatch(List<UpdateRelationDTO> successDtos) {
        this.baseMapper.updateRelationBatch(successDtos);
    }

    @Override
    public void updateSendBlockBatch(List<UpdateRelationDTO> halfSuccessDtos) {
        this.baseMapper.updateSendBlockBatch(halfSuccessDtos);
    }
}
