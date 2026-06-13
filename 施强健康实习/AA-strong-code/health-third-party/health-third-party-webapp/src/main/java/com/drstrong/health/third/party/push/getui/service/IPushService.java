package com.drstrong.health.third.party.push.getui.service;

import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.model.push.getui.response.PushReceiptResult;
import com.drstrong.health.third.party.push.getui.dto.GeTuiResult;

import java.util.HashMap;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:50
 */
public interface IPushService {
    GeTuiResult<Void> singleCid(SingleCidRequest singleCidRequest);

    GeTuiResult<Void> singleBatchCid(List<SingleCidRequest> singleBatchCidRequest);

    HashMap<String, String> singlePushReceipt(List<PushReceiptResult> pushReceiptResultList);

}
