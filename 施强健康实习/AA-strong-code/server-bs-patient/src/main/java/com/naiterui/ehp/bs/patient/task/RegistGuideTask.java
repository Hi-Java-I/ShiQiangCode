package com.naiterui.ehp.bs.patient.task;

import java.util.Date;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;

/**
 * 患者端Redis数据任务类 <P>File name : RegistGuideTask.java </P> <P>Author : Gaoll </P>
 * <P>Date : 2015年9月25日 </P>
 */
@Component("registGuideTask")
public class RegistGuideTask {

    private static Logger logger = LoggerFactory.getLogger(RegistGuideTask.class);

    /**
     * 移除Redis缓存中，新注册未完善资料 超期患者info/key RegistGuideTask.handleDelayMsg()<BR>
     * <P>Author : Gaoll </P> <P>Date : 2015年9月25日 </P>
     * @return
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void handleDelayMsg() {

        logger.info("[RegistGuideTask] -- START");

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
        logger.info("[RegistGuideTask] -- remove data:" + sb.toString());
        logger.info("[RegistGuideTask] -- END");
    }
}
