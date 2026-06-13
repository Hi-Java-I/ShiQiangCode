package com.drstrong.health.datasync.dao.mongodb.ehp;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.constants.domain.mongo.ehp.HealthLogVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author huangpeng
 * @description MongoRepository
 * @since 2024/1/25
 */
@Slf4j
@Repository
public class HealthLogMongoRepository {

    /**
     * sku上下架日志常量
     */
    public static final String SKU_STATUS_CHANGE = "skuStatusChange";
    public static final String SKU_STATUS_TIME = "skuStatusTime";
    public static final String SKU_STATUS = "skuStatus";

    public static final String UP_STATUS = "1";
    public static final String DOWN_STATUS = "0";

    public static final String DEFAULT_TIME = "2023-08-18 00:00:01";

    @Autowired
    @Qualifier("ehpMongoTemplate")
    protected MongoTemplate mongoTemplate;

    /**
     * 获取老的sku的上下架时间
     *
     * @author liuqiuyi
     * @date 2024/4/24 10:10
     */
    public UpOrDownTime queryUpOrDownTimeByOldSkuId(Long oldSkuId) {
        Query query = new Query().addCriteria(Criteria.where("source").is(SKU_STATUS_CHANGE))
                .addCriteria(Criteria.where("businessId").is(String.valueOf(oldSkuId)))
                .with(Sort.by(Sort.Direction.DESC, "_id"));

        List<HealthLogVO> healthLogVOList = mongoTemplate.find(query, HealthLogVO.class, "healthLog");
        if (CollectionUtil.isEmpty(healthLogVOList)) {
            log.warn("未在mongo中查询到上下架日志，取默认时间，当前oldSkuId为：{}", oldSkuId);
            return UpOrDownTime.buildDefaultDTO();
        }
        // 从mongo中筛选
        LocalDateTime upTime = fileTime(healthLogVOList, UP_STATUS).orElse(UpOrDownTime.buildDefaultTime());
        LocalDateTime downTime = fileTime(healthLogVOList, DOWN_STATUS).orElse(UpOrDownTime.buildDefaultTime());
        return new UpOrDownTime(upTime, downTime);
    }

    private Optional<LocalDateTime> fileTime(List<HealthLogVO> healthLogVOList, String upOrDownStatus) {
        return healthLogVOList.stream().filter(healthLogVO -> CollectionUtil.isNotEmpty(healthLogVO.getContentMaps()))
                .map(HealthLogVO::getContentMaps)
                .filter(contentMaps -> StrUtil.equals(upOrDownStatus, contentMaps.get(SKU_STATUS)) && StrUtil.isNotBlank(contentMaps.get(SKU_STATUS_TIME)))
                .map(contentMaps -> {
                    String timeStr = contentMaps.get(SKU_STATUS_TIME);
                    return LocalDateTime.parse(timeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                })
                .findFirst();
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpOrDownTime {
        private LocalDateTime upTime;
        private LocalDateTime downTime;

        public static LocalDateTime buildDefaultTime() {
            return DateUtils.strToDate(DEFAULT_TIME);
        }

        public static UpOrDownTime buildDefaultDTO() {
            return new UpOrDownTime(buildDefaultTime(), buildDefaultTime());
        }
    }

}
