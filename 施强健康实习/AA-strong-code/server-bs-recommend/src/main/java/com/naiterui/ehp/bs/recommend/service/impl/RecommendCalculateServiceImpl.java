package com.naiterui.ehp.bs.recommend.service.impl;

import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.mapper.SpecialDataConfigurationMapper;
import com.naiterui.ehp.bs.recommend.service.IRecommendCalculateService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.vo.RecommendInfoVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/9/11
 */
@Service
public class RecommendCalculateServiceImpl implements IRecommendCalculateService {

    @Resource
    private SpecialDataConfigurationMapper specialDataConfigurationMapper;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IDrHealthPrescriptionDao healthPrescriptionDao;

    @Resource
    private IMedicationRecomDao medicationRecomDao;

    @Override
    public List<String> getBusinessByScene(String businessScene) {
        return specialDataConfigurationMapper.getBusinessByScene(businessScene);
    }

    @Override
    public Map<Long, RecommendInfoVO> getRecommendInfoByBusinessIds(List<Long> businessIds) {
        Map<Long, RecommendInfoVO> result = new HashMap<>();
        for (Long businessId : businessIds) {
            RecommendInfoVO recommendInfoVO = new RecommendInfoVO();
            recommendInfoVO.setDrHealthPrescription(healthPrescriptionDao.getHealthRecomById(businessId));
            recommendInfoVO.setMedicationRecom(medicationRecomDao.getMedicationRecomById(businessId));
            recommendInfoVO.setPrescriptionInstanceRelation(instanceRelationService.queryByInstanceId(businessId));
            result.put(businessId, recommendInfoVO);
        }
        return result;
    }
}
