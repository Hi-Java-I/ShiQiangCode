package com.drstrong.health.cure.service.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.dto.redis.Consult;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.enums.ConsultStatusEnum;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ConsultDataHandler {

    @Autowired
    ICureConsultService consultService;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    /**
     * 修改异常数据 开启新的事务  直接修复数据
     *
     * @param cureConsultList 未关闭的问诊列表
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public CureConsult repairErrorConsultData(List<CureConsult> cureConsultList) {
        // 空 或者 size为1 直接返回 不处理
        if (CollectionUtil.isEmpty(cureConsultList)) {
            return null;
        }
        if (cureConsultList.size() == 1) {
            return cureConsultList.get(0);
        }
        // 先按创建时间排序  如果最新的一条  是进行中的  则把其他的问诊全部作废 并重置redis  并标记 changedBy字段  如果不是进行中 则
        cureConsultList.sort(Comparator.comparing(CureConsult::getCreatedAt).reversed());
        log.error("begin repairErrorConsultData. repaired cureConsultList={}", cureConsultList);
        CureConsult cureConsult = cureConsultList.get(0);
        if (cureConsult.getConsultStatus() == ConsultStatusEnum.CONSULTING.getValue()) {
            // 作废其他未关闭的状态
            List<Integer> unCloseStatus = Arrays.asList(ConsultStatusEnum.CONSULTING.getValue(),
                    ConsultStatusEnum.TO_BE_CONSULTED.getValue(), ConsultStatusEnum.TO_ACCEPT.getValue());
            List<Long> toUpdateIds = cureConsultList.stream()
                    .filter(i -> !i.getId().equals(cureConsult.getId()))
                    .map(CureConsult::getId).collect(Collectors.toList());
            boolean result = consultService.update(Wrappers.<CureConsult>lambdaUpdate()
                    .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.FINISHED)
                    .set(CureConsult::getChangedBy, 444444L)
                    .in(CureConsult::getId, toUpdateIds)
                    .in(CureConsult::getConsultStatus, unCloseStatus));
            log.error("repairErrorConsultData: toUpdateIds consultIds={}, update result={}", toUpdateIds, result);

            // 重置redis
            setConsultRedisKey(cureConsult);
        } else {
            String redisKey = ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                    RedisKeyGenerator.genConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId()) : RedisKeyGenerator.genNewConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId(), cureConsult.getConsultType());
            Map<Object, Object> map = new HashMap<>();
            if (redisTemplate.hasKey(redisKey)) {
                map = redisTemplate.opsForHash().entries(redisKey);
            }
            log.error("repairErrorConsultData error 暂时无法处理该数据.get redis map value:{}, cureConsultList={}", map, cureConsultList);
        }
        return cureConsult;
    }

    private void setConsultRedisKey(CureConsult cureConsult) {
        String redisKey = ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                RedisKeyGenerator.genConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId()) : RedisKeyGenerator.genNewConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId(), cureConsult.getConsultType());
        Consult redisConsult = new Consult();
        redisConsult.setConsultId(cureConsult.getId());
        redisConsult.setConsultPrice(cureConsult.getPrice());
        redisConsult.setConsultType(cureConsult.getConsultType());
        redisConsult.setConsultStatus(cureConsult.getConsultStatus());
        redisConsult.setCreatorType(cureConsult.getCreatorType());

        log.info("repairErrorConsultData 重置保存问诊信息到redis, redisKey:{}, value:{}", redisKey, redisConsult);
        redisTemplate.opsForHash().putAll(redisKey, JacksonUtils.beanToMap(redisConsult));
        redisTemplate.expire(redisKey, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
    }
}
