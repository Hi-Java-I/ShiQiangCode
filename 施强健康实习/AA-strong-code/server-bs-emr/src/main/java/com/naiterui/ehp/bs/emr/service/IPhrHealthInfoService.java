package com.naiterui.ehp.bs.emr.service;

import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.emr.dto.HealthInfoDTO;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrHealthInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.emr.vo.health.DiseaseHistoryVO;
import com.naiterui.ehp.bs.emr.vo.health.HealthInfoVO;
import com.naiterui.ehp.bs.emr.vo.health.PartPatientVO;
import com.naiterui.ehp.bs.emr.vo.health.PatientHealthInfoVO;

import java.util.List;

/**
 * <p>
 * 患者健康信息 服务类
 * </p>
 *
 * @author zws
 * @since 2022-04-08
 */
public interface IPhrHealthInfoService extends IService<PhrHealthInfo> {


    /**
     * 获取患者健康档案信息
     */
    HealthInfoVO getPatientHealthInfo(Long ucPatientId);


    /**
     * 获取患者健康档案信息
     *
     * @param ucPatientId
     * @return {@link HealthInfoVO}
     * @author lx
     * @date 2022/4/20 14:31
     */
    CommonResponse<HealthInfoVO> getPatientHealthInfoDetail(Long ucPatientId);

    /**
     * 保存健康档案
     *
     * @param healthInfoDTO
     * @return {@link Integer}
     * @author lx
     * @date 2022/4/20 14:32
     */
    CommonResponse<Long> saveOrUpdatePatientHealthInfo(HealthInfoDTO healthInfoDTO);

    /**
     * 医助获取疾病史列表接口
     *
     * @param ucPatientId
     * @return {@link List< DiseaseHistoryVO>}
     * @author lx
     * @date 2022/4/20 17:23
     */
    CommonResponse<List<DiseaseHistoryVO>> listDiseaseHistory(Long ucPatientId);

    /**
     * 获取患者信息
     *
     * @param ucPatientId
     * @return {@link Integer}
     * @author lx
     * @date 2022/4/20 14:32
     */
    CommonResponse<PartPatientVO> getPatientInfo(Long ucPatientId);

    /**
     * 获取患者健康档案信息
     *
     * @param ucPatientId
     * @return {@link HealthInfoVO}
     */
    CommonResponse<PatientHealthInfoVO> getPatientHealthInfoDetailByUcPatientId(String ucPatientId);


    void sendPatientHealthInfo(Long ucPatientId, String groupId);

}
