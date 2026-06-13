package com.naiterui.ehp.bs.patient.service.impl;

import java.util.Date;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.service.IManageService;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;

/**
 * 后台数据管理业务service
 *

 * @version 2015年10月28日09:59:26 by Gaoll
 * @Description
 * @see
 */
@Service
public class ManageServiceImpl implements IManageService {

    /**
     * 手工删除新患者注册redis缓存数据 IManageService.handleDelayMsg()
     */
    @Override
    public String handleDelayMsg() {

        Set<String> result = PatientCacheUtil.getNewPatientsKeySetFromRedis();
        StringBuilder sb = new StringBuilder("");

        for (String redisKey : result) {
            // 新患者patientId
            String patientId = redisKey.substring(redisKey.lastIndexOf("_") + 1, redisKey.length());
            Map<String, String> parientInfoMap = PatientCacheUtil.getNewPatientInfoFromRedis(redisKey);
            Date ctimeDate = DateUtil.parseStrToDate(parientInfoMap.get("ctime"));
            Date curreDate = DateUtil.parseStrToDate(DateUtil.getCurrentFormatDate());
            // 缓存中新患者数据超过生命周期.remove
            int duration = DateUtil.getTotalDay(ctimeDate, curreDate);
            if (duration > PatientCacheUtil.PATIENT_NEW_USERS_DURARION) {
                sb.append("--redisKey:" + redisKey + ",ctime:" + parientInfoMap.get("ctime"));
                PatientCacheUtil.removeNewPatientInfoFromRedis(Long.parseLong(patientId));
            }
        }

        return sb.toString();
    }

}
