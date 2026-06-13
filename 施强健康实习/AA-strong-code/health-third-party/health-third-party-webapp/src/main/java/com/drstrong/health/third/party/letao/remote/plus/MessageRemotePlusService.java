package com.drstrong.health.third.party.letao.remote.plus;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.Method;
import cn.strong.letao.msg.center.remote.api.MsgProducerRemoteApi;
import cn.strong.letao.msg.center.remote.api.common.constant.ChannelTypeEnum;
import cn.strong.letao.msg.center.remote.api.model.common.MessageLinkDTO;
import cn.strong.letao.msg.center.remote.api.model.producer.ProducerSendBatchDirectRequest;
import com.drstrong.health.third.party.letao.properties.LetaoProperties;
import com.drstrong.health.third.party.letao.properties.LetaoUrlProperties;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.request.LetaoRquest;
import com.drstrong.health.third.party.letao.utils.LetaoRequestUtils;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/14 13:44
 */
@Service
@Slf4j
public class MessageRemotePlusService {
    @Resource
    private LetaoProperties letaoProperties;

    @Resource
    private LetaoUrlProperties letaoUrlProperties;

    @Resource
    private MsgProducerRemoteApi msgProducerRemoteApi;

    @Resource
    private LetaoRequestUtils letaoRequestUtils;

    public LeTaoResult<String> sendBatch(MessageSendBatchRequest messageSendBatchRequest) {
        ProducerSendBatchDirectRequest producerSendBatchDirectRequest = BeanUtil.toBean(messageSendBatchRequest, ProducerSendBatchDirectRequest.class);
        producerSendBatchDirectRequest.setTitle(messageSendBatchRequest.getTitle());
        producerSendBatchDirectRequest.setContentFormat(messageSendBatchRequest.getContentFormat());
        producerSendBatchDirectRequest.setLink(messageSendBatchRequest.getLink());
        producerSendBatchDirectRequest.setLinkName(messageSendBatchRequest.getLinkName());
        producerSendBatchDirectRequest.setOperatorId(messageSendBatchRequest.getOperatorId());
        producerSendBatchDirectRequest.setReceiverUserIds(null != messageSendBatchRequest.getReceiverUserIds() ? Sets.newHashSet(messageSendBatchRequest.getReceiverUserIds()) : Sets.newHashSet());
        producerSendBatchDirectRequest.setOrgRootId(1L);

        if (CollUtil.isNotEmpty(messageSendBatchRequest.getLinks())) {
            List<MessageLinkDTO> links = Lists.newArrayList();
            List<com.drstrong.health.third.party.model.letao.request.MessageLinkDTO> data = messageSendBatchRequest.getLinks();
            for (com.drstrong.health.third.party.model.letao.request.MessageLinkDTO datum : data) {
                links.add(BeanUtil.toBean(datum, MessageLinkDTO.class));
            }
            producerSendBatchDirectRequest.setLinks(links);
        }

        producerSendBatchDirectRequest.setChannelTypes(Collections.singleton(ChannelTypeEnum.INTERNAL_MESSAGE.getCode()));
        producerSendBatchDirectRequest.setProducerCode(letaoProperties.getAppId());


        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getMsgBatchSend());
        letaoRquest.setParams(BeanUtil.beanToMap(producerSendBatchDirectRequest));
        return letaoRequestUtils.execute(letaoRquest, String.class, Method.POST);

    }

}
