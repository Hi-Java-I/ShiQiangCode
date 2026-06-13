package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class GenerateResultServiceImpl implements GenerateResultService {
    @Autowired
    private DoctorLabelResultService doctorLabelResultService;
    @Autowired
    private FamousDoctorResultService famousDoctorResultService;
    @Autowired
    private TailDoctorResultService tailDoctorResultService;
    @Autowired
    private WaistDoctorResultService waistDoctorResultService;
    @Autowired
    private HeadDoctorResultService headDoctorResultService;
    @Autowired
    private InactiveDoctorResultService inactiveDoctorResultService;
    @Autowired
    private RecallDoctorResultService recallDoctorResultService;
    @Autowired
    private GunnerDoctorResultService gunnerDoctorResultService;
    @Autowired
    private RunningRateDoctorResultService runningRateDoctorResultService;

    ExecutorService executorService = Executors.newFixedThreadPool(1);

    @Override
    public void generateResult(GenerateResultRequest generateResultRequest) {
        executorService.execute(()->generateHandler(generateResultRequest));
    }

    private void generateHandler(GenerateResultRequest generateResultRequest){
        log.info("开始处理标签结果");
        try {
            TimeUnit.SECONDS.sleep(3);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        List<DlDoctorLabelResultEntity> nowList = new ArrayList<>();
        LabelEnum.DoctorLabelEnum doctorLabelEnum = LabelEnum.DoctorLabelEnum.getTitleEnumByCode(generateResultRequest.getLabelTemplate());
        switch (doctorLabelEnum) {
            case TAIL:
                nowList = tailDoctorResultService.getResultList(generateResultRequest);
                break;
            case WAIST:
                nowList = waistDoctorResultService.getResultList(generateResultRequest);
                break;
            case HEAD:
                nowList = headDoctorResultService.getResultList(generateResultRequest);
                break;
            case FAMOUS:
                nowList = famousDoctorResultService.getResultList(generateResultRequest);
                break;
            case INACTIVE:
                nowList = inactiveDoctorResultService.getResultList(generateResultRequest);
                break;
            case RECALL:
                nowList = recallDoctorResultService.getResultList(generateResultRequest);
                break;
            case GUNNER:
                nowList = gunnerDoctorResultService.getResultList(generateResultRequest);
                break;
            case CONVERSION:
                nowList = runningRateDoctorResultService.getResultList(generateResultRequest);
                break;
            default:
                break;
        }
        if(CollectionUtils.isEmpty(nowList)){
            return;
        }
        doctorLabelResultService.generateDoctorLabelResult(nowList, generateResultRequest.getLabelTemplate());
        log.info("处理标签结果结束");
    }

}
