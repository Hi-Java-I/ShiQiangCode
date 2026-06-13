package com.drstrong.health.third.party.digitalmarketing.healthtask.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.github.yitter.contract.IdGeneratorOptions;
import com.github.yitter.idgen.YitIdHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.PostConstruct;
import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * 自定义id生成策略
 *
 * @Author ：leonis wu
 * @Date ： Created in 20:17 2024/5/9
 * @Description：自定义id生成策略
 * @Modified By：
 */
@Configuration
@Slf4j
public class CustomerIdGeneratorUtil implements IdentifierGenerator {

    private static final byte WORK_ID_BIT_LENGTH = 6;

    private static Short systemWorkId;

    @Override
    public Number nextId(Object entity) {
        if (Objects.isNull(YitIdHelper.getIdGenInstance())) {
            IdGeneratorOptions options = new IdGeneratorOptions(systemWorkId);
            // 默认值6，限定 WorkerId 最大值为2^6-1，即默认最多支持64个节点。
             options.WorkerIdBitLength = WORK_ID_BIT_LENGTH;
            // options.SeqBitLength = 6; // 默认值6，限制每毫秒生成的ID个数。若生成速度超过5万个/秒，建议加大 SeqBitLength 到 10。
            // options.BaseTime = Your_Base_Time; // 如果要兼容老系统的雪花算法，此处应设置为老系统的BaseTime。
            // ...... 其它参数参考 IdGeneratorOptions 定义
            YitIdHelper.setIdGenerator(options);
        }
        return YitIdHelper.nextId();
    }

    public static Long getId() {
        if (Objects.isNull(YitIdHelper.getIdGenInstance())) {
            IdGeneratorOptions options = new IdGeneratorOptions(systemWorkId);
            // 默认值6，限定 WorkerId 最大值为2^6-1，即默认最多支持64个节点。
//            options.WorkerIdBitLength = 10;
            // options.SeqBitLength = 6; // 默认值6，限制每毫秒生成的ID个数。若生成速度超过5万个/秒，建议加大 SeqBitLength 到 10。
            // options.BaseTime = Your_Base_Time; // 如果要兼容老系统的雪花算法，此处应设置为老系统的BaseTime。
            // ...... 其它参数参考 IdGeneratorOptions 定义
            YitIdHelper.setIdGenerator(options);
        }
        return YitIdHelper.nextId();
    }

    /**
     * workId使用IP生成
     * @return workId
     */
    @Deprecated
    private static Short getWorkId() {
        try {
            String hostAddress = Inet4Address.getLocalHost().getHostAddress();
            int[] ints = StringUtils.toCodePoints(hostAddress);
            int sums = 0;
            for (int b : ints) {
                sums = sums + b;
            }
            return (short) (sums % 63);
        }
        catch (UnknownHostException e) {
            // 失败就随机
            return (short)RandomUtils.nextLong(0, 63);
        }
    }

    /**
     * 获取机器码V2版本，通过redis单线程的特点，根据服务名key递增，
     * @return
     */
    @PostConstruct
    private void getWorkIdV2() {
        Long workId = 1L;
        try {
            RedisTemplate<String, Object> redisTemplate = SpringUtil.getBean("genericRedisTemplate");
            Environment environment = SpringUtil.getBean(Environment.class);
            String applicationName = environment.getProperty("spring.application.name");
            Boolean key = redisTemplate.hasKey(applicationName + ".id");
            if (Objects.nonNull(key) && key) {
                workId = redisTemplate.opsForValue().increment(applicationName + ".id");
            }else {
                redisTemplate.opsForValue().set(applicationName + ".id", workId);
            }
            systemWorkId = (short) (workId % ((1<<WORK_ID_BIT_LENGTH) -1));
            log.info("workId:{}", systemWorkId);
        }catch (Exception e) {
            log.error("获取workId失败", e);
            systemWorkId = (short)RandomUtils.nextLong(0, (1<<WORK_ID_BIT_LENGTH) -1);
            log.info("workId:{}", systemWorkId);
        }
    }
}
