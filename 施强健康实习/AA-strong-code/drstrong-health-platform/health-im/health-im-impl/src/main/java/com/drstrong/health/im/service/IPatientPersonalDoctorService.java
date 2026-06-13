package com.drstrong.health.im.service;

import com.drstrong.health.im.domain.dto.UpdateRelationDTO;
import com.drstrong.health.im.domain.entity.PatientPersonalDoctor;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
public interface IPatientPersonalDoctorService extends IService<PatientPersonalDoctor> {

    /**
     * 批量更新
     * @param successDtos
     */
    void updateRelationBatch(List<UpdateRelationDTO> successDtos);

    /**
     * 批量更新创建群聊成功 禁言失败的数据
     * @param halfSuccessDtos
     */
    void updateSendBlockBatch(List<UpdateRelationDTO> halfSuccessDtos);
}
