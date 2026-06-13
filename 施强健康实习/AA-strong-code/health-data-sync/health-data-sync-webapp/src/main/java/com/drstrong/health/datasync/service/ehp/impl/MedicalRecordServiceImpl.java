package com.drstrong.health.datasync.service.ehp.impl;

import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.model.ehp.mongo.MedicalRecord;
import com.drstrong.health.datasync.service.ehp.MedicalRecordService;
import com.drstrong.health.datasync.service.ehp.mongo.MedicalRecordMongoService;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanMedicalRecordMongoService;
import com.drstrong.health.datasync.utils.DateUtil;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class MedicalRecordServiceImpl implements MedicalRecordService {

    @Resource(name = "cache")
    private Cache<String, Set<Long>> cache;

    @Autowired
    private MedicalRecordMongoService medicalRecordMongoService;

    @Autowired
    private HaiNanMedicalRecordMongoService haiNanMedicalRecordMongoService;

    @Override
    public void syncEhpMedicalRecordToHaiNan() {
        Set<Long> doctorIds = cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY);
        if (CollectionUtils.isNotEmpty(doctorIds)) {
            Date startTime = DateUtil.getFiveMinuteBeforTime();
            List<MedicalRecord> medicalRecords = medicalRecordMongoService.queryMedicalRecordByUcDoctorIds(new ArrayList<>(doctorIds), startTime);
            if (CollectionUtils.isNotEmpty(medicalRecords)) {
                haiNanMedicalRecordMongoService.saveOrUpdateMedicalRecord(medicalRecords);
            }
            log.info("定时任务同步病历数:{}", medicalRecords.size());
        }
    }
}
