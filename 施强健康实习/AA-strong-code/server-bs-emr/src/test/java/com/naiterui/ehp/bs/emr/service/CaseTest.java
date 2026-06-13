package com.naiterui.ehp.bs.emr.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.log.LogContentDTO;
import com.naiterui.ehp.bs.emr.dao.mongo.DrRecordDao;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

/**
 * @Author zkp
 * @Date 2022/6/18 15:45
 **/

@Slf4j
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
public class CaseTest {



    @Autowired
    DrRecordDao drRecordDao;

    @Test
    public void getMedicationRecord(){
        List<MedicalRecord> medicalRecordList = drRecordDao.queryMedicalRecordListPatientMerge(9L, 6023927L, 1, 100, 2);
        log.info("入参 caseType={}", 2);
        medicalRecordList.forEach(medicalRecord -> {
            log.info("查询结果：caseType={}", medicalRecord.getCaseType());
        });
    }




    @Test
    public void testJson(){
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .logType(HealthArchivesOperateTypeEnum.OFFLINE_CASE.getLogType())
                .operation(HealthLogConstant.ACTION_UPLOAD + HealthLogConstant.CONTENT_OFFLINE_CASE)
                .diagnosisName("感冒").build();
        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });
        log.info("map：{}", parseObject);
    }

}
