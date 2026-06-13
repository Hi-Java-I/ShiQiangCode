package com.drstrong.health.third.party.supplier.zb.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/12 19:57
 */
@Data
@Component
public class ZbProperties implements Serializable {
    @Value("${deposit.hainan.accessKey:}")
    private String hainanAccessKey;

    @Value("${deposit.tonglu.accessKey:}")
    private String tongluAccessKey;

    @Value("${deposit.hainan.baseUrl:}")
    private String hainanBaseUrl;

    @Value("${deposit.tonglu.baseUrl:}")
    private String tongluBaseUrl;

    @Value("${deposit.gsp.accessKey:}")
    private String gspAccessKey;

    @Value("${deposit.gsp.third.baseUrl:http://60.191.46.210:9756}")
    private String gspThirdBaseUrl;

    @Value("${deposit.gsp.yzid:SQWLNTEST}")
    private String gspYzid;

    @Value("${deposit.gsp.secret:5b8d9da54b6abdd37fdd3fd5a38cf349}")
    private String gspSecret;

    @Value("${deposit.gsp.baseUrl:}")
    private String gspBaseUrl;

    @Value("${deposit.read-timeout:60000}")
    private Integer readTimeout;

    @Value("${deposit.storeId:1}")
    private String storeId;

    @Value("${deposit.sendOrderRequestUrl:/erp/order/sendOrderRequest}")
    private String sendOrderRequestUrl;

    @Value("${deposit.sendThirdOrderRequestUrl:/api/SQWanliniu/service}")
    private String sendThirdOrderRequestUrl;

    @Value("${deposit.getMedicineListRequestUrl:/erp/order/getMedicineList}")
    private String getMedicineListRequestUrl;

    @Value("${deposit.getMedicineInventoryRequestUrl:/erp/basic/getMedicineInventory}")
    private String getMedicineInventoryRequestUrl;

    @Value("${deposit.sendMedicineListRequestUrl:/erp/basic/sendMedicineList}")
    private String sendMedicineListRequestUrl;

    @Value("${deposit.sendMedicineListRequestUrl:/erp/order/getMedicineDetail}")
    private String getMedicineDetailRequestUrl;

    @Value("${deposit.cancelOrderDetailRequestUrl:/erp/order/cancelOrderDetail}")
    private String cancelOrderDetailRequestUrl;

    @Value("${deposit.cancelOrderRequestUrl:/erp/order/cancelOrder}")
    private String cancelOrderRequestUrl;

    @Value("${deposit.getOrderStateRequestUrl:/erp/order/getOrderState}")
    private String getOrderStateRequestUrl;
}
