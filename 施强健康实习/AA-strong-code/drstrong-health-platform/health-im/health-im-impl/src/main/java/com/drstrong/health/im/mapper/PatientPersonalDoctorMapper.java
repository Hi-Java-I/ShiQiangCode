package com.drstrong.health.im.mapper;

import com.drstrong.health.im.domain.dto.UpdateRelationDTO;
import com.drstrong.health.im.domain.entity.PatientPersonalDoctor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
public interface PatientPersonalDoctorMapper extends BaseMapper<PatientPersonalDoctor> {

    void updateRelationBatch(@Param("relationList") List<UpdateRelationDTO> relationList);

    void updateSendBlockBatch(@Param("relationList") List<UpdateRelationDTO> relationList);
}
