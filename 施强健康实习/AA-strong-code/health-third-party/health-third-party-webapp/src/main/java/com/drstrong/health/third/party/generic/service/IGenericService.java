package com.drstrong.health.third.party.generic.service;

import com.drstrong.health.third.party.model.generic.request.GenericBacklogAndMessageRequest;

import java.text.ParseException;

/**
 * @Author Zan
 * @Create 2025/4/16 14:16
 * @ClassName: IGenericService
 * @Description : 通用业务——Service类
 */
public interface IGenericService {

    /**
     * 通用接口——生成待办和消息
     *
     * @param request
     */
    void addBacklogAndMessage(GenericBacklogAndMessageRequest request) throws ParseException;
}
