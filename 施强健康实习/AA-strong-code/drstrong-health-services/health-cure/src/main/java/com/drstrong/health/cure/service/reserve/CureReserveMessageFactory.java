package com.drstrong.health.cure.service.reserve;

import com.google.common.collect.Maps;

import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/22 11:32
 */
public class CureReserveMessageFactory {
    private static final Map<Integer, CureReserveMessageService> cureReserveMessageServiceMap = Maps.newConcurrentMap();

    private CureReserveMessageFactory() {

    }

    public static CureReserveMessageService getByMessageType(Integer status) {
        CureReserveMessageService cureReserveMessageService = cureReserveMessageServiceMap.get(status);
        if (null != cureReserveMessageService) {
            return cureReserveMessageService;
        } else {
            throw new UnsupportedOperationException();
        }
    }

    public static void register(Integer type, CureReserveMessageService cureReserveMessageService) {
        if (null != type && null != cureReserveMessageService) {
            cureReserveMessageServiceMap.put(type, cureReserveMessageService);
        }
    }
}
