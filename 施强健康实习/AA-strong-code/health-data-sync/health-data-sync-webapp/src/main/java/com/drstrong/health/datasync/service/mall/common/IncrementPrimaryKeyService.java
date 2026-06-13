package com.drstrong.health.datasync.service.mall.common;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/1/24 15:45
 */
@Slf4j
@Service
public class IncrementPrimaryKeyService {
    private static final String MALL_DATA_SYNC = "mall_data_sync";

    private static final Integer DELETE_OLD_KEY = 1;

    /**
     * 初始化表的名称和起始id
     */
    @Value("#{${mall.tableName.init}}")
    private Map<String, Long> tableNameInitValueMap;

    @Resource
    private RedisUtils redisUtils;

    /**
     * 自增主键初始化
     *
     * @author liuqiuyi
     * @date 2024/1/24 15:49
     */
    public void incrKeyInit(Integer deleteOldKey) {
        Boolean hasKey = redisUtils.hasKey(MALL_DATA_SYNC);
        if (ObjectUtil.equal(hasKey, Boolean.TRUE)) {
            log.info("{} 已经存在,删除标记为:{}", MALL_DATA_SYNC, deleteOldKey);
            if (Objects.equals(deleteOldKey, DELETE_OLD_KEY)) {
                Long delete = redisUtils.keyDelete(MALL_DATA_SYNC);
                Assert.isTrue(ObjectUtil.equal(delete, 1L), () -> new BusinessException("删除指定key失败"));
                doIncrKeyInit();
            }
        } else {
            doIncrKeyInit();
        }
    }

    /**
     * 初始化表的自增 id
     *
     * @author liuqiuyi
     * @date 2024/1/25 14:37
     */
    private void doIncrKeyInit() {
        if (CollectionUtil.isEmpty(tableNameInitValueMap)) {
            log.error("未找到任何表的自增id配置,不处理");
            return;
        }
        tableNameInitValueMap.forEach((tableName, initValue) -> {
            redisUtils.hincr(MALL_DATA_SYNC, tableName, initValue);
        });
        log.info("表的自增id设置完成");
    }

    /**
     * 根据表名获取下一个自增 id
     *
     * @author liuqiuyi
     * @date 2024/1/25 14:37
     */
    public long getNextIdByTableName(String tableName) {
        Assert.notBlank(tableName, () -> new BusinessException("要操作的表名称不能为空"));
        double hincr = redisUtils.hincr(MALL_DATA_SYNC, tableName, 1);
        return (long) hincr;
    }
}
