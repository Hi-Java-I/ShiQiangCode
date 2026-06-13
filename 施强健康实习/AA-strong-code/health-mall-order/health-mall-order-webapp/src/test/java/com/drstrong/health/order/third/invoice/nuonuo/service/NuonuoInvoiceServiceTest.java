package com.drstrong.health.order.third.invoice.nuonuo.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.third.invoice.nuonuo.req.InvoiceDetail;
import com.drstrong.health.order.third.invoice.nuonuo.req.QueryInvoiceResultReq;
import com.drstrong.health.order.third.invoice.nuonuo.req.SaveScanTempReq;
import com.drstrong.health.order.third.invoice.nuonuo.utils.Encryption;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * @author Mars
 * @description
 * @createDate 2021/12/30 19:41
 */
@SpringBootTest
class NuonuoInvoiceServiceTest {

    @Autowired
    private INuonuoInvoiceService nuonuoInvoiceService;

    @Test
    void testGetAccessToken() {
        String accessToken = nuonuoInvoiceService.getAccessToken();
        System.out.println("accessToken = " + accessToken);
    }

    @Test
    void testSaveScanTemp() {
        SaveScanTempReq req = new SaveScanTempReq();
        req.setOrderNo("20080612290806212"); // 订单号
//        req.setSalerTaxNum("150301199811285326"); // 销售方税号
        req.setSalerTaxNum("339901999999807"); // 销售方税号
        req.setSalerAddress("浙江省杭州市桐庐县县城健康路9号1号楼101室"); // 销售方地址
        req.setSalerTel("0571-29600888"); // 销售方电话
        req.setClerk("余味"); // 开票人名称
        req.setInvoiceDate(DateUtils.dateToStr(LocalDateTime.now(), DateUtils.YY_MM_DD_HH_MM_SS)); // 单据时间(不填写根据提交时间生成、格式: yyyy-MM-dd HH:mm:ss)（非必填）
        req.setRemark(""); // 备注信息 (发票票面备注栏)
        req.setCallBackUrl("http://121.40.186.147:15051/invoice/nuonuo/callback/scan"); // 发票开具回调地址
        req.setInvoiceLine("p"); // 发票种类(只能传 p:普通发票(电子)、 c:普通发票(纸质)、 b:专用发票(电子)、 s:专用发票(纸质)、 e:收购发票(电子)、 f:收购发票(纸质)、 r:普通发票(卷式)中的 一种)


        List<InvoiceDetail> detail = Lists.newArrayList();
        InvoiceDetail invoiceDetail = new InvoiceDetail();
        invoiceDetail.setGoodsName("爱孕坊 （6s）-5-甲基四氢叶酸 10克*15袋/盒"); // 商品名称
        invoiceDetail.setSpecType("10克*15袋/盒"); // 规格型号
        invoiceDetail.setUnit("盒"); // 单位
        invoiceDetail.setWithTaxFlag("1"); // 含税标志 (0:不含税 1:含税)
        invoiceDetail.setNum("1"); // 数量
        invoiceDetail.setPrice("10"); // 价格
//        invoiceDetail.setGoodsCode("3070202"); // 商品编码（如不传入，则自动匹配， 需签订免责协议）
        invoiceDetail.setGoodsCode("107030302"); // 商品编码（如不传入，则自动匹配， 需签订免责协议）
        invoiceDetail.setFavouredPolicyFlag("0"); // 优惠政策标志(0:不使用、1:使用)
        invoiceDetail.setFavouredPolicyName(""); // 优惠政策名称(favouredPolicyFlag为1时必填)
        invoiceDetail.setZeroRateFlag(""); //  零税率标志(空:非零税率、1:免税、2:不征税、3:普通零税率)（非必填）
        invoiceDetail.setTaxRate("0.13"); // 税率（只支持 0.xx）
        detail.add(invoiceDetail);

        req.setDetail(detail);

        String content = JSON.toJSONString(req);

//        String content = "{\"buyerTel\":\"16666666666\",\"listFlag\":\"0\",\"departmentId\":\"\",\"clerkId\":\"\",\"remark\":\"这是备注\",\"checker\":\"王五\",\"buyerInfoEditAble\":\"0\",\"payee\":\"李四\",\"buyerAddress\":\"文一路999999号\",\"buyerTaxNum\":\"339901999999119\",\"invoiceLine\":\"p\",\"salerAccount\":\"中国银行9999999999\",\"orderNo\":\"20211212290806203\",\"salerTel\":\"0571-88888888\",\"callBackUrl\":\"http://121.40.186.147:15051/invoice/nuonuo/callback/scan\",\"invoiceDate\":\"2018-04-26 18:51:41\",\"buyerName\":\"张三丰有限公司\",\"notifyPhone\":\"18676725068\",\"orderTotal\":\"11\",\"salerAddress\":\"杭州文一路888号\",\"clerk\":\"张三\",\"buyerAccount\":\"中国银行23434554535\",\"productOilFlag\":\"0\",\"salerTaxNum\":\"150301199811285326\",\"listName\":\"\",\"detail\":[{\"specType\":\"规格型号\",\"favouredPolicyName\":\"\",\"num\":\"1\",\"withTaxFlag\":\"1\",\"favouredPolicyFlag\":\"0\",\"taxRate\":\"0.13\",\"unit\":\"kg\",\"deduction\":\"\",\"zke\":\"\",\"price\":\"8\",\"zeroRateFlag\":\"\",\"goodsCode\":\"1090511030000000000\",\"goodsName\":\"测试商品\",\"taxIncludedAmount\":\"100\"}],\"notifyEmail\":\"2298579062@qq.com\"}";
        JSONObject result = nuonuoInvoiceService.saveScanTemp(content);

        System.out.println();
        System.out.println("响应结果：" + result);
    }

    @Test
    void testQueryInvoiceResult() {
        QueryInvoiceResultReq req = new QueryInvoiceResultReq();
        req.setOrderNos(Collections.singletonList("2201081139020078572"));
        req.setIsOfferInvoiceDetail("1");
        String content = JSON.toJSONString(req);

        JSONObject result = nuonuoInvoiceService.queryInvoiceResult(content);

        System.out.println();
        System.out.println("响应结果：" + result);
    }

    @Test
    void testScan() {
        String saoMaS = "68VUCD"; // TODO 极速开票码（由诺诺提供，必填）
        String h5appSecret = "mWsAI51YFrQLahws";
        String orderNo = "20080612290806206";
        String keystr = h5appSecret.substring(0, 8);
        String iv = h5appSecret.substring(8);

        try {
            String orderAuto = Encryption.encrypt(StringUtils.right(orderNo, 4), keystr, iv);
            String s = saoMaS + ":" + orderNo.substring(0, orderNo.length() - 4) + ":" + orderAuto;
            String url = "https://nnfp.jss.com.cn/invoice/scan/k.action?s=" + s;
            System.out.println("url = " + url);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}