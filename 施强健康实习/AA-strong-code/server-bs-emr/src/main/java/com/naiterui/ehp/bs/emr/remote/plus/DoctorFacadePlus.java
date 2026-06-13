package com.naiterui.ehp.bs.emr.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorHospitalVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@Component
@Slf4j
public class DoctorFacadePlus {

    @Resource
    private DoctorFacade doctorFacade;


    public DoctorVO selectByUcDoctorId(Long ucDoctorId) {
        DoctorVO doctorVO = new DoctorVO();
        try {
            log.info("selectByUcDoctorId param:{}", ucDoctorId);
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
            log.info("selectByUcDoctorId result:{}", result);
            doctorVO = result.getData();
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e.toString());
        }
        return doctorVO;
    }

    public DoctorVO selectByDoctorId(Long doctorId) {
        DoctorVO doctorVO = new DoctorVO();
        try {
            log.info("selectByDoctorId param:{}", doctorId);
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            log.info("selectByDoctorId result:{}", result);
            doctorVO = result.getData();
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e.toString());
        }
        return doctorVO;
    }
    /**
     * 根据医生和对接配置类型查医院
     *
     * @param ucDoctorIds
     * @param type
     * @return
     */
    public List<DoctorHospitalVO> queryDoctorMedicalRecordHospital(List<Long> ucDoctorIds, String type) {
        if (CollectionUtil.isEmpty(ucDoctorIds) || StringUtils.isEmpty(type)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<DoctorHospitalVO>> result = doctorFacade.queryDoctorMedicalRecordHospital(ucDoctorIds, type);
            log.info("queryDoctorMedicalRecordHospital,入参ucDoctorIds：{}，type:{} result:{}", ucDoctorIds, type, JSON.toJSONString(result));
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取医生医院对接配置信息失败 e:{}", e.toString());
        }
        return Lists.newArrayList();
    }
}
