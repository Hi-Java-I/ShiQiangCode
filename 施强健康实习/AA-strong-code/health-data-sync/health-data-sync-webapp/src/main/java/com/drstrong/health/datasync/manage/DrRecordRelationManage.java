package com.drstrong.health.datasync.manage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.model.ehp.entity.DrRecordRelation;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrRecordRelation;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.service.ehp.DrRecordRelationService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDoctorService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDrRecordRelationService;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class DrRecordRelationManage extends BaseTransitionManage<DrRecordRelation> {

    @Resource(name = "cache")
    private Cache<String, Set<Long>> cache;

    @Resource
    private HaiNanDrRecordRelationService drRecordRelationService;

    @Resource
    private DrRecordRelationService ehpDrRecordRelationService;

    @Resource
    private HaiNanDoctorService doctorService;

    @Override
    public boolean isHainan(DrRecordRelation data) {
        return Objects.equals(data.getAgencyId(),DrRecordRelation.AGENCY_ID_HAI_NAN);
    }

    @Override
    public boolean isHainan(DrRecordRelation data, Set<Long> doctorIdSet) {
        return true;
    }

    @Override
    public boolean syncDataByMessage(CloudCanalMqBaseModel message) {
        return syncDataByList(null);
    }

    // TODO 上线后不需要删除此代码，不监听 dr_record_relation 即可！！！！！
    @Override
    public boolean syncDataByList(List<DrRecordRelation> dataList) {
        // 取线上EHP id
        List<HaiNanDrRecordRelation> drRecordRelations = drRecordRelationService.list(new LambdaQueryWrapper<HaiNanDrRecordRelation>().eq(HaiNanDrRecordRelation::getAgencyId,DrRecordRelation.AGENCY_ID_HAI_NAN));
        List<DrRecordRelation> ehpDrRecordRelations = ehpDrRecordRelationService.list(new LambdaQueryWrapper<DrRecordRelation>().eq(DrRecordRelation::getAgencyId,DrRecordRelation.AGENCY_ID_HAI_NAN));
        Set<Long> ehpDoctorIds = Optional.ofNullable(ehpDrRecordRelations).orElse(Collections.emptyList()).stream().map(DrRecordRelation::getDoctorId).collect(Collectors.toSet());
        Set<Long> doctorIds = Optional.ofNullable(drRecordRelations).orElse(Collections.emptyList()).stream().map(HaiNanDrRecordRelation::getDoctorId)
                .filter(ehpDoctorIds::contains)
                .collect(Collectors.toSet());

        log.info("当前海南医生id set:{}",doctorIds);
        cache.put(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY,doctorIds);
        if (CollectionUtils.isEmpty(doctorIds)) return true;
        List<HaiNanDoctor> doctors =  doctorService.list(new LambdaQueryWrapper<HaiNanDoctor>().in(HaiNanDoctor::getId,doctorIds));
        Set<Long> ucDoctors = Optional.ofNullable(doctors).orElse(Collections.emptyList()).stream().map(HaiNanDoctor::getUcUserId).collect(Collectors.toSet());
        log.info("当前海南医生uc_user_id set:{}",ucDoctors);
        cache.put(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY,ucDoctors);
        Set<Long> userIdDoctors = Optional.ofNullable(doctors).orElse(Collections.emptyList()).stream().map(HaiNanDoctor::getUserId).collect(Collectors.toSet());
        log.info("当前海南医生user_id set:{}",userIdDoctors);
        cache.put(CacheConfig.HAINAN_USER_ID_CACHE_KEY,userIdDoctors);
        return true;
    }

    @Override
    public List<DrRecordRelation> getHaiNanData(List<DrRecordRelation> dataList) {
        if (CollectionUtils.isEmpty(dataList)) return Collections.emptyList();
        List<DrRecordRelation> haiNanList = new ArrayList<>();
        for (DrRecordRelation drRecordRelation :dataList){
            if (isHainan(drRecordRelation)) haiNanList.add(drRecordRelation);
        }
        return haiNanList;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
        // 项目启动时必须执行!!!
        syncDataByList(null);
    }

    @Override
    public void sendHttpToHm(SyncDataMessage<DrRecordRelation> syncDataMessage) {

    }
}
