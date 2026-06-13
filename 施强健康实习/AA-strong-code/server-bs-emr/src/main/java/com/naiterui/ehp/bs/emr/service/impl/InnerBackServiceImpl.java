package com.naiterui.ehp.bs.emr.service.impl;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.naiterui.ehp.bs.emr.dao.mongo.PatientDiseaseDao;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;

import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.service.InnerBackService;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InnerBackServiceImpl implements InnerBackService {

    @Resource
    private PatientDiseaseDao patientDiseaseDao;

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Resource
    private RedisTemplate<String,Object> redisTemplate;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StartTimeAndEndTime{
       private LocalDateTime startTime;
       private LocalDateTime endTime;
    }
    public static void main(String[] args) {
        List<StartTimeAndEndTime> dateRanges = getDateRangesFrom2020();
        for (StartTimeAndEndTime range : dateRanges) {
            System.out.println(range);
        }
    }

    public static List<StartTimeAndEndTime> getDateRangesFrom2020() {
        List<StartTimeAndEndTime> dateRanges = new ArrayList<>();

        LocalDate currentDate = LocalDate.now();
        LocalDate startDate = LocalDate.of(2020, 1, 1);

        while (startDate.isBefore(currentDate)) {
            YearMonth yearMonth = YearMonth.from(startDate);

            LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth =   yearMonth.atEndOfMonth().atTime(23, 59, 59);

            StartTimeAndEndTime startTimeAndEndTime = new StartTimeAndEndTime(startOfMonth,endOfMonth);

            dateRanges.add(startTimeAndEndTime);

            startDate = startDate.plusMonths(1);
        }

        return dateRanges;
    }

    /**
     db.getCollection('patient_disease').find({
     "diagnosisList": { "$exists": true, "$not": { "$size": 0 } },
     "$or": [
     { "diagnosisList.diagnosisType": 1 },
     { "diagnosisList.diagnosisType": 2 }
     ]
     }, { "_id": 1, "diagnosisList": 1 }).sort({ "createAt": -1 }).skip(your_page * your_pageSize).limit(your_pageSize)
     * 总共 112894 20230906
     */
    @Override
    public Integer fixPatientDisease(LocalDateTime starTimePram, LocalDateTime endTimePram, List<String> ids ,Integer isUpdate) {
        Integer updateCount = 0;
        String key = RandomUtil.randomString(10);
        log.info("random key:{}",key);
        // 自定义时间
        if (starTimePram != null && endTimePram!=null){
            StartTimeAndEndTime startTimeAndEndTime = new StartTimeAndEndTime(starTimePram,endTimePram);
            updateCount+=extracted(startTimeAndEndTime,ids,isUpdate,key);
            return updateCount;
        }
        List<StartTimeAndEndTime> dateRanges = getDateRangesFrom2020();
        for (StartTimeAndEndTime startTimeAndEndTime:dateRanges){
            updateCount+=extracted(startTimeAndEndTime,ids,isUpdate,key);
        }
        return updateCount;
    }

    private Integer extracted(StartTimeAndEndTime startTimeAndEndTime, List<String> ids ,Integer isUpdate, String key) {
        log.info("当前统计时间段 startTimeAndEndTime:{}",JSONObject.toJSONString(startTimeAndEndTime));
        // 获取PatientDisease数据
        List<PatientDisease> list =  patientDiseaseDao.getFixPatientDisease(startTimeAndEndTime.getStartTime(), startTimeAndEndTime.getEndTime(),ids,null,null);
        if (CollectionUtils.isEmpty(list)){
            log.warn("没查到数据 startTimeAndEndTime:{} ids:{}",startTimeAndEndTime,ids);
            return 0;
        }
        List<PatientDisease> patientDiseaseListNeedUpdate = getPatientDisease(list);
        // 存储下数据
        redisTemplate.opsForValue().set("fixPatientDisease:json:"+key+":"+ LocalDateTimeUtil.format(startTimeAndEndTime.getStartTime(),"yyyy-MM-dd"),JSONObject.toJSONString(patientDiseaseListNeedUpdate));
        // 开始更新数据
        log.info("当前需要处理:{}条数据",patientDiseaseListNeedUpdate.size());
        if (CollectionUtils.isNotEmpty((patientDiseaseListNeedUpdate))){
         if (Objects.equals(isUpdate,1) ) {
             patientDiseaseDao.batchUpdateDiagnosisList(patientDiseaseListNeedUpdate);
         }
        }
        log.info("当前统计时间段结束 startTimeAndEndTime:{}",JSONObject.toJSONString(startTimeAndEndTime));
        return patientDiseaseListNeedUpdate.size();
    }


    private  List<PatientDisease>  getPatientDisease(List<PatientDisease> list){
        Set<Long> ids = list.stream()
                .filter(i->CollectionUtils.isNotEmpty(i.getDiagnosisList()))
                .flatMap(patientDisease -> {
                    return Optional.ofNullable(patientDisease.getDiagnosisList()).orElse(Collections.emptyList()).stream().map(PatientDisease.Diagnosis::getDiagnosisId);
                })
                .collect(Collectors.toSet());

        // 获取中医病症数据
        List<ChineseDiagnosisDTO>  chineseDiagnosisDTOS =  recommendFeignClient.selectChineseDiagnosisDTOByIds(ids);
        Set<String> chineseDiagnosisDTOMap = Optional.ofNullable(chineseDiagnosisDTOS).orElse(Collections.emptyList()).stream()
                .map((ChineseDiagnosisDTO chineseDiagnosisDTO) -> chineseDiagnosisDTO.getId()+":"+chineseDiagnosisDTO.getName())
                .collect(Collectors.toSet());

        // 西医病症数据
        List<DrStandardDiagnosisDTO> standardDiagnosisDTOS =  recommendFeignClient.selectDrStandardDiagnosisDTOByIds(ids);
        Set<String> standardDiagnosisDTOMap = Optional.ofNullable(standardDiagnosisDTOS).orElse(Collections.emptyList()).stream()
                .map((DrStandardDiagnosisDTO drStandardDiagnosisDTO) -> drStandardDiagnosisDTO.getId()+":"+drStandardDiagnosisDTO.getName())
                .collect(Collectors.toSet());

        List<PatientDisease> patientDiseaseListNeedUpdate =  new ArrayList<>();
        // 开始遍历
        for (PatientDisease patientDisease : list) {
            if (CollectionUtil.isEmpty(patientDisease.getDiagnosisList())) {
                continue;
            }
            boolean isChange = false;
            for (PatientDisease.Diagnosis diagnosis : patientDisease.getDiagnosisList()) {
                String key = diagnosis.getDiagnosisId() + ":" + diagnosis.getDiagnosisName();
                Integer oldType = diagnosis.getDiagnosisType();
                if (Objects.equals(oldType,3)){
                    continue;
                }
                if (chineseDiagnosisDTOMap.contains(key) && !Objects.equals(oldType,PatientDisease.Diagnosis.CHINESE_DIAGNOSIS)) {
                    isChange = true;
                    diagnosis.setDiagnosisType(PatientDisease.Diagnosis.CHINESE_DIAGNOSIS);
                    continue;
                }
                if (standardDiagnosisDTOMap.contains(key) && !Objects.equals(oldType,PatientDisease.Diagnosis.DIAGNOSIS)) {
                    isChange = true;
                    diagnosis.setDiagnosisType(PatientDisease.Diagnosis.DIAGNOSIS);
                    continue;
                }
            }
            if (isChange) {
                patientDiseaseListNeedUpdate.add(patientDisease);
            }
        }
        return patientDiseaseListNeedUpdate;
    }

}
