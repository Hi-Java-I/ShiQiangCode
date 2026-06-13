package com.drstrong.health.datasync.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.manage.DrRecordRelationManage;
import com.drstrong.health.datasync.model.ehp.entity.CmsCity;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.drstrong.health.datasync.service.ehp.DrRecordRelationService;
import com.drstrong.health.datasync.service.ehp.RecommPrescriptionService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDoctorService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDrRecordRelationService;
import com.drstrong.health.datasync.utils.SpringContextUtil;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.awt.*;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/doctor-cache")
public class DoctorCacheController {

    @Resource
    private DrRecordRelationManage drRecordRelationManage;

    @Resource
    private HaiNanDoctorService haiNanDoctorService;

    @Resource(name = "cache")
    private Cache<String, Set<Long>> cache;

    @GetMapping("/uc-user-id/get")
    public Set<Long> ucUserIdGet(){
        return cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY);
    }

    @GetMapping("/doctor-id/get")
    public Set<Long> doctorIdGet(){
        return cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY);
    }

    @GetMapping("/user-id/get")
    public Set<Long> userIdGet(){
        return cache.getIfPresent(CacheConfig.HAINAN_USER_ID_CACHE_KEY);
    }


    @PostMapping("/uc-user-id/set")
    public Set<Long> ucUserIdSet(@RequestBody Set<Long> set){
        log.info("更新 uc-user-id set:{}", JSONObject.toJSONString(set));
        cache.put(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY,set);
        return cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY);
    }

    @PostMapping("/doctor-id/set")
    public Set<Long> doctorIdSet(@RequestBody Set<Long> set){
        log.info("更新 doctor-id set:{}", JSONObject.toJSONString(set));
        cache.put(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY,set);
        return cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY);
    }

    @PostMapping("/user-id/set")
    public Set<Long> userIdSet(@RequestBody Set<Long> set){
        log.info("更新 user-id set:{}", JSONObject.toJSONString(set));
        cache.put(CacheConfig.HAINAN_USER_ID_CACHE_KEY,set);
        return cache.getIfPresent(CacheConfig.HAINAN_USER_ID_CACHE_KEY);
    }


    @PostMapping("/setByDatabase")
    public Map<String,Set<Long>> setByDatabase(){
        log.info("通过数据库更新医生缓存");
        drRecordRelationManage.syncDataByList(null);
        Map<String,Set<Long>> map = new HashMap<>();
        map.put("医生id",cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY));
        map.put("医生ucUserId",cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY));
        map.put("医生userId",cache.getIfPresent(CacheConfig.HAINAN_USER_ID_CACHE_KEY));
        return map;
    }
    @PostMapping("/setByDoctorId")
    public Map<String,Set<Long>> setByDoctorId(@RequestBody Set<Long> set){
        log.info("根据医生ID更新医生缓存 set:{}",set);
        Map<String,Set<Long>> map = new HashMap<>();
        List<HaiNanDoctor> doctorList = haiNanDoctorService.list(new LambdaQueryWrapper<HaiNanDoctor>().in(HaiNanDoctor::getId,set));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException("海南库中查询不到该医生");
        }
        cache.put(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY,doctorList.stream().map(HaiNanDoctor::getId).collect(Collectors.toSet()));
        cache.put(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY,doctorList.stream().map(HaiNanDoctor::getUcUserId).collect(Collectors.toSet()));
        cache.put(CacheConfig.HAINAN_USER_ID_CACHE_KEY,doctorList.stream().map(HaiNanDoctor::getUserId).collect(Collectors.toSet()));

        map.put("医生id",cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_IDS_CACHE_KEY));
        map.put("医生ucUserId",cache.getIfPresent(CacheConfig.HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY));
        map.put("医生userId",cache.getIfPresent(CacheConfig.HAINAN_USER_ID_CACHE_KEY));
        return map;
    }


}
