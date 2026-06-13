package com.drstrong.health.datasync.manage;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.manage.sync.recom.*;
import com.drstrong.health.datasync.model.ehp.entity.*;
import com.drstrong.health.datasync.model.hainanehp.entity.*;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.mq.producer.BaseMqMessageHandler;
import com.drstrong.health.datasync.strategy.EhpSyncStrategy;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class RecomAuditLogManage extends BaseTransitionManage<RecomAuditLog>{

    @Resource(name = "cache")
    private Cache<String, Set<Long>> cache;

    @Resource
    private BaseMqMessageHandler baseMqMessageHandler;

    @Value("${health.data.sync.hainan.url.recommend.host}")
    private String hainanRecommendHost;

    @Value("${health.data.sync.hainan.url.prescription}")
    private String prescriptionUrl;

    @Value("${health.data.sync.hainan.url.prescriptionDrug}")
    private String prescriptionDrugUrl;

    @Value("${data.sync.rocketmq.producer.topic.dataHttpDelaySync}")
    public String dataHttpDelayTopic;
    @Override
    public boolean isHainan(RecomAuditLog data, Set<Long> doctorIdSet) {
        return doctorIdSet.contains(data.getDoctorId());

    }

    @Override
    public boolean syncDataByList(List<RecomAuditLog> dataList) {
        for (RecomAuditLog recomAuditLog : dataList){
            // 同步海南覆盖表及copy表
            syncToEhp(recomAuditLog);
            // 过滤出审核通过的数据 通过HTTP请求 海南服务器处方服务 上传监管平台接口  再发延时队列。
            if (Objects.equals(recomAuditLog.getStatus(),RecomAuditLog.CHECKING_STATUS_PASS))
                baseMqMessageHandler.sendDelayMsg(dataHttpDelayTopic,"",3,new SyncDataMessage<>(recomAuditLog));
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private void syncToEhp(RecomAuditLog recomAuditLog){
        EhpSyncStrategy.getResource(RecomAuditLog2HainanRecomAuditLog.class).saveOrUpdateBySource(recomAuditLog);
        List<HaiNanDrMedicationRecom> haiNanDrMedicationRecomList = EhpSyncStrategy.getResource(RecomAuditLog.class, DrMedicationRecom.class, HaiNanDrMedicationRecom.class).saveOrUpdateBySource(recomAuditLog);
        EhpSyncStrategy.getResource(RecomAuditLog.class, Doctor.class, HaiNanDoctor.class).saveOrUpdateBySource(recomAuditLog);
        // 以为海南患者openid 和正式环境的不同 所有这里只新增
        EhpSyncStrategy.getResource(RecomAuditLog.class, Patient.class, HaiNanPatient.class).saveOrUpdateBySource(recomAuditLog);
        EhpSyncStrategy.getResource(RecomAuditLog.class, DrPatientRemarkname.class, HaiNanDrPatientRemarkname.class).saveOrUpdateBySource(recomAuditLog);
        Optional.ofNullable(haiNanDrMedicationRecomList).orElse(Collections.emptyList()).forEach(i->{
            EhpSyncStrategy.getResource(HaiNanDrMedicationRecom.class, CureConsult.class, HaiNanCureConsult.class).saveOrUpdateBySource(i);
        });
        EhpSyncStrategy.getResource(RecomAuditLog.class, DrMedicationRecomInfo.class, HaiNanDrMedicationRecomInfo.class).saveOrUpdateBySource(recomAuditLog);
        EhpSyncStrategy.getResource(RecomAuditLog.class, RecommPrescription.class, HaiNanRecommPrescription.class).saveOrUpdateBySource(recomAuditLog);
        //与处方详情相关
        List<HaiNanDrMedicationRecomDetail> haiNanDrMedicationRecomDetails =  EhpSyncStrategy.getResource(RecomAuditLog.class, DrMedicationRecomDetail.class, HaiNanDrMedicationRecomDetail.class).saveOrUpdateBySource(recomAuditLog);
        List<HaiNanPProduct> haiNanPProducts= new ArrayList<>();
        Optional.ofNullable(haiNanDrMedicationRecomDetails).orElse(Collections.emptyList()).forEach(i->{
            List<HaiNanPProduct> iList = EhpSyncStrategy.getResource(HaiNanDrMedicationRecomDetail.class, PProduct.class, HaiNanPProduct.class).saveOrUpdateBySource(i);
            EhpSyncStrategy.getResource(HaiNanDrMedicationRecomDetail.class, PSku.class, HaiNanPSku.class).saveOrUpdateBySource(i);
            if (!CollectionUtils.isEmpty(iList)) haiNanPProducts.addAll(iList);
        });
        List<HaiNanPMedicine> haiNanPMedicines= new ArrayList<>();
        Optional.ofNullable(haiNanPProducts).orElse(Collections.emptyList()).forEach(i->{
            List<HaiNanPMedicine> iList = EhpSyncStrategy.getResource(HaiNanPProduct.class, PMedicine.class, HaiNanPMedicine.class).saveOrUpdateBySource(i);
            if (!CollectionUtils.isEmpty(iList)) haiNanPMedicines.addAll(iList);
        });
        Optional.ofNullable(haiNanPMedicines).orElse(Collections.emptyList()).forEach(i->{
            EhpSyncStrategy.getResource(HaiNanPMedicine.class, PClassification.class,HaiNanPClassification.class).saveOrUpdateBySource(i);
        });
        EhpSyncStrategy.getResource(RecomAuditLog2HainanRecommPrescription.class).saveOrUpdateBySource(recomAuditLog);
    }

    @Override
    public List<RecomAuditLog> getHaiNanData(List<RecomAuditLog> dataList) {
        List<RecomAuditLog> haiNanDataList = new ArrayList<>();
        Set<Long> doctorIds = cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY);
        dataList.forEach(i -> {
            if (doctorIds!=null && isHainan(i,doctorIds)) {
                haiNanDataList.add(i);
            }
        });
        return haiNanDataList;
    }

    @Override
    public void sendHttpToHm(SyncDataMessage syncDataMessage) {
        String recomId;
        RecomAuditLog recomAuditLog;
        try {
            recomAuditLog = JSONObject.parseObject(JSONObject.toJSONString(syncDataMessage.getData()),RecomAuditLog.class);
            recomId = JSONObject.parseObject(JSONObject.toJSONString(syncDataMessage.getData())).getString("recomId");
        } catch (Exception e) {
            log.error("获取参数失败 message:{} syncDataMessage:{}", e.getMessage(), syncDataMessage);
            return;
        }
        log.info("爱签回调数据同步 recomAuditLog.recomId:{}",recomAuditLog.getRecomId());
        // 再同步一次 处方推荐表数据 保证爱签数据同步
        List list =  EhpSyncStrategy.getResource(RecomAuditLog.class, RecommPrescription.class, HaiNanRecommPrescription.class).saveOrUpdateBySource(recomAuditLog);
        // 如何没有的话重试
        if (CollectionUtil.isEmpty(list)){
            throw new BusinessException("获取爱签回调失败");
        }
        log.info("开始发送处方上传海南监管平台HTTP请求 message:{}", JSONObject.toJSONString(syncDataMessage));
        Map<String , Object> pramMap = new HashMap<>();
        pramMap.put("recomId", recomId);
        String prescriptionResp = HttpUtil.get(hainanRecommendHost + "/haiNan/api/prescription/save", pramMap);
        log.info("处方上传海南监管API平台HTTP相应  prescriptionResp:{}", prescriptionResp);
        if (!Objects.equals((int)JSONUtil.parse(prescriptionResp).getByPath("code"), 0)) {
            throw new BusinessException("处方上传 http请求失败");
        }
        /*String prescriptionResp = HttpUtil.get(hainanRecommendHost + prescriptionUrl, pramMap);
        log.info("处方上传海南监管平台HTTP相应  prescriptionResp:{}", prescriptionResp);
        if (!Objects.equals((int)JSONUtil.parse(prescriptionResp).getByPath("code"), 0)) {
            throw new BusinessException("处方上传 http请求失败");
        }
        String prescriptionDrugResp = HttpUtil.get(hainanRecommendHost + prescriptionDrugUrl, pramMap);
        log.info("处方详情上传海南监管平台HTTP相应  prescriptionResp:{}", prescriptionDrugResp);
        if (!Objects.equals(JSONUtil.parse(prescriptionResp).getByPath("code"), 0)) {
            throw new BusinessException("处方详情上传 http请求失败");
        }*/

    }
}
