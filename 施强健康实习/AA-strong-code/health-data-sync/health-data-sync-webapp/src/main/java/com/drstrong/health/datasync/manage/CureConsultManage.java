package com.drstrong.health.datasync.manage;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.manage.sync.cure.CureConsult2HaiNanCureConsult;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.ehp.mongo.ChatRecord;
import com.drstrong.health.datasync.model.ehp.mongo.ImGroup;
import com.drstrong.health.datasync.model.ehp.mongo.MedicalRecord;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPatient;
import com.drstrong.health.datasync.model.hainanehp.mongo.HaiNanImGroup;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.mq.producer.BaseMqMessageHandler;
import com.drstrong.health.datasync.service.ehp.mongo.IChatRecordMongoService;
import com.drstrong.health.datasync.service.ehp.mongo.ImGroupMongoService;
import com.drstrong.health.datasync.service.ehp.mongo.MedicalRecordMongoService;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanIChatRecordMongoService;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanImGroupMongoService;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanMedicalRecordMongoService;
import com.drstrong.health.datasync.strategy.EhpSyncStrategy;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class CureConsultManage extends BaseTransitionManage<CureConsult> {

    @Resource(name = "cache")
    private Cache<String, Set<Long>> cache;

    @Autowired
    private ImGroupMongoService imGroupMongoService;

    @Autowired
    private HaiNanImGroupMongoService haiNanImGroupMongoService;

    @Autowired
    private IChatRecordMongoService iChatRecordMongoService;

    @Autowired
    private HaiNanIChatRecordMongoService haiNanIChatRecordMongoService;

    @Autowired
    private MedicalRecordMongoService medicalRecordMongoService;

    @Autowired
    private HaiNanMedicalRecordMongoService haiNanMedicalRecordMongoService;

    @Resource
    private BaseMqMessageHandler baseMqMessageHandler;

    @Value("${data.sync.rocketmq.producer.topic.dataHttpDelaySync}")
    public String dataHttpDelayTopic;
    //TODO 配置
    @Value("${health.data.sync.hainan.url.cms.host}")
    private String HAINAN_CMS_CONSULT_HOST;

    private List<Integer> finishConsult = Arrays.asList(HaiNanDataConstant.CONSULT_AUTO_FINISHED, HaiNanDataConstant.DOCTOR_FINISHED_CONSULT);

    @Override
    public boolean isHainan(CureConsult data) {
        return Objects.equals(data.getAgencyId(), HaiNanDataConstant.AGENCY_ID_HAI_NAN);
    }

    @Override
    public boolean isHainan(CureConsult data, Set<Long> doctorIdSet) {
        return doctorIdSet.contains(data.getDoctorId()) && Objects.equals(data.getAgencyId(), HaiNanDataConstant.AGENCY_ID_HAI_NAN);
    }

    @Override
    public boolean syncDataByList(List<CureConsult> dataList) {
        for (CureConsult cureConsult : dataList) {
            syncToEhp(cureConsult);
            //过滤出问诊结束的数据
            if (finishConsult.contains(cureConsult.getConsultStatus())) {
                log.info("问诊结束，同步mongo数据，cureId:{},consultStatus:{}");
                //同步mongo 问诊、病历数据
                syncMongoImData(cureConsult);
                baseMqMessageHandler.sendDelayMsg(dataHttpDelayTopic, "", 1, new SyncDataMessage<>(cureConsult));
            }
        }
        return true;
    }

    @Override
    public List<CureConsult> getHaiNanData(List<CureConsult> dataList) {
        List<CureConsult> haiNanDataList = new ArrayList<>();
        Set<Long> doctorIds = cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY);
        dataList.forEach(i -> {
            if (doctorIds != null && isHainan(i,doctorIds)) {
                haiNanDataList.add(i);
            }
        });
        return haiNanDataList;
    }

    private void syncToEhp(CureConsult cureConsult) {
        EhpSyncStrategy.getResource(CureConsult2HaiNanCureConsult.class).saveOrUpdateBySource(cureConsult);
        EhpSyncStrategy.getResource(CureConsult.class, Patient.class, HaiNanPatient.class).saveOrUpdateBySource(cureConsult);
    }

    //同步mongo im 数据
    private void syncMongoImData(CureConsult cureConsult) {
        ImGroup imGroup = imGroupMongoService.getGroupByOwnerAndBusinessId(cureConsult.getDoctorId(), String.valueOf(cureConsult.getPatientId()));
        log.info("同步群聊数据到海南：imGroup:{}", imGroup);
        if (null != imGroup) {
            HaiNanImGroup haiNanImGroup = BeanMapper.map(imGroup, HaiNanImGroup.class);
            haiNanImGroupMongoService.saveOrUpdateImGroup(haiNanImGroup);
            List<ChatRecord> chatRecords = iChatRecordMongoService.listGroupMessagesWithTime(imGroup.getGroupId(), cureConsult.getStartTime().getTime(), cureConsult.getEndTime().getTime());
            log.info("同步问诊聊天数据到海南：imGroup={}, haiNanImGroup={}, chatRecords={}", imGroup, haiNanImGroup, chatRecords);
            if (CollectionUtils.isNotEmpty(chatRecords)) {
                haiNanIChatRecordMongoService.saveOrUpdateChatRecord(chatRecords);
            }
            List<MedicalRecord> medicalRecords = medicalRecordMongoService.queryMedicalRecordByDoctorIdAndPatientId(cureConsult.getDoctorId(), cureConsult.getPatientId(), cureConsult.getStartTime(), cureConsult.getEndTime());
            haiNanMedicalRecordMongoService.saveOrUpdateMedicalRecord(medicalRecords);
        }
    }


    @Override
    public void sendHttpToHm(SyncDataMessage<CureConsult> syncDataMessage) {
        log.info("开始发送上传海南监管平台HTTP请求CMS message:{}", JSONObject.toJSONString(syncDataMessage));
        String id;
        try {
            id = JSONObject.parseObject(JSONObject.toJSONString(syncDataMessage.getData())).getString("id");
        } catch (Exception e) {
            log.error("获取参数失败 message:{} syncDataMessage:{}", e.getMessage(), syncDataMessage);
            return;
        }
        String cureConsultResp = HttpUtil.post(HAINAN_CMS_CONSULT_HOST + "/inner/hainan/api/upWebTherapySupervise"+"?consultId="+id,"{}");
        log.info("上传海南监管平台HTTP相应  cureConsultResp:{}", cureConsultResp);
        if (!Objects.equals((int) JSONUtil.parse(cureConsultResp).getByPath("code"), 0)) {
            throw new BusinessException("问诊上传 http请求失败");
        }
    }
}
