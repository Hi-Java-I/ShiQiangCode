package com.drstrong.health.datasync.utils;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.DataRetryMqMessageDTO;
import com.drstrong.health.datasync.mq.model.MaxwellMqBaseMode;

/**
 * 数据库binlog数据转换的工具类
 * <p>
 * binlog 数据的统一转换类
 * </>
 *
 * @author liuqiuyi
 * @date 2022/12/29 11:32
 */
public class BinLogDataConverterUtils {
    /**
     * 将 maxwell 消息转换为 CloudCanalMqBaseModel
     *
     * @author liuqiuyi
     * @date 2022/12/29 11:38
     */
    public static CloudCanalMqBaseModel maxwellConverterToCanal(String message, String uniqueId) {
        MaxwellMqBaseMode maxwellMqBaseMode = JSONUtil.toBean(message, MaxwellMqBaseMode.class);
        CloudCanalMqBaseModel cloudCanalMqBaseModel = new CloudCanalMqBaseModel();
        cloudCanalMqBaseModel.setAction(maxwellMqBaseMode.getType());
        cloudCanalMqBaseModel.setTable(maxwellMqBaseMode.getTable());
        cloudCanalMqBaseModel.setData(maxwellMqBaseMode.getData());
        cloudCanalMqBaseModel.setUniqueId(uniqueId);
        return cloudCanalMqBaseModel;
    }

    /**
     * 重试消息的对象转换
     *
     * @author liuqiuyi
     * @date 2024/1/19 14:39
     */
    public static DataRetryMqMessageDTO retryMqMessageConverter(String message, String uniqueId) {
        DataRetryMqMessageDTO dataRetryMqMessageDTO = JSONUtil.toBean(message, DataRetryMqMessageDTO.class);
        dataRetryMqMessageDTO.setCustomUniqueId(uniqueId);
        return dataRetryMqMessageDTO;
    }
}
