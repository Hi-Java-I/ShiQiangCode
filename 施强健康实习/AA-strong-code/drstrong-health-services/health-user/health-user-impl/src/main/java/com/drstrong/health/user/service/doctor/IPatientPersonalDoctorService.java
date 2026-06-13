package com.drstrong.health.user.service.doctor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UcBindDoctorInfoDTO;
import com.drstrong.health.user.entity.PatientPersonalDoctor;
import com.drstrong.health.user.vo.patientpersiondoctor.PatientPersonDoctorVO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
public interface IPatientPersonalDoctorService extends IService<PatientPersonalDoctor> {

    PatientPersonalDoctorDTO selectDoctorAndPatientRelation(Long ucPatientId, Long ucDoctorId);


    UcBindDoctorInfoDTO selectDoctorAndPatientRelationSource(Long ucPatientId, Integer page, Integer size);

    List<PatientPersonalDoctorDTO> selectPatientBindingUnConsult(LocalDateTime createTime);

    List<PatientPersonalDoctorDTO> selectPatientBindingByUcPatientIds(List<Long> ucPatientIds);

    /**
     * 根据患者ID校验是否绑定医生
     *
     * @param ucPatientIdList
     * @return
     */
    Map<Long, List<PatientPersonalDoctorDTO>> checkBindByUcPatientIds(List<Long> ucPatientIdList);

    /**
     * 查询患者绑定医生
     * @param ucPatientId   患者ucUserId
     * @param ucDoctorId    医生ucUserId
     * @return  医患绑定信息
     */
    List<PatientPersonDoctorVO> queryPatientPersonAuthList(Long ucPatientId, Long ucDoctorId);
}
