package com.drstrong.health.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.InvoiceDetailMongoDAO;
import com.drstrong.health.order.dao.mongodb.mongodo.InvoiceDetailMongoDO;
import com.drstrong.health.order.dao.mongodb.mongodo.InvoiceSaoMaDetail;
import com.drstrong.health.order.dao.mybatis.OrderInvoiceMapper;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.request.invoice.*;
import com.drstrong.health.order.model.response.invoice.InvoiceBuildResponse;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.InvoiceButtonVO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.order.mq.OrderInvoiceHandler;
import com.drstrong.health.order.remote.outer.plus.B2cRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.PostSale2OrderPlusService;
import com.drstrong.health.order.remote.outer.plus.ProductChinesePlusService;
import com.drstrong.health.order.remote.outer.plus.StoreSkuRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.third.invoice.config.InvoiceConfig;
import com.drstrong.health.order.third.invoice.nuonuo.req.InvoiceDetail;
import com.drstrong.health.order.third.invoice.nuonuo.req.QueryInvoiceResultReq;
import com.drstrong.health.order.third.invoice.nuonuo.req.SaveScanTempReq;
import com.drstrong.health.order.third.invoice.nuonuo.service.INuonuoInvoiceService;
import com.drstrong.health.order.third.invoice.properties.NuonuoInvoiceProperties;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.model.response.PostsaleDetailResponse;
import com.drstrong.health.product.model.response.medicine.WesternMedicineSpecInfoVO;
import com.drstrong.health.product.model.response.product.ProductInvoiceConfigVO;
import com.drstrong.health.product.remote.api.medicine.WesternMedicineRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.third.party.model.invoice.maycur.constant.InvoiceConstant;
import com.drstrong.health.third.party.model.invoice.maycur.enums.MaycurInvoiceTaxTypeEnum;
import com.drstrong.health.third.party.model.invoice.maycur.enums.MaycurInvoiceTypeEnum;
import com.drstrong.health.third.party.model.invoice.maycur.request.ClientLegalEntityOaDto;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoiceItems;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.request.OriginInvoice;
import com.drstrong.health.third.party.remote.api.invoice.maycur.MaycurRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import nuonuo.open.sdk.NNOpenSDK;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单发票信息 服务实现类
 */
@Slf4j
@Service
public class OrderInvoiceServiceImpl extends CustomServiceImpl<OrderInvoiceMapper, OrderInvoiceDO> implements IOrderInvoiceService {

    private static final String NUONUO_SUCCESS_CODE = "E0000";

    private static final String RESPONSE_SUCCESS_CODE = "0000";

    private static final String RESPONSE_SUCCESS_MSG = "同步成功";

    private static final String RESPONSE_FAIL_CODE = "9999";

    private static final String RESPONSE_FAIL_MSG = "异常信息";

    /**
     * 发票开具24小时后可以申请重新开票
     */
    @Value("${invoice.duration.days.start}")
    private int invoiceDurationDaysStart;

    /**
     * 发票开具超过90天无法申请重新开票
     */
    @Value("${invoice.duration.days.end}")
    private int invoiceDurationDaysEnd;

    @Value("${mall.qyWebhook.invoice}")
    private String invoiceNotifyUrl;

    @Autowired
    private InvoiceConfig invoiceConfig;

    @Autowired
    private INuonuoInvoiceService nuonuoInvoiceService;

    @Autowired
    private IOrderService orderService;

    @Autowired
    private StoreSkuRemotePlusService storeSkuRemotePlusService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private WesternMedicineRemoteApi westernMedicineRemoteApi;

    @Autowired
    private OrderInvoiceHandler orderInvoiceHandler;

    @Resource
    private PostSale2OrderPlusService postSale2OrderPlusService;

    @Resource
    private ProductChinesePlusService productChinesePlusService;

    @Resource
    private InvoiceDetailMongoDAO invoiceDetailMongoDAO;

    @Resource
    private B2cRemotePlusService b2cRemotePlusService;

    @Resource
    private IOrderInvoiceItemService orderInvoiceItemService;

    @Resource
    private MaycurRemoteApi maycurRemoteApi;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Override
    public String getInvoiceQueryUrl(String orderSn) {
        OrderInvoiceDO orderInvoiceDO = this.findOrderInvoiceByOrderSnAndType(orderSn, InvoiceTypeEnum.POSITIVE_INVOICE.getCode());
        if (Objects.isNull(orderInvoiceDO)) {
            throw new BusinessException("订单发票不存在");
        }
        if (StringUtils.isEmpty(orderInvoiceDO.getResultUrl())) {
            return orderInvoiceDO.getApplyUrl();
        }
        return orderInvoiceDO.getResultUrl();
    }

    @Override
    public void updateInvoiceStatusByQueryResult() {
        // 查询大于昨天，且小于当前时间前30分钟的处于开票中状态的发票订单
        LocalDateTime start = DateUtils.getTrimLastDate(LocalDateTime.now());
        LocalDateTime end = LocalDateTime.now().plusMinutes(30);
        List<OrderInvoiceDO> pendingInvoiceList = getPendingInvoiceList(start, end);

        if (CollectionUtils.isEmpty(pendingInvoiceList)) {
            log.info("updateInvoiceStatusByQueryResult pendingInvoiceList为空");
            return;
        }

        List<List<OrderInvoiceDO>> pendingInvoiceListPartition = Lists.partition(pendingInvoiceList, 20);
        for (List<OrderInvoiceDO> orderInvoiceDOList : pendingInvoiceListPartition) {
            List<String> orderSnList = orderInvoiceDOList.stream().map(OrderInvoiceDO::getOrderSn).collect(Collectors.toList());

            QueryInvoiceResultReq req = new QueryInvoiceResultReq();
            req.setOrderNos(orderSnList);
            req.setIsOfferInvoiceDetail("1");
            String content = JSON.toJSONString(req);

            JSONObject resultJ = nuonuoInvoiceService.queryInvoiceResult(content);
            if (Objects.isNull(resultJ) || !resultJ.containsKey("result")) {
                continue;
            }
            JSONArray resultArr = resultJ.getJSONArray("result");
            for (Object dataObj : resultArr) {
                JSONObject contentJ = (JSONObject) dataObj;
                updateInvoiceStatus(contentJ);
            }
        }
    }

    /**
     * @description: 根据订单号列表查看订单发票状态
     * 开票状态(0:不可开票,1:待开票,2:开票中,3:开票成功,4开票失败)
     * @author: Mars
     * @date: 2022/1/10 11:33
     */
    @Override
    public Map<String, Integer> getOrderInvoiceStatus(List<String> orderSnList) {
        Map<String, Integer> orderInvoiceStatusFromDb = getOrderInvoiceStatusMap(orderSnList);

        return orderSnList.stream()
                .collect(Collectors.toMap(String::toString, e -> orderInvoiceStatusFromDb.getOrDefault(e, InvoiceStatusEnum.WAIT_INVOICE.getCode())));
    }

    private Map<String, Integer> getOrderInvoiceStatusMap(List<String> orderSnList) {
        if (CollectionUtils.isEmpty(orderSnList)) {
            log.warn("getOrderInvoiceStatus orderSnList为空");
            return Maps.newHashMap();
        }
        List<OrderInvoiceDO> orderInvoiceDOList = this.lambdaQuery().in(OrderInvoiceDO::getOrderSn, orderSnList).list();
        return orderInvoiceDOList.stream().collect(Collectors.toMap(OrderInvoiceDO::getOrderSn, OrderInvoiceDO::getInvoiceStatus));
    }

    private void updateInvoiceStatus(JSONObject contentJ) {
        String status = contentJ.getString("status");

        boolean updateResult = false;

        String pictureUrl = (String) contentJ.getOrDefault("pictureUrl", StringUtils.EMPTY);
        if (StringUtils.isNotEmpty(pictureUrl) && !pictureUrl.startsWith("https://")) {
            pictureUrl = "https://" + pictureUrl;
        }

        if (StringUtils.equals("2", status)) { // 开票成功
            // 开票成功
            updateResult = this.lambdaUpdate()
                    .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.INVOICE_SUCCESS.getCode())
                    .set(OrderInvoiceDO::getResultMsg, "回调成功")
                    .set(OrderInvoiceDO::getResultUrl, pictureUrl) // 发票详情地址
                    .set(OrderInvoiceDO::getInvoiceFileUrl, contentJ.getOrDefault("pdfUrl", StringUtils.EMPTY)) // 发票pdf地址
                    .set(OrderInvoiceDO::getInvoiceSerialNum, contentJ.getOrDefault("serialNo", StringUtils.EMPTY)) // 发票流水号
                    .set(OrderInvoiceDO::getInvoiceCode, contentJ.getOrDefault("invoiceCode", StringUtils.EMPTY)) // 发票代码
                    .set(OrderInvoiceDO::getInvoiceNum, contentJ.getOrDefault("invoiceNo", StringUtils.EMPTY)) // 发票号码
                    .set(OrderInvoiceDO::getUserPhone, contentJ.getOrDefault("phone", StringUtils.EMPTY)) // 购方手机
                    .set(OrderInvoiceDO::getBuyerName, contentJ.getOrDefault("payerName", StringUtils.EMPTY)) // 购方名称
                    .set(OrderInvoiceDO::getInvoiceTitle, contentJ.getOrDefault("payerName", StringUtils.EMPTY)) // 购方名称
                    .set(OrderInvoiceDO::getInvoiceTaxNo, contentJ.getOrDefault("payerTaxNo", StringUtils.EMPTY)) // 购方税号
                    .set(OrderInvoiceDO::getBuyerAddress, contentJ.getOrDefault("address", StringUtils.EMPTY)) // 购方地址
                    .eq(OrderInvoiceDO::getOrderSn, contentJ.getString("orderNo"))
                    .update();

        } else if (StringUtils.equals("3", status)) { // 开票失败
            // 开票失败
            updateResult = this.lambdaUpdate()
                    .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.INVOICE_FAIL.getCode())
                    .set(OrderInvoiceDO::getResultMsg, contentJ.getOrDefault("c_errorMessage", StringUtils.EMPTY))
                    .set(OrderInvoiceDO::getResultUrl, pictureUrl) // 发票详情地址
                    .set(OrderInvoiceDO::getInvoiceFileUrl, contentJ.getOrDefault("pdfUrl", StringUtils.EMPTY)) // 发票pdf地址
                    .set(OrderInvoiceDO::getInvoiceSerialNum, contentJ.getOrDefault("serialNo", StringUtils.EMPTY)) // 发票流水号
                    .set(OrderInvoiceDO::getInvoiceCode, contentJ.getOrDefault("invoiceCode", StringUtils.EMPTY)) // 发票代码
                    .set(OrderInvoiceDO::getInvoiceNum, contentJ.getOrDefault("invoiceNo", StringUtils.EMPTY)) // 发票号码
                    .set(OrderInvoiceDO::getUserPhone, contentJ.getOrDefault("phone", StringUtils.EMPTY)) // 购方手机
                    .set(OrderInvoiceDO::getBuyerName, contentJ.getOrDefault("payerName", StringUtils.EMPTY)) // 购方名称
                    .set(OrderInvoiceDO::getInvoiceTitle, contentJ.getOrDefault("payerName", StringUtils.EMPTY)) // 购方名称
                    .set(OrderInvoiceDO::getInvoiceTaxNo, contentJ.getOrDefault("payerTaxNo", StringUtils.EMPTY)) // 购方税号
                    .set(OrderInvoiceDO::getBuyerAddress, contentJ.getOrDefault("address", StringUtils.EMPTY)) // 购方地址
                    .eq(OrderInvoiceDO::getOrderSn, contentJ.getString("orderNo"))
                    .update();
        }
        if (updateResult) {
            OrderInvoiceDO orderInvoiceDO = this.lambdaQuery().eq(OrderInvoiceDO::getOrderSn, contentJ.getString("orderNo")).one();
            //同步mongo
            syncOrderInvoiceDOToMongo(orderInvoiceDO);
        }
    }

    private void syncOrderInvoiceDOToMongo(OrderInvoiceDO orderInvoiceDO) {
        orderInvoiceHandler.sendOrderInvoice(orderInvoiceDO);
    }

    public List<OrderInvoiceDO> getPendingInvoiceList(LocalDateTime start, LocalDateTime end) {
        return this.lambdaQuery()
                .in(OrderInvoiceDO::getInvoiceStatus, Arrays.asList(InvoiceStatusEnum.WAIT_INVOICE.getCode(), InvoiceStatusEnum.IN_INVOICE.getCode()))
                .eq(OrderInvoiceDO::getInvoiceType, InvoiceTypeEnum.POSITIVE_INVOICE.getCode())
                .gt(Objects.nonNull(start), OrderInvoiceDO::getCreatedAt, start)
                .lt(Objects.nonNull(end), OrderInvoiceDO::getCreatedAt, end)
                .list();
    }

    /**
     * 检验订单号
     *
     * @param orderSn
     * @return
     */
    private OrderDO checkOrderByOrderSn(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            log.error("订单号不存在 : {}", orderSn);
            throw new RuntimeException("订单号不存在");
        }
        if (!OrderStatusEnum.FINISHED.getCode().equals(orderDO.getOrderStatus())) {
            throw new BusinessException("当前订单未完成，不允许开票");
        }
        return orderDO;
    }

    /**
     * 检验红票状态
     *
     * @param orderSn
     * @return
     */
    private OrderInvoiceDO checkRedInvoiceStatus(String orderSn) {
        OrderInvoiceDO redOrderInvoiceDO = this.lambdaQuery()
                .eq(OrderInvoiceDO::getOrderSn, orderSn)
                .eq(OrderInvoiceDO::getInvoiceType, InvoiceTypeEnum.RED_INVOICE.getCode())
                .one();
        if (Objects.nonNull(redOrderInvoiceDO)
                && !Objects.equals(redOrderInvoiceDO.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode())) {
            throw new BusinessException("未成功开红票，不允许开蓝票");
        }
        return redOrderInvoiceDO;
    }

    /**
     * 重复开票重新生成开票单号
     *
     * @param orderSn
     * @return
     */
    private String getInvoiceOrderNo(String orderSn) {
        return "R" + orderSn + "-" + DateUtils.dateToStr(LocalDateTime.now(), "yyMMddHHmm");
    }

    private String getRealOrderSn(String orderSn) {
        if (orderSn.startsWith("S")) {
            return orderSn.substring(1, orderSn.length());
        }
        return orderSn;
    }

    /**
     * 组装开票明细信息
     *
     * @param orderDO
     * @param invoiceOrderNo
     * @param agencyId
     * @return
     */
    private SaveScanTempReq buildInvoiceContent(OrderDO orderDO, final String invoiceOrderNo, final Integer agencyId) {
        List<InvoiceDetail> invoiceDetailList = Lists.newArrayList();
        if (OrderTypeEnum.isChineseMedicineType(orderDO.getOrderType())) {
            // 中药或者协定方不用展示明细,调用之前的方法直接拼装
            int price = getPrice(orderDO);
            if (price > 0) {
                invoiceDetailList.add(getChineseMedicineInvoiceDetail((new BigDecimal(price).divide(new BigDecimal(100))).toString(), "1"));
            }
        } else if (OrderTypeEnum.isWesternOrHealthType(orderDO.getOrderType())) {
            // 西药或者健康用品查询税收编码配置
            List<OrderItemDO> orderItemDOS = orderItemService.findItemsByOrderSn(orderDO.getOrderSn());

            Map<String, OrderItemDO> uniqueKeyOrderItemDoMap = Maps.newHashMapWithExpectedSize(orderItemDOS.size());
            Set<String> skuCodes = Sets.newHashSetWithExpectedSize(orderItemDOS.size());
            orderItemDOS.forEach(orderItemDO -> {
                uniqueKeyOrderItemDoMap.put(orderItemDO.getBusinessId() + "_" + orderItemDO.getSkuCode(), orderItemDO);
                skuCodes.add(orderItemDO.getSkuCode());
            });
            // 获取税率等信息
            Map<String, ProductInvoiceConfigVO> skuInvoiceInfoToMap = storeSkuRemotePlusService.getSkuInvoiceInfoToMap(skuCodes);
            uniqueKeyOrderItemDoMap.forEach((uniqueKey, orderItemDO) -> {
                ProductInvoiceConfigVO invoiceInfo = skuInvoiceInfoToMap.get(orderItemDO.getSkuCode());
                InvoiceDetail invoiceDetail = new InvoiceDetail();
                invoiceDetail.setSkuCode(orderItemDO.getSkuCode());
                invoiceDetail.setGoodsName(orderItemDO.getSkuName());
                invoiceDetail.setWithTaxFlag("1");
                invoiceDetail.setNum(orderItemDO.getQuantity().toString());
                invoiceDetail.setPrice(orderItemDO.getProductAmount().toString());
                invoiceDetail.setGoodsCode(Objects.isNull(invoiceInfo) ? InvoiceConstant.MAYCUR_PRODUCT_BIZ_CODE : invoiceInfo.getInvoiceCode());
                invoiceDetail.setTaxRate(Objects.isNull(invoiceInfo) ? "0.00" : String.valueOf(invoiceInfo.getTaxRate()));
                if (Objects.isNull(invoiceInfo) || Objects.equals(0, invoiceInfo.getTaxRate())) {
                    invoiceDetail.setFavouredPolicyFlag("1");
                    invoiceDetail.setFavouredPolicyName("免税");
                    invoiceDetail.setZeroRateFlag("1");
                }
                invoiceDetailList.add(invoiceDetail);
            });
        }
        if (CollectionUtils.isEmpty(invoiceDetailList)) {
            log.error("开票明细为空，无法开票, orderSn:{}", orderDO.getOrderSn());
            throw new BusinessException("开票明细为空，无法开票");
        }
        saveInvoiceDetailData(invoiceDetailList, invoiceOrderNo);
        NuonuoInvoiceProperties properties = getInvoicePropertiesByAgencyId(agencyId);
        SaveScanTempReq saveScanTempReq = buildCommonSaveScanTempReq(invoiceOrderNo, properties, properties.getCallBackUrl());
        saveScanTempReq.setDetail(invoiceDetailList);
        return saveScanTempReq;
    }

    /**
     * 保存订单发票明细记录
     *
     * @param invoiceDetailList
     * @param invoiceOrderNo
     */
    private void saveInvoiceDetailData(List<InvoiceDetail> invoiceDetailList, String invoiceOrderNo) {
        List<InvoiceSaoMaDetail> invoiceSaoMaDetails = invoiceDetailList.stream().map(e -> InvoiceSaoMaDetail.builder()
                .spbm(e.getGoodsCode())
                .goodsname(e.getGoodsName())
                .num(e.getNum())
                .hsbz(e.getWithTaxFlag())
                .taxrate(e.getTaxRate())
                .price(e.getPrice())
                .lslbs(e.getZeroRateFlag())
                .zzstsgl(e.getFavouredPolicyName())
                .yhzcbs(e.getFavouredPolicyFlag())
                .spec(e.getSpecType())
                .unit(e.getUnit())
                .build()).collect(Collectors.toList());
        InvoiceDetailMongoDO invoiceDetailEntity = InvoiceDetailMongoDO.builder()
                .orderNo(invoiceOrderNo)
                .details(invoiceSaoMaDetails)
                .build();
        invoiceDetailMongoDAO.upsert(invoiceDetailEntity);
    }

    /**
     * 组装发票信息
     *
     * @param invoiceOrderNo
     * @param properties
     * @param callBackUrl
     * @return
     */
    private SaveScanTempReq buildCommonSaveScanTempReq(final String invoiceOrderNo, final NuonuoInvoiceProperties properties, final String callBackUrl) {
        SaveScanTempReq saveScanTempReq = new SaveScanTempReq();
        saveScanTempReq.setOrderNo(invoiceOrderNo);
        saveScanTempReq.setSalerTaxNum(properties.getTaxnum());
        saveScanTempReq.setSalerAddress(properties.getSalerAddress());
        saveScanTempReq.setSalerTel(properties.getSalerTel());
        saveScanTempReq.setClerk(properties.getClerk());
        saveScanTempReq.setCallBackUrl(callBackUrl);
        saveScanTempReq.setInvoiceDate(DateUtils.dateToStr(LocalDateTime.now(), DateUtils.YY_MM_DD_HH_MM_SS));
        saveScanTempReq.setRemark(StringUtils.EMPTY);
        saveScanTempReq.setInvoiceLine("p");
        return saveScanTempReq;
    }

    /**
     * 组装红票信息
     *
     * @param properties
     * @param callBackUrl
     * @param orderInvoiceDO
     * @return
     */
    private SaveScanTempReq buildRedReq(final NuonuoInvoiceProperties properties, final String callBackUrl, final OrderInvoiceDO orderInvoiceDO) {
        SaveScanTempReq saveScanTempReq = buildCommonSaveScanTempReq(orderInvoiceDO.getNuonuoOrderSn(), properties, callBackUrl);
        saveScanTempReq.setBuyerName(orderInvoiceDO.getInvoiceTitle());
        saveScanTempReq.setBuyerTaxNum(orderInvoiceDO.getInvoiceTaxNo());
        saveScanTempReq.setBuyerTel(orderInvoiceDO.getBuyerTel());
        saveScanTempReq.setBuyerAddress(orderInvoiceDO.getBuyerAddress());
        saveScanTempReq.setBuyerAccount(orderInvoiceDO.getBuyerAccount());
        saveScanTempReq.setBuyerPhone(orderInvoiceDO.getUserPhone());
        saveScanTempReq.setInvoiceCode(orderInvoiceDO.getInvoiceCode());
        saveScanTempReq.setInvoiceNum(orderInvoiceDO.getInvoiceNum());
        saveScanTempReq.setInvoiceType(InvoiceTypeEnum.RED_INVOICE.getCode().toString());
        return saveScanTempReq;
    }

    /**
     * 获取需要开票的金额
     *
     * @param orderDO
     * @return
     */
    private Integer getPrice(OrderDO orderDO) {
        return orderDO.getProductTotalAmount() - getPostSaleReturnAmount(orderDO.getOrderSn());
    }

    /**
     * 根据订单号获取售后返回的钱
     *
     * @param orderSn
     * @return 分
     */
    private int getPostSaleReturnAmount(final String orderSn) {
        List<PostsaleDetailResponse> PostsaleDetailResponseList = postSale2OrderPlusService.getPostSaleOrderInfoByOrderSn(orderSn);
        if (CollectionUtils.isEmpty(PostsaleDetailResponseList)) {
            return 0;
        }
        return PostsaleDetailResponseList.stream()
                .map(postSaleDetailResponse -> {
                    if (Objects.isNull(postSaleDetailResponse.getReturnPrice())) {
                        return BigDecimal.ZERO;
                    } else {
                        return postSaleDetailResponse.getFreightReturn().compareTo(BigDecimal.ZERO) == -1 ? postSaleDetailResponse.getReturnPrice() : postSaleDetailResponse.getReturnPrice().subtract(postSaleDetailResponse.getFreightReturn());
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(new BigDecimal(100)).toBigInteger().intValue();
    }

    /**
     * 获取中药发票详情
     *
     * @param price
     * @return
     */
    private InvoiceDetail getChineseMedicineInvoiceDetail(final String price, final String num) {
        InvoiceDetail detail = new InvoiceDetail();
        // 这里不用区分是 中药处方还是协定方,反正用不上...
        detail.setGoodsName("中药配方颗粒");
        detail.setWithTaxFlag("1"); //单价含税标志 是 0:不含税,1:含税 目前只支持含税
        detail.setNum(num);
        detail.setPrice(price);
        detail.setGoodsCode("3070202"); //医疗服务 商品编码：3070202
        detail.setFavouredPolicyFlag("1");
        detail.setFavouredPolicyName("免税");
        detail.setZeroRateFlag("1");
        detail.setTaxRate("0");
        return detail;
    }

    private NuonuoInvoiceProperties getInvoicePropertiesByAgencyId(Integer agencyId) {
        if (Objects.equals(AgencyConstant.HAINAN_AGENCY, agencyId)) {
            return invoiceConfig.hainanNuonuoInvoiceProperties();
        }
        if (Objects.equals(AgencyConstant.TONGLU_AGENCY, agencyId)) {
            return invoiceConfig.tongluNuonuoInvoiceProperties();
        }
        throw new BusinessException("agencyId不存在");
    }

    @Override
    public void applyRedInvoice(String orderSn) {
        OrderInvoiceDO blueOrderInvoiceDO = checkBeforeRefundInvoice(orderSn);
        invoiceRefund(blueOrderInvoiceDO);
    }

    public void invoiceRefund(OrderInvoiceDO blueOrderInvoiceDO) {
        log.error("invoiceRefund start orderSn:{}", blueOrderInvoiceDO.getOrderSn());
        OrderInvoiceDO redOrderInvoiceDO = this.lambdaQuery()
                .eq(OrderInvoiceDO::getOrderSn, blueOrderInvoiceDO.getOrderSn())
                .eq(OrderInvoiceDO::getInvoiceType, InvoiceTypeEnum.RED_INVOICE.getCode())
                .one();
        if (Objects.nonNull(redOrderInvoiceDO) &&
                (Objects.equals(redOrderInvoiceDO.getInvoiceStatus(), InvoiceStatusEnum.IN_INVOICE.getCode())
                        || Objects.equals(redOrderInvoiceDO.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode())
                        || Objects.equals(redOrderInvoiceDO.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_FAIL.getCode()))) {
            log.info("orderInvoiceRefund 开红票时查询原先已处理完 orderSn={}", blueOrderInvoiceDO.getOrderSn());
            return;
        }
        redOrderInvoiceDO = saveRedInvoiceDO(redOrderInvoiceDO, blueOrderInvoiceDO);
        sendOrderInvoice(redOrderInvoiceDO.getOrderSn(), InvoiceTypeEnum.RED_INVOICE.getCode(), null, true);
        String json = redInvoiceSendNuoNuo(redOrderInvoiceDO);
        redInvoiceResponse(redOrderInvoiceDO, json);
    }

    /**
     * 红票响应处理
     *
     * @param redOrderInvoiceDO
     * @param json
     */
    private void redInvoiceResponse(OrderInvoiceDO redOrderInvoiceDO, String json) {
        JSONObject response = JSONObject.parseObject(json);
        if (response.get("code") != null && response.get("code").toString().equals(NUONUO_SUCCESS_CODE)) {
            log.info("开红票申请成功 orderSn{} response{}", redOrderInvoiceDO.getOrderSn(), response);
            updateRedInvoiceStatus(redOrderInvoiceDO, InvoiceStatusEnum.IN_INVOICE.getCode(), response);
        } else if (response.get("code") != null && "E9106".equals(response.get("code").toString())) {
            log.info("开红票重复申请-E9106订单编号不能重复 orderSn{} response{} ", redOrderInvoiceDO.getOrderSn(), response);
            updateRedInvoiceStatus(redOrderInvoiceDO, InvoiceStatusEnum.IN_INVOICE.getCode(), response);
        } else if (response.get("code") != null && "E9103".equals(response.get("code").toString())) {
            log.info("开红票重复申请-该发票不能重复冲红 orderSn{} response{} ", redOrderInvoiceDO.getOrderSn(), response);
            updateRedInvoiceStatus(redOrderInvoiceDO, InvoiceStatusEnum.IN_INVOICE.getCode(), response);
        } else {
            log.info("开红票申请失败 orderSn{} response{}", redOrderInvoiceDO.getOrderSn(), response);
            updateRedInvoiceStatus(redOrderInvoiceDO, InvoiceStatusEnum.INVOICE_FAIL.getCode(), response);
        }
    }

    /**
     * 发送红票信息到诺诺
     *
     * @param redOrderInvoiceDO
     * @return
     */
    public String redInvoiceSendNuoNuo(OrderInvoiceDO redOrderInvoiceDO) {
        OrderDO orderDO = checkOrderByOrderSn(getRealOrderSn(redOrderInvoiceDO.getOrderSn()));
        final String orderNo = redOrderInvoiceDO.getOrderSn();
        InvoiceDetailMongoDO invoiceDetailMongoDO = invoiceDetailMongoDAO.getByOrderNo(orderNo);
        if (Objects.isNull(invoiceDetailMongoDO)) {
            log.error("Mongo recordData的invoice_detail集合中找不到该订单发票明细记录, orderNo={}", orderNo);
            throw new BusinessException("获取诺诺正票数据失败");
        }
        List<InvoiceSaoMaDetail> invoiceDetailEntityDetails = invoiceDetailMongoDO.getDetails();
        if (org.springframework.util.CollectionUtils.isEmpty(invoiceDetailEntityDetails)) {
            log.error("Mongo recordData的invoice_detail集合中该订单发票明细记录为空, orderNo={}", orderNo);
            throw new BusinessException("获取诺诺正票数据失败");
        }
        InvoiceSaoMaDetail invoiceDetailMongo = invoiceDetailEntityDetails.get(0);
        List<InvoiceDetail> invoiceDetailList = Lists.newArrayList(getChineseMedicineInvoiceDetail((new BigDecimal(invoiceDetailMongo.getPrice())).toString(), "-1"));
        Integer agencyId = productChinesePlusService.getAgencyIdByStoreId(orderDO.getStoreId()).intValue();
        NuonuoInvoiceProperties properties = getInvoicePropertiesByAgencyId(agencyId);
        SaveScanTempReq saveScanTempReq = buildRedReq(properties, properties.getCallBackUrl(), redOrderInvoiceDO);
        saveScanTempReq.setInvoiceDetail(invoiceDetailList);
        final String appKey = properties.getAppKey();
        final String appSecret = properties.getAppSecret();
        final String token = getAppToken(agencyId, orderNo);
        final String method = "nuonuo.ElectronInvoice.requestBillingNew";
        final String content = "{" + "\"order\":" + JSONObject.toJSONString(saveScanTempReq) + "}";
        final String url = "https://sdk.nuonuo.com/open/v1/services";
        final String senid = UUID.randomUUID().toString().replace("-", "");
        //调用开票申请接口
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        final String json = sdk.sendPostSyncRequest(url, senid, appKey, appSecret, token, saveScanTempReq.getSalerTaxNum(), method, content);
        log.info("诺诺开红票提交和返回详情 url={} senid={} appKey={} appSecret={} token={} salerTaxNum={} method={}| request={} response={} ", url, senid, appKey, appSecret, token, saveScanTempReq.getSalerTaxNum(), method, content, json);
        if (StringUtils.isEmpty(json)) {
            log.error("诺诺开红票申请返回空orderSn={} url={} senid={} appKey={} appSecret={} token={} salerTaxNum={} method={}| request={} response={} ", url, senid, appKey, appSecret, token, saveScanTempReq.getSalerTaxNum(), method, content, json);
            throw new RuntimeException("诺诺开红票返回空 orderSn=" + redOrderInvoiceDO.getOrderSn());
        }
        return json;
    }

    private String getAppToken(final Integer agencyId, final String orderNo) {
        String token = b2cRemotePlusService.getAppToken(agencyId);
        if (StringUtils.isBlank(token)) {
            log.error("getAppToken : {} 获取诺诺发票token为空", orderNo);
            throw new RuntimeException("获取诺诺发票token为空");
        }
        return token;
    }

    @Override
    public OrderInvoiceDO checkBeforeRefundInvoice(String orderSn) {
        OrderInvoiceDO blueOrderInvoiceDO = checkBlueInvoice(orderSn);
        checkPostSaleStatus(orderSn);
        blueOrderInvoiceDO = checkDurationDays(blueOrderInvoiceDO);
        OrderInvoiceDO refundOrderInvoice = this.lambdaQuery()
                .eq(OrderInvoiceDO::getOrderSn, orderSn)
                .eq(OrderInvoiceDO::getInvoiceType, InvoiceTypeEnum.RED_INVOICE.getCode())
                .in(OrderInvoiceDO::getInvoiceStatus, Arrays.asList(InvoiceStatusEnum.IN_INVOICE.getCode(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode(), InvoiceStatusEnum.INVOICE_FAIL.getCode()))
                .orderByDesc(OrderInvoiceDO::getId)
                .last("limit 1")
                .one();
        if (Objects.nonNull(refundOrderInvoice)) {
            log.error("refundInvoice 开红票时,已存在红票记录 orderSn={}", orderSn);
            throw new BusinessException("当前发票已经申请过重开，无法再次申请");
        }
        return blueOrderInvoiceDO;
    }

    private void checkPostSaleStatus(String orderSn) {
        Map<String, Integer> map = postSale2OrderPlusService.getAllCountByOrderSns(Lists.newArrayList(orderSn), Lists.newArrayList(PostsaleStatusEnum.NO_RECEIVED_NO_REFUND.getCode(), PostsaleStatusEnum.RECEIVED_NO_REFUND.getCode(), PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode()));
        if (MapUtils.isNotEmpty(map)) {
            throw new BusinessException("暂无法申请发票");
        }
    }

    @Override
    public InvoiceButtonVO button(String orderSn) {
        InvoiceButtonVO invoiceButtonVO = new InvoiceButtonVO();
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("订单不存在");
        }
        OrderInvoiceDO orderInvoice = findLastInvoiceByOrderSnAndType(orderSn, null);
        if (ObjectUtil.isNull(orderInvoice)) {
            invoiceButtonVO.setInvoiceButton(1);
        } else if (ObjectUtil.equals(orderInvoice.getInvoiceType(), InvoiceTypeEnum.POSITIVE_INVOICE.getCode())) {
            if (ObjectUtil.notEqual(orderInvoice.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode())) {
                invoiceButtonVO.setInvoiceButton(2);
            } else {
                invoiceButtonVO.setInvoiceButton(3);
            }
        } else if (ObjectUtil.equals(orderInvoice.getInvoiceType(), InvoiceTypeEnum.RED_INVOICE.getCode())) {
            invoiceButtonVO.setInvoiceButton(3);
            if (ObjectUtil.equals(orderInvoice.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode())) {
                invoiceButtonVO.setInvoiceRefundButton(1);
            }
        }
        return invoiceButtonVO;
    }

    @Override
    public void allInvoiceSaleCallback(String content) throws BusinessException {
        if (StringUtils.isEmpty(content)) {
            throw new BusinessException("诺诺回调content为空");
        }
        JSONObject jsonObject = JSONObject.parseObject(content);
        String nuonuoInvoiceStatus = jsonObject.getString("c_status");
        String nuonuoOrderSn = jsonObject.getString("c_orderno");
        log.info("诺诺发票状态（1：开票完成、2：开票失败、3：开票成功签章失败（电票时）） nuonuoInvoiceStatus : {}", nuonuoInvoiceStatus);
        if (Arrays.asList("2", "3").contains(nuonuoInvoiceStatus)) {
            processCallbackFailInvoice(content, jsonObject);
            return;
        }
        Integer invoiceType = getInvoiceTypeByJson(jsonObject);
        OrderInvoiceDO orderInvoice = findOrderInvoiceByNuonuoOrderSn(nuonuoOrderSn, invoiceType);
        if (Objects.isNull(orderInvoice)) {
            log.error("诺诺h5回调未找到 nuonuoOrderSn : {}", nuonuoOrderSn);
            return;
        }
        if (Objects.equals(orderInvoice.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode())
                || Objects.equals(orderInvoice.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_FAIL.getCode())) {
            log.info("诺诺h5回调已处理 nuonuoOrderSn : {}", nuonuoOrderSn);
            return;
        }
        updateInvoiceSuccess(orderInvoice, jsonObject);
    }

    @Override
    public NuonuoResponse invoiceCallback(InvoiceCallbackRequest request) throws BusinessException {
        log.info("诺诺开票回调开始 operater={}, content={}, orderno={}, isSuccess={}", request.getOperater(), request.getContent(), request.getOrderno(), request.getIsSuccess());
        if (isInvoiceApply(request.getOperater())) {
            log.info("invoiceApplyHandler callback, orderno : {}", request.getOrderno());
            return invoiceApplyHandler(request.getIsSuccess(), request.getOrderno());
        } else if (isCallback(request.getOperater())) {
            log.info("allInvoiceSaleCallback callback, content : {}", request.getContent());
            this.allInvoiceSaleCallback(request.getContent());
        }
        return new NuonuoResponse().setStatus(RESPONSE_SUCCESS_CODE).setMsg(RESPONSE_SUCCESS_MSG);
    }

    /**
     * 获取最近一张发票
     *
     * @param orderSn
     * @return
     */
    public OrderInvoiceDO findOrderInvoice(String orderSn) {
        LambdaQueryWrapper<OrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OrderInvoiceDO>()
                .eq(OrderInvoiceDO::getOrderSn, orderSn)
                .eq(OrderInvoiceDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(OrderInvoiceDO::getId);
        List<OrderInvoiceDO> orderInvoiceDOList = baseMapper.selectList(queryWrapper);
        return CollectionUtil.isEmpty(orderInvoiceDOList) ? null : orderInvoiceDOList.get(0);
    }

    /**
     * 根据订单编号和订单开票类型,查询开票信息
     *
     * @param orderSn
     * @param invoiceType
     * @author liuqiuyi
     * @date 2022/12/1 16:16
     */
    @Override
    public OrderInvoiceDO findOrderInvoiceByOrderSnAndType(String orderSn, Integer invoiceType) {
        LambdaQueryWrapper<OrderInvoiceDO> queryWrapper = new LambdaQueryWrapper<OrderInvoiceDO>()
                .eq(OrderInvoiceDO::getOrderSn, orderSn)
                .eq(OrderInvoiceDO::getInvoiceType, invoiceType)
                .eq(OrderInvoiceDO::getExpireStatus, YesNoEnum.YES.getValue())
                .eq(OrderInvoiceDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(OrderInvoiceDO::getId);
        List<OrderInvoiceDO> orderInvoiceDOList = baseMapper.selectList(queryWrapper);
        return CollectionUtil.isEmpty(orderInvoiceDOList) ? null : orderInvoiceDOList.get(0);
    }

    @Override
    public InvoiceBuildResponse meiKeBuildInvoiceInfo(String orderSn) {
        InvoiceBuildResponse response = new InvoiceBuildResponse();
        //初始设置为待开票
        response.setInvoiceStatus(InvoiceStatusEnum.WAIT_INVOICE.getCode());
        OrderInvoiceDO orderInvoice = findOrderInvoice(orderSn);
        //之前开过票，直接返回开票信息
        if (null != orderInvoice) {
            response = BeanUtil.toBean(orderInvoice, InvoiceBuildResponse.class);
        }
        //未开过票，需要组装发票返回信息
        OrderDO orderDO = checkOrderByOrderSn(orderSn);
        int price = getPrice(orderDO);
        response.setInvoiceAmount(BigDecimalUtil.fen2Yuan(price));
        //根据订单编号查询订单实付金额；查询售后金额；计算开票金额
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meiKeBuildInvoice(InvoiceBuildRequest invoiceBuildRequest) {
        String orderSn = invoiceBuildRequest.getOrderSn();
        log.info("meiKeSaveOrderInvoice start orderSn : {}", orderSn);
        log.info("检验订单号, orderSn : {}", orderSn);
        OrderDO orderDO = checkOrderByOrderSn(orderSn);
        log.info("meiKeBuildInvoice start invoiceBuildRequest : {}", JSON.toJSONString(invoiceBuildRequest));
        InvoiceBuildResponse invoiceBuildResponse = this.meiKeBuildInvoiceInfo(invoiceBuildRequest.getOrderSn());
        log.info("meiKeBuildInvoice,invoiceBuildResponse{}", JSON.toJSONString(invoiceBuildResponse));
        if (NumberUtils.equalBigDecimal(BigDecimal.ZERO, invoiceBuildResponse.getInvoiceAmount())) {
            throw new BusinessException("总开票金额为0，无法开票");
        }
        invoiceBuildRequest.setInvoiceAmount(invoiceBuildResponse.getInvoiceAmount());
        checkPostSaleStatus(orderSn);
        checkRedInvoiceStatus(orderSn);
        OrderInvoiceDO orderInvoiceDO = this.findOrderInvoice(orderSn);
        //最近一张是蓝票 校验时间
        if (Objects.nonNull(orderInvoiceDO) && Objects.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.POSITIVE_INVOICE.getCode())) {
            if (Objects.isNull(orderInvoiceDO.getResultUrl())) {
                //更新此发票为失效
                orderInvoiceDO.setExpireStatus(YesNoEnum.NO.getValue());
                this.updateById(orderInvoiceDO);
                sendMeiKeBuildInvoice(orderDO, orderSn, invoiceBuildRequest, getInvoiceOrderNo(orderSn));
            }
        } else if (Objects.nonNull(orderInvoiceDO) && Objects.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.RED_INVOICE.getCode())) {
            //红票直接重新生成
            sendMeiKeBuildInvoice(orderDO, orderSn, invoiceBuildRequest, getInvoiceOrderNo(orderSn));
        }
        sendMeiKeBuildInvoice(orderDO, orderSn, invoiceBuildRequest, orderSn);
    }

    @Override
    public MaycurCallbackResponse maycurInvoiceCallback(MaycurInvoiceCallBackRequest request) throws BusinessException {
        BizData bizData = request.getCalloutParams().getBizData();
        String orderSn = request.getOrderSn();
        String bizCode = request.getBizCode();
        if (checkOrderSn(orderSn)) {
            Integer invoiceType = bizData.getIsRed() ? InvoiceTypeEnum.RED_INVOICE.getCode() : InvoiceTypeEnum.POSITIVE_INVOICE.getCode();
            OrderInvoiceDO orderInvoice = findOrderInvoiceByNuonuoOrderSn(bizCode, invoiceType);
            if (Objects.isNull(orderInvoice) || Objects.equals(orderInvoice.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode())) {
                log.error("maycur回调更新失败 nuonuoOrderSn : {}", bizCode);
                String format = String.format("orderSn:%s,bizCode:%s", orderSn, bizCode);
                return MaycurCallbackResponse.builder().success(Boolean.FALSE).message(format).build();
            }
            return maycurUpdateInvoiceSuccess(orderInvoice, bizData);
        }
        return null;
    }

    @Override
    public void reApplyMaycurInvoice(String orderSn) {
        OrderDO orderDO = checkOrderByOrderSn(orderSn);
        OrderInvoiceDO lastOrderInvoice = findOrderInvoice(orderSn);
        if (ObjectUtil.isNull(lastOrderInvoice)) {
            throw new BusinessException("暂未开具发票!");
        }
        if (ObjectUtil.equals(InvoiceTypeEnum.POSITIVE_INVOICE.getCode(), lastOrderInvoice.getInvoiceType())
                || ObjectUtil.notEqual(InvoiceStatusEnum.INVOICE_SUCCESS.getCode(), lastOrderInvoice.getInvoiceStatus())
        ) {
            throw new BusinessException("当前无法重新开票!");
        }
        checkPostSaleStatus(orderSn);
        checkRedInvoiceStatus(orderSn);
        OrderInvoiceDO lastBlueInvoice = findLastInvoiceByOrderSnAndType(orderSn, InvoiceTypeEnum.POSITIVE_INVOICE.getCode());
        LocalDateTime lastInvoiceTime = lastBlueInvoice.getChangedAt(); // 上次成功开蓝票时间
        int betweenDays = DateUtils.getDuration(LocalDateTime.now(), lastInvoiceTime);
        if (betweenDays > 90) {
            throw new BusinessException("发票开具超过90天无法申请重新开票，详询客服!");
        }
        InvoiceBuildRequest buildRequest = BeanUtil.toBean(lastBlueInvoice, InvoiceBuildRequest.class);
        //重新开蓝票
        buildRequest.setInvoiceAmount(BigDecimalUtil.fen2Yuan(getPrice(orderDO)));
        if (NumberUtils.equalBigDecimal(BigDecimal.ZERO, buildRequest.getInvoiceAmount())) {
            throw new BusinessException("总开票金额为0，无法开票");
        }
        String nuonuoOrderSn = getInvoiceOrderNo(orderSn);
        log.info("重新开具蓝票请求参数,requese:{}, nuonuoOrderSn:{}", JSONObject.toJSONString(buildRequest), nuonuoOrderSn);
        sendMeiKeBuildInvoice(orderDO, orderSn, buildRequest, nuonuoOrderSn);
    }

    @Override
    public void applyMaycurRedInvoice(String orderSn) {
        OrderInvoiceDO blueOrderInvoiceDO = checkBeforeRefundInvoice(orderSn);
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        int price = getPrice(orderDO);
        Integer lastBlueInvoiceAmount = blueOrderInvoiceDO.getInvoiceAmount();
        if (lastBlueInvoiceAmount <= price) {
            throw new BusinessException("蓝票金额小于等于应开票金额不红冲");
        }
        //订单退款发票冲红
        orderRefundApplyRedInvoice(blueOrderInvoiceDO);
    }

    @Override
    public OrderInvoiceDO findLastInvoiceByOrderSnAndType(String orderSn, Integer invoiceType) {
        OrderInvoiceDO orderInvoice = null;
        if (StrUtil.isEmpty(orderSn)) {
            return orderInvoice;
        }
        orderInvoice = this.lambdaQuery()
                .eq(OrderInvoiceDO::getOrderSn, orderSn)
                .eq(ObjectUtil.isNotNull(invoiceType), OrderInvoiceDO::getInvoiceType, invoiceType)
                .orderByDesc(OrderInvoiceDO::getId)
                .last("limit 1").one();
        return orderInvoice;
    }

    private boolean checkOrderSn(String nuonuoOrderSn) {
        // 二次开票会加 S 前缀
        if (nuonuoOrderSn.startsWith("S")) {
            nuonuoOrderSn = nuonuoOrderSn.substring(1, nuonuoOrderSn.length());
        }
        if (nuonuoOrderSn.startsWith("R")) {
            nuonuoOrderSn = nuonuoOrderSn.substring(1, StringUtils.indexOf(nuonuoOrderSn, "-"));
        }
//        if (OrderTypeEnum.checkB2cOrder(nuonuoOrderSn)) {
//            // b2c 产生的
//            return false;
//        }
        return true;
    }

    public void sendMeiKeBuildInvoice(OrderDO orderDO, String orderSn, InvoiceBuildRequest invoiceBuildRequest, String invoiceOrderNo) {
        log.info("发送蓝票信息到每刻,orderSn:{},invoiceOrderNo:{}", orderSn, invoiceOrderNo);
        //保存发票主表
        Long invoiceId = saveMeiKeInvoiceDO(orderSn, orderDO, invoiceOrderNo, invoiceBuildRequest);
        log.info("保存发票主表成功,orderSn:{},invoiceOrderNo:{} invoiceId:{}", orderSn, invoiceOrderNo, invoiceId);
        //保存发票子表
        this.saveBlueInvoiceDOItem(orderDO, invoiceOrderNo, invoiceId);
        Long agencyId = productChinesePlusService.getAgencyIdByStoreId(orderDO.getStoreId());
        maycurInvoiceApply(invoiceBuildRequest, agencyId, invoiceId, orderDO);
    }

    private void maycurInvoiceApply(InvoiceBuildRequest request, Long agencyId, Long invoiceId, OrderDO order) {
        OrderInvoiceDO orderInvoiceDO = getById(invoiceId);
        if (ObjectUtil.isNull(orderInvoiceDO)) {
            throw new BusinessException("开票记录不存在,无法申请开票!");
        }
        boolean isBlueInvoice = ObjectUtil.equals(InvoiceTypeEnum.POSITIVE_INVOICE.getCode(), orderInvoiceDO.getInvoiceType());
        log.info("maycurInvoiceApply 每刻开{}申请, thirdOrderSn:{}", isBlueInvoice ? "蓝票" : "红票", orderInvoiceDO.getNuonuoOrderSn());
        InvoicingRequest invoicingRequest = new InvoicingRequest();
        invoicingRequest.setFormSubTypeBizCode(InvoiceConstant.MAYCUR_FORM_SUB_TYPE_BIZ_CODE);
        invoicingRequest.setBizCode(orderInvoiceDO.getNuonuoOrderSn());
        invoicingRequest.setClientLegalEntityOaDto(buildClientLegalEntityOaDtoParam(request));
        invoicingRequest.setLegalEntityBizCode(agencyId.toString());
        invoicingRequest.setEstimatedInvoiceType(MaycurInvoiceTypeEnum.ELECTRONIC_VAT.getValue());
        invoicingRequest.setApplicantBizCode(InvoiceConstant.MAYCUR_APPLICANT_BIZ_CODE);
        invoicingRequest.setPhoneNumber(request.getBusinessPhone());
        String receiveEmail = request.getReceiveEmail();
        invoicingRequest.setEmail(receiveEmail);
        invoicingRequest.setAddress(request.getBusinessAddress());
        //扩展字段订单号，后台表头展示
        invoicingRequest.setCustomObject(new JSONObject() {{
            put("orderBizCode", request.getOrderSn());
        }});
        invoicingRequest.setAutoSendMail(StrUtil.isEmpty(receiveEmail) ? false : isBlueInvoice);
        invoicingRequest.setItems(buildInvoiceItemsParam(request, orderInvoiceDO, order.getOrderType()));
        invoicingRequest.setHasRedInvoice(!isBlueInvoice);
        invoicingRequest.setApplicationComment("订单号:" + order.getOrderSn() + "\r\n订单时间:" + DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(order.getCreatedAt()));

        log.info("每刻开票请求参数,thirdOrderSn:{}, request:{}", orderInvoiceDO.getNuonuoOrderSn(), JSONObject.toJSONString(invoicingRequest));
        Result<Void> result = maycurRemoteApi.importOrUpdateInvoiceApply(Arrays.asList(invoicingRequest));
        if (null == result || !result.isSuccess()) {
            log.info("maycurInvoiceApply,result:{}", result);
            throw new BusinessException("申请开票失败，请联系客服处理");
        }
    }

    private List<InvoiceItems> buildInvoiceItemsParam(InvoiceBuildRequest request, OrderInvoiceDO orderInvoiceDO, Integer orderType) {
        List<InvoiceItems> items = Lists.newArrayList();
        /**
         * 【新收费模式】
         *  非健康服务方订单: 统一维护成 '*医疗服务*医药费'
         *  健康服务方订单: 订单明细 + '*医疗服务*医药费'
         */
        if (!OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderType)) {
            InvoiceItems invoiceItems = new InvoiceItems();
            //业务编码非必填
            invoiceItems.setBizCode(request.getOrderSn());
            invoiceItems.setProductBizCode(InvoiceConstant.MAYCUR_PRODUCT_BIZ_CODE);
            invoiceItems.setInvoiceName("医药费");
            invoiceItems.setQuantity(BigDecimal.valueOf(1));
            invoiceItems.setForexName(InvoiceConstant.MAYCUR_FOREX_NAME);
            invoiceItems.setExchangeRate(InvoiceConstant.MAYCUR_EXCHANGE_RATE);
            invoiceItems.setTaxClassShortCode(InvoiceConstant.TAX_CODE);
            invoiceItems.setAmountWithTax(request.getInvoiceAmount());
            invoiceItems.setFavarablePolicyType(MaycurInvoiceTaxTypeEnum.TAX_FREE.getValue());
            invoiceItems.setGroupId(request.getOrderSn());
            if (ObjectUtil.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.RED_INVOICE.getCode())) {
                OriginInvoice originInvoice = new OriginInvoice();
                OrderInvoiceDO lastBlueInvoice = findLastInvoiceByOrderSnAndType(request.getOrderSn(), InvoiceTypeEnum.POSITIVE_INVOICE.getCode());
                if (ObjectUtil.isNull(lastBlueInvoice)) {
                    log.error("orderSn:{}无法开红票", request.getOrderSn());
                    throw new BusinessException("无法开红票!");
                }
                originInvoice.setBlueInvoiceNumber(lastBlueInvoice.getInvoiceNum());
                invoiceItems.setBlueInvoiceDto(Arrays.asList(originInvoice));
                invoiceItems.setQuantity(BigDecimal.valueOf(-1));
                invoiceItems.setAmountWithTax(BigDecimal.valueOf(lastBlueInvoice.getInvoiceAmount()).divide(BigDecimal.valueOf(100)).negate());
            }
            invoiceItems.setTaxPercent(0.00);
            items.add(invoiceItems);
        } else {
            List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(request.getOrderSn());
            List<PostsaleDetailResponse.PostSaleItem> postSaleItems = getPostSaleItems(request.getOrderSn());
            Map<String, BigDecimal> postSaleItemPriceMap = Maps.newHashMap();
            Map<String, BigDecimal> postSaleItemCountMap = Maps.newHashMap();
            if (CollectionUtils.isNotEmpty(postSaleItems)) {
                postSaleItemPriceMap = postSaleItems.stream().collect(Collectors.toMap(PostsaleDetailResponse.PostSaleItem::getSkuCode, p -> Objects.isNull(p.getReturnPrice()) ? BigDecimal.ZERO : p.getReturnPrice(), BigDecimal::add));
                postSaleItemCountMap = postSaleItems.stream().collect(Collectors.toMap(PostsaleDetailResponse.PostSaleItem::getSkuCode, PostsaleDetailResponse.PostSaleItem::getReturnQuantity, BigDecimal::add));
            }
            Map<String, WesternMedicineSpecInfoVO> specCodeAndWesternMedicineSpecInfoVOMap = Maps.newHashMap();
            List<ProductInvoiceConfigVO> productInvoiceConfigVOList = productBussinessRemoteApi.getSkuInvoiceInfo(orderItemDOList.stream().map(OrderItemDO::getSkuCode).collect(Collectors.toSet())).getData();
            Map<String, ProductInvoiceConfigVO> SkuCodeAndProductInvoiceConfigVOMap = productInvoiceConfigVOList.stream().collect(Collectors.toMap(ProductInvoiceConfigVO::getSkuCode, Function.identity()));
            if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderType)) {
                List<WesternMedicineSpecInfoVO> westernMedicineSpecInfoVOList = westernMedicineRemoteApi.queryMedicineSpecInfoList(orderItemDOList.stream().map(OrderItemDO::getSpuCode).collect(Collectors.toList())).getData();
                specCodeAndWesternMedicineSpecInfoVOMap = westernMedicineSpecInfoVOList.stream().collect(Collectors.toMap(WesternMedicineSpecInfoVO::getSpecCode, Function.identity()));
            }
            BigDecimal amountWithTax = BigDecimal.ZERO;
            for (OrderItemDO orderItemDO : orderItemDOList) {
                InvoiceItems invoiceItem = new InvoiceItems();
                ProductInvoiceConfigVO productInvoiceConfigVO = SkuCodeAndProductInvoiceConfigVOMap.get(orderItemDO.getSkuCode());
                if (Objects.isNull(productInvoiceConfigVO) || productInvoiceConfigVO.getTaxRate() == 0) {
                    //0税率传免税
                    invoiceItem.setFavarablePolicyType(MaycurInvoiceTaxTypeEnum.TAX_FREE.getValue());
                    invoiceItem.setTaxPercent(0.00);
                } else {
                    double taxRate = Optional.ofNullable(productInvoiceConfigVO).map(s -> (double) s.getTaxRate() / 100).orElse(0.0);
                    invoiceItem.setTaxPercent(taxRate);
                }
                invoiceItem.setBizCode(String.valueOf(orderItemDO.getSkuId()));
                invoiceItem.setProductBizCode(InvoiceConstant.MAYCUR_PRODUCT_BIZ_CODE);
                BigDecimal returnQuantity = postSaleItemCountMap.get(orderItemDO.getSkuCode());
                BigDecimal itemNum = ObjectUtil.isNotNull(returnQuantity) ? new BigDecimal(orderItemDO.getQuantity()).subtract(returnQuantity) : new BigDecimal(orderItemDO.getQuantity());
                if (itemNum.compareTo(BigDecimal.ZERO) > 0) {
                    invoiceItem.setQuantity(itemNum);
                }
                invoiceItem.setForexName(InvoiceConstant.MAYCUR_FOREX_NAME);
                invoiceItem.setExchangeRate(InvoiceConstant.MAYCUR_EXCHANGE_RATE);
                invoiceItem.setTaxClassShortCode(ObjectUtil.equals(orderType, OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode()) ? productInvoiceConfigVO.getInvoiceCode() : InvoiceConstant.TAX_CODE);
                BigDecimal itemInvoiceAmount = getItemInvoiceAmount(postSaleItemPriceMap, orderItemDO);
                if (BigDecimal.ZERO.compareTo(itemInvoiceAmount) == 0) {
                    continue;
                }
                amountWithTax = amountWithTax.add(itemInvoiceAmount);
                invoiceItem.setAmountWithTax(itemInvoiceAmount);
                invoiceItem.setGroupId(request.getOrderSn());
                invoiceItem.setInvoiceName(orderItemDO.getSkuName());
                if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderType)) {
                    WesternMedicineSpecInfoVO westernMedicineSpecInfoVO = specCodeAndWesternMedicineSpecInfoVOMap.get(orderItemDO.getSpuCode());
                    invoiceItem.setApplicationVariant(Objects.nonNull(westernMedicineSpecInfoVO) ? westernMedicineSpecInfoVO.getSpecValue().toString() : " ");
                    invoiceItem.setApplicationUnit(Objects.nonNull(westernMedicineSpecInfoVO) ? westernMedicineSpecInfoVO.getSpecUnit() : " ");
                } else {
                    invoiceItem.setApplicationVariant(" ");
                    invoiceItem.setApplicationUnit(" ");
                }
                // 开红票
                if (ObjectUtil.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.RED_INVOICE.getCode())) {
                    OrderInvoiceDO lastBlueInvoice = findLastInvoiceByOrderSnAndType(request.getOrderSn(), InvoiceTypeEnum.POSITIVE_INVOICE.getCode());
                    if (ObjectUtil.isNull(lastBlueInvoice)) {
                        log.error("orderSn:{}无法开红票", request.getOrderSn());
                        throw new BusinessException("无法开红票!");
                    }
                    OriginInvoice originInvoice = new OriginInvoice();
                    originInvoice.setBlueInvoiceNumber(lastBlueInvoice.getInvoiceNum());
                    invoiceItem.setBlueInvoiceDto(Lists.newArrayList(originInvoice));
                    invoiceItem.setQuantity(BigDecimal.valueOf(-1));
                    invoiceItem.setAmountWithTax(BigDecimal.valueOf(lastBlueInvoice.getInvoiceAmount()).divide(BigDecimal.valueOf(100)).negate());
                }
                items.add(invoiceItem);
            }
            BigDecimal notMedicineAmountWithTax = request.getInvoiceAmount().subtract(amountWithTax);
            if (notMedicineAmountWithTax.compareTo(BigDecimal.ZERO) > 0) {
                InvoiceItems invoiceItem = new InvoiceItems();
                invoiceItem.setFavarablePolicyType(MaycurInvoiceTaxTypeEnum.TAX_FREE.getValue());
                invoiceItem.setTaxPercent(0.00);
                invoiceItem.setBizCode(String.valueOf(request.getOrderSn()));
                invoiceItem.setProductBizCode(InvoiceConstant.MAYCUR_PRODUCT_BIZ_CODE);
                invoiceItem.setQuantity(BigDecimal.valueOf(1));
                invoiceItem.setForexName(InvoiceConstant.MAYCUR_FOREX_NAME);
                invoiceItem.setExchangeRate(InvoiceConstant.MAYCUR_EXCHANGE_RATE);
                invoiceItem.setTaxClassShortCode(InvoiceConstant.TAX_CODE);
                invoiceItem.setAmountWithTax(notMedicineAmountWithTax.setScale(2, RoundingMode.HALF_UP));
                invoiceItem.setGroupId(request.getOrderSn());
                invoiceItem.setInvoiceName("医药费");
                invoiceItem.setApplicationVariant(" ");
                invoiceItem.setApplicationUnit(" ");
                if (ObjectUtil.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.RED_INVOICE.getCode())) {
                    OrderInvoiceDO lastBlueInvoice = findLastInvoiceByOrderSnAndType(request.getOrderSn(), InvoiceTypeEnum.POSITIVE_INVOICE.getCode());
                    if (ObjectUtil.isNull(lastBlueInvoice)) {
                        log.error("orderSn:{}无法开红票", request.getOrderSn());
                        throw new BusinessException("无法开红票!");
                    }
                    OriginInvoice originInvoice = new OriginInvoice();
                    originInvoice.setBlueInvoiceNumber(lastBlueInvoice.getInvoiceNum());
                    invoiceItem.setBlueInvoiceDto(Lists.newArrayList(originInvoice));
                    invoiceItem.setQuantity(BigDecimal.valueOf(-1));
                    invoiceItem.setAmountWithTax(BigDecimal.valueOf(lastBlueInvoice.getInvoiceAmount()).divide(BigDecimal.valueOf(100)).negate());
                }
                items.add(invoiceItem);
            }
        }
        return items;
    }

    private String dealPrescriptionName(String orderSn) {
        OrderDO subOrder = orderService.findByOrderSn(orderSn);
        if (null != subOrder) {
            Integer orderType = subOrder.getOrderType();
            if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderType)) {
                List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(subOrder.getOrderSn());
                List<OrderPrescriptionDO> orderPrescriptionDOList = orderPrescriptionService.findByOrderParentSnAndBusinessIdListAndType(subOrder.getParentOrderSn(), orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet()), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                if (CollectionUtil.isNotEmpty(orderPrescriptionDOList)) {
                    return orderPrescriptionDOList.iterator().next().getBusinessDesc();
                }
            }
        }
        return "中药配方颗粒";
    }

    private BigDecimal getItemInvoiceAmount(Map<String, BigDecimal> postSaleItemMap, OrderItemDO orderItemDO) {
        // 退款金额
        BigDecimal returnPrice = BigDecimal.valueOf(orderItemDO.getMedicineFee() * orderItemDO.getQuantity()).divide(BigDecimal.valueOf(orderItemDO.getOneSkuPayAmount() * orderItemDO.getQuantity()), 4, RoundingMode.HALF_UP).multiply(getReturnPrice(postSaleItemMap, orderItemDO.getSkuCode()));
        //BigDecimal returnPrice = getReturnPrice(postSaleItemMap, orderItemDO.getSkuCode());
        // 可开票金额 = 支付金额 - 已退款金额 ，需要注意要使用 payAmount 字段，不能直接使用单价 * 数量，否则在套餐场景下可能会存在精度丢失问题
        BigDecimal invoicePrice = BigDecimalUtil.fen2Yuan(BigDecimal.valueOf(orderItemDO.getMedicineFee() * orderItemDO.getQuantity())).subtract(returnPrice).setScale(2, RoundingMode.HALF_UP);
        //BigDecimal invoicePrice = BigDecimalUtil.fen2Yuan(BigDecimal.valueOf(orderItemDO.getPayAmount())).subtract(returnPrice);
        if (invoicePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("可开票金额小于0，无法申请发票");
        }
        log.info("当前订单编号:{},处方id:{},skuCode:{},退款金额为:{},可开票金额为:{}", orderItemDO.getOrderSn(), orderItemDO.getBusinessId(), orderItemDO.getSkuCode(), returnPrice, invoicePrice);
        return invoicePrice;
    }

    private BigDecimal getReturnPrice(Map<String, BigDecimal> postSaleItemMap, String skuCode) {
        if (CollectionUtil.isEmpty(postSaleItemMap)) { // 没有退款单
            return BigDecimal.ZERO;
        }
        BigDecimal returnPrice = postSaleItemMap.get(skuCode);
        if (Objects.isNull(returnPrice)) {
            return BigDecimal.ZERO;
        }
        return returnPrice;
    }

    private List<PostsaleDetailResponse.PostSaleItem> getPostSaleItems(String orderSn) {
        List<PostsaleDetailResponse> postsaleDetailResponseList = postSale2OrderPlusService.getPostSaleOrderInfoByOrderSn(orderSn);
        List<PostsaleDetailResponse.PostSaleItem> postSaleItems = Lists.newArrayList();
        if (CollectionUtils.isEmpty(postsaleDetailResponseList)) {
            return postSaleItems;
        }
        //未结束的售后订单信息
        List<PostsaleDetailResponse> postsaleDetailResponses = postsaleDetailResponseList.stream().filter(s -> PostsaleStatusEnum.NO_RECEIVED_NO_REFUND.getCode().equals(s.getPostsaleStatus())
                || PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode().equals(s.getPostsaleStatus())
                || PostsaleStatusEnum.RECEIVED_NO_REFUND.getCode().equals(s.getPostsaleStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(postsaleDetailResponses)) {
            throw new BusinessException("此订单有商品正处于售后流程,暂无法开票");
        }
        List<PostsaleDetailResponse> receivedPostsaleDetailResponses = postsaleDetailResponseList.stream().filter(p -> PostsaleStatusEnum.RECEIVED_REFUND.getCode().equals(p.getPostsaleStatus())).collect(Collectors.toList());
        if (receivedPostsaleDetailResponses.size() > 1) {
            throw new BusinessException("数据异常:存在多笔已退款的售后单");
        } else if (receivedPostsaleDetailResponses.size() == 1) {
            PostsaleDetailResponse postsaleDetailResponse = receivedPostsaleDetailResponses.get(0);
            postSaleItems = postsaleDetailResponse.getPostSaleItems();
            checkPostSaleItemsReturnAmount(postSaleItems);
        }
        return postSaleItems;
    }

    private void checkPostSaleItemsReturnAmount(List<PostsaleDetailResponse.PostSaleItem> postSaleItems) {
        if (CollectionUtils.isEmpty(postSaleItems)) {
            throw new BusinessException("发票金额异常，请联系客服处理");
        }
        for (PostsaleDetailResponse.PostSaleItem postSaleItem : postSaleItems) {
            double diffAmount = postSaleItem.getSalePrice().doubleValue() * postSaleItem.getReturnQuantity().doubleValue() - postSaleItem.getReturnPrice().doubleValue();
            if (Math.abs(diffAmount) > 1D) {
                throw new BusinessException("发票金额异常,请联系客服处理");
            }
        }
    }

    private ClientLegalEntityOaDto buildClientLegalEntityOaDtoParam(InvoiceBuildRequest request) {
        ClientLegalEntityOaDto oaDto = new ClientLegalEntityOaDto();
        oaDto.setInvoiceTitle(request.getInvoiceTitle());
        oaDto.setDutyParagraph(request.getInvoiceTaxNo());
        oaDto.setAddress(request.getBusinessAddress());
        oaDto.setPhone(request.getBusinessPhone());
        oaDto.setAccount(request.getBuyerAccount());
        oaDto.setBankBranchName(request.getAccountOpenBank());
        return oaDto;
    }

    private OrderInvoiceDO findOrderInvoiceByNuonuoOrderSn(String nuonuoOrderSn, Integer invoiceType) {
        if (StringUtils.isBlank(nuonuoOrderSn)) {
            throw new BusinessException("nuonuoOrderSn 不能为空");
        }
        OrderInvoiceDO orderInvoiceDO;
        if (Objects.isNull(invoiceType)) {
            orderInvoiceDO = this.lambdaQuery()
                    .eq(OrderInvoiceDO::getNuonuoOrderSn, nuonuoOrderSn)
                    .orderByDesc(OrderInvoiceDO::getId)
                    .last("limit 1").one();
        } else {
            orderInvoiceDO = this.lambdaQuery()
                    .eq(OrderInvoiceDO::getNuonuoOrderSn, nuonuoOrderSn)
                    .eq(OrderInvoiceDO::getInvoiceType, invoiceType)
                    .one();
        }
        return orderInvoiceDO;
    }

    private OrderInvoiceDO findOrderInvoiceById(Long id) {
        if (Objects.isNull(id)) {
            throw new BusinessException("id 不能为空");
        }
        return this.lambdaQuery().eq(OrderInvoiceDO::getId, id).one();
    }

    private boolean isInvoiceApply(String operater) {
        final String invoiceApply = "invoiceApply";
        if (invoiceApply.equals(operater)) {
            return true;
        }
        return false;
    }

    private boolean isCallback(String operater) {
        final String callback = "callback";
        if (callback.equals(operater)) {
            return true;
        }
        return false;
    }

    private NuonuoResponse invoiceApplyHandler(final Boolean isSuccess, final String nuonuoOrderSn) {
        if (Boolean.TRUE.equals(isSuccess)) {
            boolean updateResult = this.lambdaUpdate()
                    .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.IN_INVOICE.getCode())
                    .eq(OrderInvoiceDO::getNuonuoOrderSn, nuonuoOrderSn)
                    .update();
            if (updateResult) {
                OrderInvoiceDO orderInvoiceDO = this.lambdaQuery().eq(OrderInvoiceDO::getNuonuoOrderSn, nuonuoOrderSn).one();
                syncOrderInvoiceDOToMongo(orderInvoiceDO);
            }
            log.info("invoiceApplyHandler success, orderno : {}", nuonuoOrderSn);
            return new NuonuoResponse().setStatus(RESPONSE_SUCCESS_CODE).setMsg(RESPONSE_SUCCESS_MSG);
        } else {
            log.error("invoiceApplyHandler 开票申请回传返回处理失败，orderno : {}, isSuccess : {}", nuonuoOrderSn, isSuccess);
            return new NuonuoResponse().setStatus(RESPONSE_FAIL_CODE).setMsg(RESPONSE_FAIL_MSG);
        }
    }

    private Integer getInvoiceTypeByJson(JSONObject jsonObject) {
        Integer invoiceType;
        if (StringUtils.isNotEmpty(jsonObject.getString("c_hjje")) && !jsonObject.getString("c_hjje").contains("-")) {
            invoiceType = InvoiceTypeEnum.POSITIVE_INVOICE.getCode();
        } else if (StringUtils.isNotEmpty(jsonObject.getString("c_hjje")) && jsonObject.getString("c_hjje").contains("-")) {
            invoiceType = InvoiceTypeEnum.RED_INVOICE.getCode();
        } else {
            log.error("诺诺回调内容有错 content:{}", jsonObject.toJSONString());
            throw new BusinessException("诺诺回调内容有错");
        }
        return invoiceType;
    }

    /**
     * 开票失败，回调处理
     *
     * @param content
     * @param jsonObject
     */
    private void processCallbackFailInvoice(String content, JSONObject jsonObject) {
        log.error("（开票失败、开票成功签章失败时 ） content中只返回：发票流水号、发票状态、销方税号、失败原因 四个字段, content={}", content);
        String fpqqlsh = jsonObject.getString("c_fpqqlsh"); // 发票流水号
        OrderInvoiceDO orderInvoice = this.lambdaQuery().eq(OrderInvoiceDO::getInvoiceSerialNum, fpqqlsh).one();
        if (Objects.nonNull(orderInvoice)) {
            invoiceFail(orderInvoice, jsonObject.getString("c_errorMessage"));
        } else {
            log.error("诺诺h5回调未找到订单发票记录 fpqqlsh={}", fpqqlsh);
        }
    }

    /**
     * 红票响应处理,更新红票记录
     *
     * @param orderInvoice
     * @param invoiceStatus
     * @param response
     */
    public void updateRedInvoiceStatus(OrderInvoiceDO orderInvoice, Integer invoiceStatus, JSONObject response) {
        log.info("红票响应处理,更新红票记录");
        if (Objects.equals(invoiceStatus, InvoiceStatusEnum.IN_INVOICE.getCode())) {
            updateInInvoice(orderInvoice.getId(), response);
        } else if (Objects.equals(invoiceStatus, InvoiceStatusEnum.INVOICE_FAIL.getCode())) {
            invoiceFail(orderInvoice, response.toJSONString());
        } else {
            log.error("updateRedInvoiceStatus unknown status error orderSn : {}", orderInvoice.getOrderSn());
        }
    }

    private void invoiceFail(OrderInvoiceDO orderInvoice, String errorMessage) {
        updateInvoiceFail(orderInvoice.getId(), errorMessage);
        String warnContent = MessageFormat.format("诺诺开票失败，orderSn={0}, type={1}, errMsg={2}, time={3}", orderInvoice.getOrderSn(), orderInvoice.getInvoiceType(), errorMessage, LocalDateTime.now());
        log.error("诺诺开票失败 : {}", warnContent);
        List<String> listUser = Collections.singletonList(QyWeixinUserEnum.ALL.getCode());
        log.info("发送企业微信 invoiceNotifyUrl : {}", invoiceNotifyUrl);
        QiWeiMessageUtil.send(listUser, warnContent, invoiceNotifyUrl);
    }

    /**
     * 开票回调，回调更新发票信息
     *
     * @param orderInvoice
     * @param jsonObject
     */
    public void updateInvoiceSuccess(OrderInvoiceDO orderInvoice, JSONObject jsonObject) {
        boolean updateResult = this.lambdaUpdate()
                .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.INVOICE_SUCCESS.getCode())
                .set(OrderInvoiceDO::getIssueTime, LocalDateTime.now())
                .set(OrderInvoiceDO::getResultMsg, "回调成功")
                .set(OrderInvoiceDO::getChangedAt, LocalDateTime.now())
                .set(OrderInvoiceDO::getResultUrl, jsonObject.getString("c_jpg_url"))//查看发票h5地址
                .set(OrderInvoiceDO::getInvoiceFileUrl, jsonObject.getString("c_url"))//pdf地址
                .set(OrderInvoiceDO::getInvoiceSerialNum, jsonObject.containsKey("serialNo") ? jsonObject.getString("serialNo") : jsonObject.getString("c_fpqqlsh"))
                .set(OrderInvoiceDO::getInvoiceCode, jsonObject.getString("c_fpdm"))//开红票时发票代码不能为空,所以这里先存起来
                .set(OrderInvoiceDO::getInvoiceNum, jsonObject.getString("c_fphm"))//开红票时发票号码不能为空,所以这里先存起来
                //购方信息
                .set(OrderInvoiceDO::getUserPhone, jsonObject.getString("phone"))//发送短信的手机号
                .set(OrderInvoiceDO::getBuyerName, jsonObject.getString("buyername"))
                .set(OrderInvoiceDO::getInvoiceTitle, jsonObject.getString("buyername"))
                .set(OrderInvoiceDO::getInvoiceTaxNo, jsonObject.getString("taxnum"))
                .set(OrderInvoiceDO::getBuyerAddress, jsonObject.getString("address"))
                .eq(OrderInvoiceDO::getId, orderInvoice.getId())
                .update();
        sendOrderInvoice(orderInvoice.getNuonuoOrderSn(), null, null, updateResult);
    }

    public MaycurCallbackResponse maycurUpdateInvoiceSuccess(OrderInvoiceDO orderInvoice, BizData bizData) {
        boolean updateResult = this.lambdaUpdate()
                .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.INVOICE_SUCCESS.getCode())
                .set(OrderInvoiceDO::getIssueTime, LocalDateTime.now())
                .set(OrderInvoiceDO::getResultMsg, "回调成功")
                .set(OrderInvoiceDO::getChangedAt, LocalDateTime.now())
                .set(OrderInvoiceDO::getResultUrl, bizData.getPdfUrl())//查看发票h5地址
                .set(OrderInvoiceDO::getInvoiceFileUrl, bizData.getPdfUrl())//pdf地址
                .set(OrderInvoiceDO::getInvoiceSerialNum, bizData.getInvoiceNumber())
                .set(OrderInvoiceDO::getInvoiceCode, bizData.getInvoiceNumber())//开红票时发票代码不能为空,所以这里先存起来
                .set(OrderInvoiceDO::getInvoiceNum, bizData.getInvoiceNumber())//开红票时发票号码不能为空,所以这里先存起来
                .set(OrderInvoiceDO::getInvoiceAmount, bizData.getTotalPriceAndTax().multiply(new BigDecimal(100)).intValue())
                //购方信息
                .eq(OrderInvoiceDO::getId, orderInvoice.getId())
                .update();
        sendOrderInvoice(orderInvoice.getNuonuoOrderSn(), null, null, updateResult);
        return MaycurCallbackResponse.builder().success(Boolean.TRUE).build();
    }

    /**
     * 更新开票中状态
     *
     * @param id
     * @param response
     */
    private void updateInInvoice(Long id, JSONObject response) {
        boolean updateResult = this.lambdaUpdate()
                .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.IN_INVOICE.getCode())
                .set(OrderInvoiceDO::getApplyResultMsg, response.toJSONString())
                .set(OrderInvoiceDO::getChangedAt, LocalDateTime.now())
                .set(OrderInvoiceDO::getInvoiceSerialNum, response.getJSONObject("result") == null ? null : response.getJSONObject("result").getString("invoiceSerialNum"))
                .eq(OrderInvoiceDO::getId, id)
                .update();
        sendOrderInvoice(null, null, id, updateResult);
    }

    /**
     * 更新开票失败状态
     *
     * @param id
     * @param errorMessage
     */
    private void updateInvoiceFail(Long id, String errorMessage) {
        boolean updateResult = this.lambdaUpdate()
                .set(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.INVOICE_FAIL.getCode())
                .set(OrderInvoiceDO::getApplyResultMsg, errorMessage)
                .set(OrderInvoiceDO::getChangedAt, LocalDateTime.now())
                .eq(OrderInvoiceDO::getId, id)
                .update();
        sendOrderInvoice(null, null, id, updateResult);
    }

    /**
     * 每刻保存蓝票发票记录信息
     *
     * @param orderDO
     * @param invoiceOrderNo
     * @param invoiceBuildRequest
     */
    private Long saveMeiKeInvoiceDO(String orderSn, OrderDO orderDO, String invoiceOrderNo, InvoiceBuildRequest invoiceBuildRequest) {
        OrderInvoiceDO orderInvoiceDO = new OrderInvoiceDO()
                .setOrderId(orderDO.getId())
                .setOrderSn(orderSn)
                .setNuonuoOrderSn(invoiceOrderNo)
                .setInvoiceAmount(orderDO.getProductTotalAmount())
                .setUserId(orderDO.getUserId())
                .setInvoiceStatus(InvoiceStatusEnum.IN_INVOICE.getCode())
                .setInvoiceType(InvoiceTypeEnum.POSITIVE_INVOICE.getCode())
                .setInvoiceAmount(null == invoiceBuildRequest.getInvoiceAmount() ? 0 : BigDecimalUtil.yuan2Fen(invoiceBuildRequest.getInvoiceAmount()).intValue())
                .setInvoiceTitleType(invoiceBuildRequest.getInvoiceTitleType())
                .setInvoiceTitle(invoiceBuildRequest.getInvoiceTitle())
                .setInvoiceTaxNo(invoiceBuildRequest.getInvoiceTaxNo())
                .setAccountOpenBank(invoiceBuildRequest.getAccountOpenBank())
                .setBuyerAccount(invoiceBuildRequest.getBuyerAccount())
                .setBusinessAddress(invoiceBuildRequest.getBusinessAddress())
                .setBusinessPhone(invoiceBuildRequest.getBusinessPhone())
                .setReceiveEmail(invoiceBuildRequest.getReceiveEmail());
        orderInvoiceDO.setCreatedBy(UserUtil.getUserId().toString());
        orderInvoiceDO.setChangedBy(UserUtil.getUserId().toString());
        this.save(orderInvoiceDO);
        //同步至mongo
        syncOrderInvoiceDOToMongo(orderInvoiceDO);
        return orderInvoiceDO.getId();
    }

    /**
     * 保存发票子表
     *
     * @param orderDO
     * @param invoiceOrderNo
     * @param invoiceId
     */
    private void saveBlueInvoiceDOItem(OrderDO orderDO, String invoiceOrderNo, Long invoiceId) {
        Integer agencyId = productChinesePlusService.getAgencyIdByStoreId(orderDO.getStoreId()).intValue();
        SaveScanTempReq saveScanTempReq = buildInvoiceContent(orderDO, invoiceOrderNo, agencyId);
        List<InvoiceDetail> detail = saveScanTempReq.getDetail();
        InvoiceDetail invoiceDetail = detail.get(0);
        List<OrderItemDO> orderItems = orderItemService.findItemsByOrderSn(orderDO.getOrderSn());
        List<OrderInvoiceItemDO> orderInvoiceItemList = Lists.newArrayList();
        orderItems.forEach(item -> {
            OrderInvoiceItemDO orderInvoiceItemDO = new OrderInvoiceItemDO();
            orderInvoiceItemDO.setOrderType(orderDO.getOrderType());
            orderInvoiceItemDO.setInvoiceId(invoiceId);
            orderInvoiceItemDO.setNuonuoOrderSn(invoiceOrderNo);
            orderInvoiceItemDO.setOrderSn(orderDO.getOrderSn());

            BeanUtils.copyProperties(item, orderInvoiceItemDO);
            BeanUtils.copyProperties(invoiceDetail, orderInvoiceItemDO);
            orderInvoiceItemDO.setCreatedAt(LocalDateTime.now());
            orderInvoiceItemDO.setChangedAt(LocalDateTime.now());
            orderInvoiceItemList.add(orderInvoiceItemDO);
        });
        if (OrderTypeEnum.isWesternOrHealthType(orderDO.getOrderType())) {
            // 西药或者健康用品,转成 map 并重新设置,因为健康用品的税收编号不一致
            Map<String, InvoiceDetail> skuInvoiceMap = detail.stream().collect(Collectors.toMap(InvoiceDetail::getSkuCode, dto -> dto, (v1, v2) -> v1));
            orderInvoiceItemList.forEach(orderInvoiceItemDO -> {
                String skuCode = orderInvoiceItemDO.getSkuCode();
                if (skuInvoiceMap.containsKey(skuCode)) {
                    InvoiceDetail invoiceInfo = skuInvoiceMap.get(skuCode);
                    BeanUtils.copyProperties(invoiceInfo, orderInvoiceItemDO);
                    orderInvoiceItemDO.setSkuCode(invoiceInfo.getSkuCode());
                    orderInvoiceItemDO.setProductName(invoiceInfo.getGoodsName());
                }
            });
        }
        orderInvoiceItemService.saveBatch(orderInvoiceItemList);
    }

    /**
     * 保存红票发票记录信息
     *
     * @param redOrderInvoiceDO
     * @param blueOrderInvoiceDO
     * @return
     */
    private OrderInvoiceDO saveRedInvoiceDO(OrderInvoiceDO redOrderInvoiceDO, OrderInvoiceDO blueOrderInvoiceDO) {
        if (Objects.nonNull(redOrderInvoiceDO)) {
            return redOrderInvoiceDO;
        }
        redOrderInvoiceDO = new OrderInvoiceDO();
        redOrderInvoiceDO.setOrderId(blueOrderInvoiceDO.getOrderId());
        redOrderInvoiceDO.setOrderSn(blueOrderInvoiceDO.getOrderSn());
        redOrderInvoiceDO.setNuonuoOrderSn(blueOrderInvoiceDO.getNuonuoOrderSn());
        redOrderInvoiceDO.setUserId(blueOrderInvoiceDO.getUserId());
        redOrderInvoiceDO.setUserName(blueOrderInvoiceDO.getUserName());
        redOrderInvoiceDO.setUserPhone(blueOrderInvoiceDO.getUserPhone());
        redOrderInvoiceDO.setInvoiceType(InvoiceTypeEnum.RED_INVOICE.getCode());
        redOrderInvoiceDO.setInvoiceStatus(InvoiceStatusEnum.WAIT_INVOICE.getCode());
        redOrderInvoiceDO.setInvoiceTitle(blueOrderInvoiceDO.getInvoiceTitle());
        redOrderInvoiceDO.setInvoiceTaxNo(blueOrderInvoiceDO.getInvoiceTaxNo());
        redOrderInvoiceDO.setBuyerTel(blueOrderInvoiceDO.getBuyerTel());
        redOrderInvoiceDO.setBuyerAddress(blueOrderInvoiceDO.getBuyerAddress());
        redOrderInvoiceDO.setBuyerAccount(blueOrderInvoiceDO.getBuyerAccount());
        redOrderInvoiceDO.setInvoiceCode(blueOrderInvoiceDO.getInvoiceCode());
        redOrderInvoiceDO.setInvoiceNum(blueOrderInvoiceDO.getInvoiceNum());
        redOrderInvoiceDO.setCreatedAt(LocalDateTime.now());
        redOrderInvoiceDO.setInvoiceAmount(blueOrderInvoiceDO.getInvoiceAmount());
        this.save(redOrderInvoiceDO);
        return redOrderInvoiceDO;
    }

    private OrderInvoiceDO saveMaycurRedInvoiceDO(OrderInvoiceDO blueOrderInvoiceDO) {
        OrderInvoiceDO redOrderInvoiceDO = BeanUtil.toBean(blueOrderInvoiceDO, OrderInvoiceDO.class);
        redOrderInvoiceDO.setInvoiceType(InvoiceTypeEnum.RED_INVOICE.getCode());
        redOrderInvoiceDO.setInvoiceStatus(InvoiceStatusEnum.IN_INVOICE.getCode());
        redOrderInvoiceDO.setNuonuoOrderSn(getInvoiceOrderNo(blueOrderInvoiceDO.getOrderSn()));
        this.save(redOrderInvoiceDO);
        return redOrderInvoiceDO;
    }

    private OrderInvoiceDO checkBlueInvoice(final String orderSn) {
        log.info("开红票时校验,必须要有正票记录，才能开红票 orderSn={}", orderSn);
        OrderInvoiceDO blueOrderInvoiceDO = this.lambdaQuery()
                .eq(OrderInvoiceDO::getOrderSn, orderSn)
                .eq(OrderInvoiceDO::getInvoiceType, InvoiceTypeEnum.POSITIVE_INVOICE.getCode())
                .eq(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.INVOICE_SUCCESS.getCode())
                .eq(OrderInvoiceDO::getExpireStatus, YesNoEnum.YES.getValue())
                .eq(OrderInvoiceDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(OrderInvoiceDO::getId)
                .last("limit 1").one();
        if (Objects.isNull(blueOrderInvoiceDO)) {
            log.error("refundInvoice 开红票时,未找到正票记录 orderSn={}", orderSn);
            throw new BusinessException("您还未开票，无需申请重新开票");
        }
        return blueOrderInvoiceDO;
    }

    private OrderInvoiceDO checkDurationDays(OrderInvoiceDO blueOrderInvoiceDO) {
        log.info("开红票蓝票时间间隔校验");
        LocalDateTime lastInvoiceTime = blueOrderInvoiceDO.getChangedAt();
        int betweenDays = DateUtils.getDuration(LocalDateTime.now(), lastInvoiceTime);
        if (betweenDays < invoiceDurationDaysStart) {
            throw new BusinessException("发票开具24小时后可以申请重新开票，详询客服");
        }
        if (betweenDays > invoiceDurationDaysEnd) {
            throw new BusinessException("发票开具超过90天无法申请重新开票，详询客服");
        }
        return blueOrderInvoiceDO;
    }

    private void sendOrderInvoice(final String nuonuoOrderSn, final Integer invoiceType, final Long id, final boolean updateResult) {
        if (!updateResult) {
            return;
        }
        OrderInvoiceDO orderInvoiceDO;
        if (Objects.isNull(id)) {
            orderInvoiceDO = findOrderInvoiceByNuonuoOrderSn(nuonuoOrderSn, invoiceType);
        } else {
            orderInvoiceDO = findOrderInvoiceById(id);
        }
        syncOrderInvoiceDOToMongo(orderInvoiceDO);
    }

    @Transactional(rollbackFor = Exception.class)
    public void orderRefundApplyRedInvoice(OrderInvoiceDO blueOrderInvoiceDO) {
        log.error("orderRefundApplyRedInvoice start orderSn:{}", blueOrderInvoiceDO.getOrderSn());
        OrderInvoiceDO redOrderInvoiceDO = findLastInvoiceByOrderSnAndType(blueOrderInvoiceDO.getOrderSn(), InvoiceTypeEnum.RED_INVOICE.getCode());
        if (Objects.nonNull(redOrderInvoiceDO)) {
            log.info("orderInvoiceRefund 开红票时查询原先已处理完 orderSn={}", blueOrderInvoiceDO.getOrderSn());
            return;
        }
        OrderDO orderDO = checkOrderAndStatusByOrderSn(blueOrderInvoiceDO.getOrderSn());
        redOrderInvoiceDO = saveMaycurRedInvoiceDO(blueOrderInvoiceDO);
        sendOrderInvoice(redOrderInvoiceDO.getOrderSn(), InvoiceTypeEnum.RED_INVOICE.getCode(), null, true);
        Long agencyId = productChinesePlusService.getAgencyIdByStoreId(orderDO.getStoreId());
        InvoiceBuildRequest buildRequest = BeanUtil.toBean(redOrderInvoiceDO, InvoiceBuildRequest.class);
        maycurInvoiceApply(buildRequest, agencyId, redOrderInvoiceDO.getId(), orderDO);
    }

    /**
     * 检验订单号
     *
     * @param orderSn
     * @return
     */
    private OrderDO checkOrderAndStatusByOrderSn(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            log.error("订单不存在 : {}", orderSn);
            throw new RuntimeException("订单不存在");
        }
        if (!OrderStatusEnum.FINISHED.getCode().equals(orderDO.getOrderStatus()) && !OrderStatusEnum.CANCELED.getCode().equals(orderDO.getOrderStatus())) {
            log.warn("当前订单处于未完成状态，不允许开票,订单编号为:{},当前订单状态为:{}", orderSn, orderDO.getOrderStatus());
            throw new BusinessException("当前订单处于未完成状态，不允许开票");
        }
        return orderDO;
    }
}
