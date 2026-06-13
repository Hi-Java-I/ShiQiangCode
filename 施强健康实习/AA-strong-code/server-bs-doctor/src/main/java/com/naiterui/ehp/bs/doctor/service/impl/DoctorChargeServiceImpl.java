package com.naiterui.ehp.bs.doctor.service.impl;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DoctorCharge;
import com.naiterui.ehp.bp.domain.DrChargeConfig;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.IDoctorChargeDao;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dao.IDrChargeConfigDao;
import com.naiterui.ehp.bs.doctor.dao.mongo.DrReserveSettingDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDoctorChargeService;
import com.naiterui.ehp.bs.doctor.service.IDrSerItemsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 收费标准业务接口实现
 *
 * @author Amber
 * @since 1.0.0
 */
@Service
public class DoctorChargeServiceImpl implements IDoctorChargeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorChargeServiceImpl.class);

    @Autowired
    IDoctorChargeDao doctorChargeDao;
    @Autowired
    IDrChargeConfigDao drChargeConfigDao;
    @Autowired
    IDoctorDao doctorDao;
    @Autowired
    IDrSerItemsService drSerItemsService;
    @Autowired
    DrReserveSettingDao drReserveSettingDao;



    @Override
    public void saveCharge(Doctor doctor, int type, Integer charge) throws BusinessException {

        // 获取指定类型服务收费配置数据
        DrChargeConfig chargeConfig = drChargeConfigDao.getChargeConfigByTypeAndTitle(type, doctor.getTitleId() == null ? -1 :
                doctor.getTitleId());
        if (chargeConfig == null) {
            LOGGER.error("charge config is null doctorId {},  type {}, charge {}", doctor, type, charge);
            return;
        }

        // 费用设置不合理
        if (charge < chargeConfig.getMinCharge() || charge > chargeConfig.getMaxCharge()) {
            // 日志 收费超范围
            LOGGER.error("charge is out doctorId {}, type {}, charge {}", doctor, type, charge);
            throw new BusinessException(ExceptionCodes.INVALID_REQUEST);
        }

        // 设置医生收费信息
        DoctorCharge doctorCharge = doctorChargeDao.getDoctorChargeByType(doctor.getId(), type);

        if (doctorCharge == null) {
            // 如果没有收费记录，初始化收费记录,首次开启
            doctorCharge = new DoctorCharge(doctor.getId(), type, charge, chargeConfig.getChargePeriod());
        } else {
            // 只是修改费用信息
            doctorCharge.setCharge(charge);
        }
        // 保存收费信息记录
        doctorChargeDao.saveOrUpdate(doctorCharge);
    }


}
