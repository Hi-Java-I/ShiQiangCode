package com.naiterui.ehp.bs.patient.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.DoctorCharge;
import com.naiterui.ehp.bp.domain.DrChargeConfig;
import com.naiterui.ehp.bs.patient.dao.IDoctorChargeDao;
import com.naiterui.ehp.bs.patient.dao.IDrChargeConfigDao;
import com.naiterui.ehp.bs.patient.service.IDoctorChargeService;
import com.naiterui.ehp.bs.patient.utils.constants.StringConstant;
import com.naiterui.ehp.bs.patient.vo.doctor.ServiceVo;

/**
 * 医生诊费设置业务接口实现
 * @author Amber
 * @since 1.0.0
 */
@Service
public class DoctorChargeServiceImpl implements IDoctorChargeService {

    @Autowired
    private IDoctorChargeDao doctorChargeDao;

    @Autowired
    private IDrChargeConfigDao drChargeConfigDao;

    @Override
    public DoctorCharge getDoctorChargeInfo(Long doctorId, int type) {
        return this.doctorChargeDao.getCharge(doctorId, type);
    }

    /**
     * 查询所有服务
     * IDoctorChargeService.getAllDoctorCharge()
     * @Author YongYang
     * @Date 2016年8月2日
     * @since 1.0.0
     * @return
     */
    @Override
    public List<ServiceVo> getAllDoctorCharge() {
        List<ServiceVo> result = new ArrayList<>();
        List<DrChargeConfig> list = this.drChargeConfigDao.findAllDrChargeConfig();
        ServiceVo first_serviceVo = new ServiceVo();
        first_serviceVo.setType(-1);
        first_serviceVo.setName(StringConstant.ALL_SERVICE);
        result.add(first_serviceVo);
        for (DrChargeConfig drChargeConfig : list) {
            Integer type = drChargeConfig.getType();
            ServiceVo serviceVo = new ServiceVo();
            serviceVo.setType(type);
            if (type == DrChargeConfig.TYPE_MESSAGE) {
                serviceVo.setName(StringConstant.MESSAGE_SERVICE);
            } else if (type == DrChargeConfig.TYPE_VIDEO) {
                serviceVo.setName(StringConstant.VIDEO_SERVICE);
            } else {
                serviceVo.setName(StringConstant.PHONE_SERVICE);
            }
            result.add(serviceVo);
        }
        return result;
    }
}
