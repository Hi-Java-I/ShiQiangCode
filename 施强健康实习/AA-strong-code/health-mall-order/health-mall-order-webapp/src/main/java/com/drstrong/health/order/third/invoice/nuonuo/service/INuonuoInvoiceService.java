package com.drstrong.health.order.third.invoice.nuonuo.service;

import com.alibaba.fastjson.JSONObject;

/**
 * @author Mars
 * @description 诺诺发票服务
 * @createDate 2021/12/30 15:15
 */
public interface INuonuoInvoiceService {

    /**
     * @description: 获取access_token
     *  access_token是开发者调用开放平台接口的调用凭据，也叫做令牌(access_token)。
     *  开发者通过应用参数向诺诺开放平台调用令牌接口地址获取access_token。
     *  令牌有效期默认24h（也可在创建应用时设置token永不过期），且令牌30天内的调用上限为50次 ，请开发者做好令牌的管理。
     * @author: Mars
     * @date: 2021/12/30 20:45
     */
    String getAccessToken();

    /**
     * @description: 本套接口用于企业系统与诺诺发票平台对接，将开票数据给到诺诺后，消费者可扫码开具发票。
     *  开票数据包含订单信息、订单明细数据、销方信息， 以 JSON 方式传递
     * @author: Mars
     * @date: 2021/12/30 20:47
     */
    JSONObject saveScanTemp(String content);

    String getInvoiceUrlByScan(String orderSn);

    /**
     * @description: 调用该接口获取发票开票结果等有关发票信息，部分字段需要配置才返回
     * @author: Mars
     * @date: 2021/12/30 20:47
     */
    JSONObject queryInvoiceResult(String content);

}
