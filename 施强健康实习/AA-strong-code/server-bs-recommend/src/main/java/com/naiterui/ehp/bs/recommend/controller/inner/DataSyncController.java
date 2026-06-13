package com.naiterui.ehp.bs.recommend.controller.inner;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.prescription.AddInstanceRelationDTO;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.util.SerialNumberUtil;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.vo.SyncRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/inner/DataSyncController")
@Slf4j
public class DataSyncController {

    @Resource
    private PrescriptionInstanceRelationMapper  prescriptionInstanceRelationMapper;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;


    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;


    @Resource
    private PrescriptionRecommendMapper prescriptionRecommendMapper;


    @Value("${DataSyncController.stop:0}")
    private Integer stop;

    @Value("${DataSyncController.pageSize:100}")
    private Integer pageSize;

    @Autowired
    private RecomUtil recomUtil;


    @PostMapping("/getRecomActivityInfoMapByRecomIds")
    public void getRecomActivityInfoMapByRecomIds(@RequestBody SyncRequest request) {
        // Capture the start time
        long startTime = System.currentTimeMillis();
        Integer count =  prescriptionInstanceRelationMapper.getRecommendHistoryCount(request);
        log.info("当前需要处理:{}",count);
        int pageNum = 1; // 初始页码
        int pageSize = this.pageSize; // 每页的数据量

        boolean hasData = true;
        while (hasData && stop.equals(0)) {
            Page<MedicationRecom> medicationRecomPage = new Page<>(pageNum, pageSize);
            IPage<MedicationRecom> pageResult = prescriptionInstanceRelationMapper.getRecommendHistor(request, medicationRecomPage);
            log.info("当前处理第剩余:{}",pageResult.getTotal());
            List<MedicationRecom> currentData = pageResult.getRecords();

            List<PrescriptionInstanceRelation> newDataList = new ArrayList<>();
            for (MedicationRecom currentDatum : currentData) {
                newDataList.addAll(getDataList(currentDatum));
            }
            if (CollectionUtils.isNotEmpty(newDataList)){
                prescriptionInstanceRelationService.saveBatch(newDataList);
            }
            hasData = pageResult.getTotal() > pageSize; // 判断当前页是否有数据
        }
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        System.out.println("Method getDataList duration in seconds: " + duration/1000);
    }


    public List<PrescriptionInstanceRelation> getDataList(MedicationRecom drMedicationRecom){

        if (Objects.isNull(drMedicationRecom.getPrescriptionSn())) return new ArrayList<>();
        List<PrescriptionInstanceRelation>  list = new ArrayList<>();
        // TOTO 张振武 生成父亲实例
        PrescriptionInstanceRelation father = new PrescriptionInstanceRelation();
        String parentInstanceSn = SerialNumberUtil.genDataProcessingNumber(PropertyValueConstants.RECOMMEND_PRESCRIPTION_SN_PRE, 0, drMedicationRecom.getCreatedAt());
        father.setInstanceId(-1L);
        father.setInstanceSn(parentInstanceSn);
        father.setInstanceType(PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        father.setInstanceBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        father.setPrescriptionSn(drMedicationRecom.getPrescriptionSn());
        father.setDoctorId(drMedicationRecom.getDoctorId());
        father.setUcDoctorId(drMedicationRecom.getUcDoctorId());
        father.setPatientId(drMedicationRecom.getPatientId());
        father.setUcPatientId(drMedicationRecom.getUcPatientId());
        father.setModifyState(drMedicationRecom.getIsModify());
        father.setSendState(drMedicationRecom.getForceRecom());
        father.setInstanceNum(1);
        father.setBuyState(drMedicationRecom.getStatus());
        father.setPostsaleState((int)drMedicationRecom.getRefundStatus());
        father.setAgencyId(drMedicationRecom.getAgencyId());
        father.setVersion(-3);

        // 处理就诊人
        recomUtil.doHandlePatientProfileId(drMedicationRecom, father);

        list.add(father);

        PrescriptionInstanceRelation son = new PrescriptionInstanceRelation();
        son.setInstanceId(drMedicationRecom.getId());
        son.setInstanceSn(drMedicationRecom.getSerialNumber());
        son.setInstanceType(drMedicationRecom.getRecomType());
        son.setInstanceBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        son.setPrescriptionSn(drMedicationRecom.getPrescriptionSn());
        son.setParentSn(parentInstanceSn);
        son.setDoctorId(drMedicationRecom.getDoctorId());
        son.setPatientId(drMedicationRecom.getPatientId());
        son.setUcDoctorId(drMedicationRecom.getUcDoctorId());
        son.setUcPatientId(drMedicationRecom.getUcPatientId());
        son.setModifyState(drMedicationRecom.getIsModify());

        // 处理就诊人
        recomUtil.doHandlePatientProfileId(drMedicationRecom, son);

        if (drMedicationRecom.getForceRecom() == 0) {
            son.setSendState(0);
        } else if (drMedicationRecom.getForceRecom() == 1 || drMedicationRecom.getForceRecom() == 2) {
            son.setSendState(1);
        }
        son.setInstanceNum(1);
        Integer status = drMedicationRecom.getStatus();
        if (status == null || status == 0 || status == 2 || status == 4 || status == 14) {
            son.setBuyState(0);
        } else if (status == 3) {
            son.setBuyState(1);
        } else if (status == 1) {
            son.setBuyState(2);
        }
        son.setPostsaleState((int)drMedicationRecom.getRefundStatus());
        son.setCreatedAt(LocalDateTimeUtil.of(drMedicationRecom.getCreatedAt()));
        son.setChangedAt(LocalDateTimeUtil.of(drMedicationRecom.getCreatedAt()));
        son.setChangedBy(0L); // If this is intentional
        son.setDelFlag(0); // As specified in SQL
        son.setVersion(-2);
        list.add(son);
        return list;
    }




}
