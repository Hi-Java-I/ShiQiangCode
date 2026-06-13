package com.drstrong.health.assistant.util;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.github.yitter.contract.IdGeneratorOptions;
import com.github.yitter.idgen.YitIdHelper;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;

import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2024/11/21 15:08
 * @ClassName: CustomerIdGeneratorUtil
 * @Description : ID 生成
 */
public class CustomerIdGeneratorUtil implements IdentifierGenerator {

    @Override
    public Number nextId(Object entity) {
        if (Objects.isNull(YitIdHelper.getIdGenInstance())) {
            IdGeneratorOptions options = new IdGeneratorOptions(getWorkId());
            // options.WorkerIdBitLength = 10; // 默认值6，限定 WorkerId 最大值为2^6-1，即默认最多支持64个节点。
            // options.SeqBitLength = 6; // 默认值6，限制每毫秒生成的ID个数。若生成速度超过5万个/秒，建议加大 SeqBitLength 到 10。
            // options.BaseTime = Your_Base_Time; // 如果要兼容老系统的雪花算法，此处应设置为老系统的BaseTime。
            // ...... 其它参数参考 IdGeneratorOptions 定义
            YitIdHelper.setIdGenerator(options);
        }
        return YitIdHelper.nextId();
    }

    public static Long getId() {
        if (Objects.isNull(YitIdHelper.getIdGenInstance())) {
            IdGeneratorOptions options = new IdGeneratorOptions(getWorkId());
            // options.WorkerIdBitLength = 10; // 默认值6，限定 WorkerId 最大值为2^6-1，即默认最多支持64个节点。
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
    private static Short getWorkId() {
        try {
            String hostAddress = Inet4Address.getLocalHost().getHostAddress();
            int[] ints = StringUtils.toCodePoints(hostAddress);
            int sums = 0;
            for (int b : ints) {
                sums = sums + b;
            }
            return (short) (sums % 32);
        }
        catch (UnknownHostException e) {
            // 失败就随机
            return (short) RandomUtils.nextLong(0, 31);
        }
    }
}
