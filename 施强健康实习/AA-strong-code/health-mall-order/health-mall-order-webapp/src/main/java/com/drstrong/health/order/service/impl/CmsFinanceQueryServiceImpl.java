package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.enums.DosageTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.trace.recommend.SaleFeeInfo;
import com.drstrong.health.common.request.prescription.QueryAgreementRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.prescription.AgreementPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderInvoiceMapper;
import com.drstrong.health.order.dao.mybatis.OrderMapper;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.outer.plus.*;
import com.drstrong.health.order.service.*;
import com.drstrong.health.payment.constants.ChannelType;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.util.BigDecimalUtil;
import com.drstrong.health.product.model.dto.product.ProductDiscountInfoVO;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.model.response.category.v4.BackCategorySearchVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.user.dto.request.QueryPatientReq;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import com.drstrong.health.ware.remote.api.SupplierManageRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mongodb.MongoQueryException;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.UncategorizedMongoDbException;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description CmsFinanceQueryServiceImpl
 * @since 2023/12/15
 */
@Slf4j
@Service
public class CmsFinanceQueryServiceImpl implements CmsFinanceQueryService {

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private SupplierManageRemoteApi supplierManageRemoteApi;

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private DoctorRemotePlusService doctorRemotePlusService;

    @Resource
    private OrderInvoiceMapper orderInvoiceMapper;

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    @Resource
    private StoreSkuRemotePlusService storeSkuRemotePlusService;

    @Resource
    private PrescriptionRemotePlusService prescriptionRemotePlusService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private CureRemotePlus cureRemotePlus;

    @Resource
    private OrderServiceImpl orderServiceImpl;

    @Resource
    private OrderReceiverServiceImpl orderReceiverServiceImpl;

    private static final String MONGO_OUT_OF_MEMORY_ERROR = "查询数据量过大,请缩短查询时间范围再试";

    private static final String QUERY_ERROR = "查询数据异常";

    @Autowired
    private UserRemotePlusService userRemotePlusService;


    /**
     * 协定方名称分页查询
     *
     * @param orderAgreementDetailRequest
     * @return
     */
    @Override
    public Page<OrderAgreementDetailVO> pageQueryOrderAgreementDetailVO(OrderAgreementDetailRequest orderAgreementDetailRequest) {
        /**
         * 由于mongo仅仅存储了订单关联的处方编码信息，因此需要将查询条件转为处方编码，再查询mongo
         */
        Page<OrderAgreementDetailVO> page = new Page<>(orderAgreementDetailRequest.getPageNo(), orderAgreementDetailRequest.getPageSize());
        Map<String, AgreementPrescriptionResponse> prescriptionSnAndResponseMap = Maps.newHashMap();
        List<String> prescriptionSnList = Lists.newArrayList();
        if (StringUtil.isNotEmpty(orderAgreementDetailRequest.getPrescriptionNumber()) || StringUtil.isNotEmpty(orderAgreementDetailRequest.getPrescriptionName()) || StringUtil.isNotEmpty(orderAgreementDetailRequest.getZbProductCode())) {
            //调用处方接口获取协定方关联处方的详情信息
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            queryAgreementRequest.setPrescriptionNumber(orderAgreementDetailRequest.getPrescriptionNumber());
            queryAgreementRequest.setPrescriptionName(orderAgreementDetailRequest.getPrescriptionName());
            queryAgreementRequest.setZbProductCode(orderAgreementDetailRequest.getZbProductCode());
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            if (CollectionUtil.isEmpty(agreementPrescriptionResponseList)) {
                return page;
            }
            prescriptionSnList = agreementPrescriptionResponseList.stream().map(AgreementPrescriptionResponse::getPrescriptionSn).collect(Collectors.toList());
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        //mongo查询
        Pair<List<OrderAgreementDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderAgreement(orderAgreementDetailRequest, prescriptionSnList, Boolean.TRUE);
        List<OrderAgreementDetailVO> orderAgreementDetailVOList = pair.getLeft();
        if (CollectionUtil.isEmpty(orderAgreementDetailVOList)) {
            return page;
        }
        page.setTotal(pair.getRight());
        if (CollectionUtil.isEmpty(prescriptionSnAndResponseMap)) {
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            List<String> snList = Lists.newArrayList();
            for (OrderAgreementDetailVO orderAgreementDetailVO : orderAgreementDetailVOList) {
                String prescriptionSn = Arrays.asList(orderAgreementDetailVO.getPrescriptionSn().split(",")).get(0);
                snList.add(prescriptionSn);
            }
            queryAgreementRequest.setPrescriptionSnList(snList);
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        //组装协定方集合
        buildOrderAgreementDetailVOList(prescriptionSnAndResponseMap, orderAgreementDetailVOList);
        return page.setRecords(orderAgreementDetailVOList);
    }

    /**
     * 构建处方编号,由于协定方订单明细的处方编号一样,通过mongo查询会通过逗号拼接
     *
     * @param orderAgreementDetailVO
     * @return
     */
    private String buildPrescriptionSn(OrderAgreementDetailVO orderAgreementDetailVO) {
        return Arrays.asList(orderAgreementDetailVO.getPrescriptionSn().split(",")).get(0);
    }

    /**
     * 构建协定方集合返回值
     *
     * @param prescriptionSnAndResponseMap
     * @param orderAgreementDetailVOList
     */
    private void buildOrderAgreementDetailVOList(Map<String, AgreementPrescriptionResponse> prescriptionSnAndResponseMap, List<OrderAgreementDetailVO> orderAgreementDetailVOList) {
        //医生信息查询
        List<OrderPrescriptionDO> orderPrescriptionDOS = orderPrescriptionService.findByBusinessSnListAndType(orderAgreementDetailVOList.stream().map(this::buildPrescriptionSn).collect(Collectors.toSet()), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
        Map<String, List<OrderPrescriptionDO>> orderPrescriptionDOSMap = orderPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderPrescriptionDO::getBusinessSn));
        Set<Long> doctorIdList = orderPrescriptionDOS.stream().map(OrderPrescriptionDO::getDoctorId).collect(Collectors.toSet());
        Map<Long, DoctorInfoVO> doctorInfoMap = doctorRemotePlusService.getDoctorInfoByIds(doctorIdList).stream().collect(Collectors.toMap(DoctorInfoVO::getId, Function.identity()));
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierIdAndSupplierInfoResponseMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderAgreementDetailVOList.stream().map(OrderAgreementDetailVO::getStoreId).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeIdAndAgencyStoreVOMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        //政策信息
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyService.list(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>().in(OmsOrderSkuIncentivePolicyDO::getOrderSn, orderAgreementDetailVOList.stream().map(OrderAgreementDetailVO::getOrderSn).collect(Collectors.toList()))
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        Map<String, OmsOrderSkuIncentivePolicyDO> skuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyDOS.stream().collect(Collectors.toMap(OmsOrderSkuIncentivePolicyDO::getOrderSn, Function.identity()));
        for (OrderAgreementDetailVO orderAgreementDetailVO : orderAgreementDetailVOList) {
            String prescriptionSn = Arrays.asList(orderAgreementDetailVO.getPrescriptionSn().split(",")).get(0);
            orderAgreementDetailVO.setPrescriptionSn(prescriptionSn);
            //填充方号、中宝成品编码、协定方名称、处方数量
            AgreementPrescriptionResponse agreementPrescriptionResponse = prescriptionSnAndResponseMap.get(orderAgreementDetailVO.getPrescriptionSn());
            if (Objects.nonNull(agreementPrescriptionResponse)) {
                orderAgreementDetailVO.setPrescriptionNumber(agreementPrescriptionResponse.getPrescriptionCode());
                orderAgreementDetailVO.setPrescriptionName(agreementPrescriptionResponse.getPrescriptionName());
                orderAgreementDetailVO.setSingleAmount(com.drstrong.health.product.util.BigDecimalUtil.F2Y(agreementPrescriptionResponse.getSinglePrice()).toString() + "元");
                orderAgreementDetailVO.setZbProductCode(agreementPrescriptionResponse.getZbProductCode());
                orderAgreementDetailVO.setDosageType(agreementPrescriptionResponse.getDosageType());
                orderAgreementDetailVO.setInstanceNum(agreementPrescriptionResponse.getInstanceNum());
            }
            orderAgreementDetailVO.setStoreName(storeIdAndAgencyStoreVOMap.getOrDefault(orderAgreementDetailVO.getStoreId(), new AgencyStoreVO()).getStoreName());
            orderAgreementDetailVO.setSupplierName(Objects.nonNull(supplierIdAndSupplierInfoResponseMap.get(orderAgreementDetailVO.getSupplierId())) ? supplierIdAndSupplierInfoResponseMap.get(orderAgreementDetailVO.getSupplierId()).getSupplierName() : null);
            orderAgreementDetailVO.setPayChannelName(Objects.nonNull(orderAgreementDetailVO.getPayChannel()) ? ChannelType.getChannelTypeByCode(orderAgreementDetailVO.getPayChannel()).getChannelDesc() : null);
            orderAgreementDetailVO.setDosageTypeName(DosageTypeEnum.getNameByType(orderAgreementDetailVO.getDosageType()));
            orderAgreementDetailVO.setOrderStatusName(Objects.nonNull(CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderAgreementDetailVO.getOrderSubStatus())) ? CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderAgreementDetailVO.getOrderSubStatus()).getName() : null);
            //价格换元
            orderAgreementDetailVO.setTotalAmount(StrUtil.isNotEmpty(orderAgreementDetailVO.getTotalAmount()) ? com.drstrong.health.product.util.BigDecimalUtil.F2Y(Long.valueOf(orderAgreementDetailVO.getTotalAmount())).toString() + "元" : null);
            orderAgreementDetailVO.setDeliveryAmount(StrUtil.isNotEmpty(orderAgreementDetailVO.getDeliveryAmount()) ? com.drstrong.health.product.util.BigDecimalUtil.F2Y(Long.valueOf(orderAgreementDetailVO.getDeliveryAmount())).toString() + "元" : null);
            orderAgreementDetailVO.setPayAmount(StrUtil.isNotEmpty(orderAgreementDetailVO.getPayAmount()) ? com.drstrong.health.product.util.BigDecimalUtil.F2Y(Long.valueOf(orderAgreementDetailVO.getPayAmount())).toString() + "元" : null);
            OmsOrderSkuIncentivePolicyDO policyDO = skuIncentivePolicyDOMap.get(orderAgreementDetailVO.getOrderSn());
            if (Objects.nonNull(policyDO) && StrUtil.isNotEmpty(policyDO.getSaleFeeInfo())) {
                SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), SaleFeeInfo.class);
                orderAgreementDetailVO.setMedicineFee(BigDecimalUtil.F2Y(saleFeeInfo.getMedicineFee().divide(BigDecimal.valueOf(orderAgreementDetailVO.getInstanceNum()), 3, RoundingMode.HALF_UP)) + "元");
                orderAgreementDetailVO.setTotalMedicineFee(BigDecimalUtil.F2Y(saleFeeInfo.getMedicineFee()) + "元");
                orderAgreementDetailVO.setPostServiceFee(BigDecimalUtil.F2Y(saleFeeInfo.getPolicyFee().add(saleFeeInfo.getDoctorSelfSetFee())) + "元");
            } else {
                orderAgreementDetailVO.setMedicineFee(orderAgreementDetailVO.getSingleAmount());
                orderAgreementDetailVO.setTotalMedicineFee(orderAgreementDetailVO.getTotalAmount());
                orderAgreementDetailVO.setPostServiceFee("0.00元");
            }
            orderAgreementDetailVO.setPaySingleAmount(orderAgreementDetailVO.getSingleAmount());
            orderAgreementDetailVO.setPayTotalAmount(orderAgreementDetailVO.getTotalAmount());
            if (StrUtil.isNotEmpty(orderAgreementDetailVO.getPostsaleStatus())) {
                List<String> strs = Arrays.asList(orderAgreementDetailVO.getPostsaleStatus().split(","));
                orderAgreementDetailVO.setPostsaleStatus(strs.get(strs.size() - 1));
            }
            if (StrUtil.isNotEmpty(orderAgreementDetailVO.getFreightReturnAmount())) {
                List<String> strs = Arrays.asList(orderAgreementDetailVO.getFreightReturnAmount().split(","));
                orderAgreementDetailVO.setFreightReturnAmount("0".equals(strs.get(strs.size() - 1)) ? null : com.drstrong.health.product.util.BigDecimalUtil.F2Y(Long.valueOf(strs.get(strs.size() - 1))).toString() + "元");
            }
            if (Objects.nonNull(orderAgreementDetailVO.getPostsaleStatus()) && (orderAgreementDetailVO.getPostsaleStatus().contains(PostsaleStatusEnum.RECEIVED_REFUND.getCode().toString()) || orderAgreementDetailVO.getPostsaleStatus().contains(PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode().toString()))) {
                if (StrUtil.isNotEmpty(orderAgreementDetailVO.getReturnAmount())) {
                    List<String> strs = Arrays.asList(orderAgreementDetailVO.getReturnAmount().split(","));
                    orderAgreementDetailVO.setReturnAmount("0".equals(strs.get(strs.size() - 1)) ? null : BigDecimalUtil.F2Y(BigDecimal.valueOf(Double.valueOf(strs.get(strs.size() - 1)))).toString() + "元");
                }
            } else {
                orderAgreementDetailVO.setReturnAmount(null);
            }
            if (CollectionUtil.isNotEmpty(orderPrescriptionDOSMap) && CollectionUtil.isNotEmpty(orderPrescriptionDOSMap.get(orderAgreementDetailVO.getPrescriptionSn()))) {
                Long doctorId = orderPrescriptionDOSMap.get(orderAgreementDetailVO.getPrescriptionSn()).get(0).getDoctorId();
                orderAgreementDetailVO.setDoctorId(doctorId);
                if (CollectionUtil.isNotEmpty(doctorInfoMap) && Objects.nonNull(doctorInfoMap.get(doctorId))) {
                    String doctorName = doctorInfoMap.get(doctorId).getName();
                    orderAgreementDetailVO.setDoctorName(doctorName);
                }
            }
        }
    }

    /**
     * 协定方明细列表查询
     *
     * @param orderAgreementDetailRequest
     * @return
     */
    @Override
    public List<OrderAgreementDetailVO> queryOrderAgreementDetailList(OrderAgreementDetailRequest orderAgreementDetailRequest) {
        /**
         * 由于mongo仅仅存储了订单关联的处方编码信息，因此需要将查询条件转为处方编码，再查询mongo
         */
        Map<String, AgreementPrescriptionResponse> prescriptionSnAndResponseMap = Maps.newHashMap();
        List<String> prescriptionSnList = Lists.newArrayList();
        if (StringUtil.isNotEmpty(orderAgreementDetailRequest.getPrescriptionNumber()) || StringUtil.isNotEmpty(orderAgreementDetailRequest.getPrescriptionName()) || StringUtil.isNotEmpty(orderAgreementDetailRequest.getZbProductCode())) {
            //调用处方接口获取协定方关联处方的详情信息
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            queryAgreementRequest.setPrescriptionNumber(orderAgreementDetailRequest.getPrescriptionNumber());
            queryAgreementRequest.setPrescriptionName(orderAgreementDetailRequest.getPrescriptionName());
            queryAgreementRequest.setZbProductCode(orderAgreementDetailRequest.getZbProductCode());
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            if (CollectionUtil.isEmpty(agreementPrescriptionResponseList)) {
                return Lists.newArrayList();
            }
            prescriptionSnList = agreementPrescriptionResponseList.stream().map(AgreementPrescriptionResponse::getPrescriptionSn).collect(Collectors.toList());
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        //mongo查询
        Pair<List<OrderAgreementDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderAgreement(orderAgreementDetailRequest, prescriptionSnList, Boolean.FALSE);
        List<OrderAgreementDetailVO> orderAgreementDetailVOList = pair.getLeft();
        if (CollectionUtil.isEmpty(orderAgreementDetailVOList)) {
            return Lists.newArrayList();
        }
        if (CollectionUtil.isEmpty(prescriptionSnAndResponseMap)) {
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            List<String> snList = Lists.newArrayList();
            for (OrderAgreementDetailVO orderAgreementDetailVO : orderAgreementDetailVOList) {
                String prescriptionSn = Arrays.asList(orderAgreementDetailVO.getPrescriptionSn().split(",")).get(0);
                snList.add(prescriptionSn);
            }
            queryAgreementRequest.setPrescriptionSnList(snList);
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        //组装协定方集合
        buildOrderAgreementDetailVOList(prescriptionSnAndResponseMap, orderAgreementDetailVOList);
        return orderAgreementDetailVOList;
    }

    /**
     * 协定方发票分页查询
     *
     * @param orderAgreementInvoiceRequest
     * @return
     */
    @Override
    public Page<OrderAgreementInvoiceVO> pageQueryOrderAgreementInvoiceVO(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest) {
        Page<OrderAgreementInvoiceVO> page = new Page<>(orderAgreementInvoiceRequest.getPageNo(), orderAgreementInvoiceRequest.getPageSize());
        Map<String, AgreementPrescriptionResponse> prescriptionSnAndResponseMap = Maps.newHashMap();
        if (StringUtil.isNotEmpty(orderAgreementInvoiceRequest.getPrescriptionName()) || StringUtil.isNotEmpty(orderAgreementInvoiceRequest.getPrescriptionNumber())) {
            //调用处方接口获取协定方关联处方的详情信息
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            queryAgreementRequest.setPrescriptionNumber(orderAgreementInvoiceRequest.getPrescriptionNumber());
            queryAgreementRequest.setPrescriptionName(orderAgreementInvoiceRequest.getPrescriptionName());
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            if (CollectionUtil.isEmpty(agreementPrescriptionResponseList)) {
                return page;
            }
            orderAgreementInvoiceRequest.setPrescriptionSnList(agreementPrescriptionResponseList.stream().map(AgreementPrescriptionResponse::getPrescriptionSn).collect(Collectors.toList()));
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        Page<OrderAgreementInvoiceVO> pageInfo = orderInvoiceMapper.pageQueryOrderAgreementInvoiceVO(new Page<>(orderAgreementInvoiceRequest.getPageNo(), orderAgreementInvoiceRequest.getPageSize()), orderAgreementInvoiceRequest);
        List<OrderAgreementInvoiceVO> orderAgreementInvoiceVOList = pageInfo.getRecords();
        if (CollectionUtil.isEmpty(orderAgreementInvoiceVOList)) {
            return page;
        }
        page.setTotal(pageInfo.getTotal());
        if (CollectionUtil.isEmpty(prescriptionSnAndResponseMap)) {
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            List<String> snList = Lists.newArrayList();
            for (OrderAgreementInvoiceVO orderAgreementInvoiceVO : orderAgreementInvoiceVOList) {
                String prescriptionSn = Arrays.asList(orderAgreementInvoiceVO.getPrescriptionSn().split(",")).get(0);
                snList.add(prescriptionSn);
            }
            queryAgreementRequest.setPrescriptionSnList(snList);
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        //组装协定方发票集合
        buildOrderAgreementInvoiceVOList(prescriptionSnAndResponseMap, orderAgreementInvoiceVOList);
        return page.setRecords(orderAgreementInvoiceVOList);
    }

    /**
     * 组装协定方发票集合
     *
     * @param prescriptionSnAndResponseMap
     * @param orderAgreementInvoiceVOList
     */
    private void buildOrderAgreementInvoiceVOList(Map<String, AgreementPrescriptionResponse> prescriptionSnAndResponseMap, List<OrderAgreementInvoiceVO> orderAgreementInvoiceVOList) {
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierIdAndSupplierInfoResponseMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderAgreementInvoiceVOList.stream().map(OrderAgreementInvoiceVO::getStoreId).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeIdAndAgencyStoreVOMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyService.list(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>().in(OmsOrderSkuIncentivePolicyDO::getOrderSn, orderAgreementInvoiceVOList.stream().map(OrderAgreementInvoiceVO::getOrderSn).collect(Collectors.toList()))
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        Map<String, OmsOrderSkuIncentivePolicyDO> skuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyDOS.stream().collect(Collectors.toMap(OmsOrderSkuIncentivePolicyDO::getOrderSn, Function.identity()));
        List<OrderDO> orderDOS = orderMapper.selectList(new LambdaQueryWrapper<OrderDO>().in(OrderDO::getOrderSn, orderAgreementInvoiceVOList.stream().map(OrderAgreementInvoiceVO::getOrderSn).collect(Collectors.toList())));
        Map<String, OrderDO> orderDOMap = orderDOS.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        for (OrderAgreementInvoiceVO orderAgreementInvoiceVO : orderAgreementInvoiceVOList) {
            String prescriptionSn = Arrays.asList(orderAgreementInvoiceVO.getPrescriptionSn().split(",")).get(0);
            orderAgreementInvoiceVO.setPrescriptionSn(prescriptionSn);
            //填充方号、中宝成品编码、协定方名称、处方数量
            AgreementPrescriptionResponse agreementPrescriptionResponse = prescriptionSnAndResponseMap.get(orderAgreementInvoiceVO.getPrescriptionSn());
            if (Objects.nonNull(agreementPrescriptionResponse)) {
                orderAgreementInvoiceVO.setPrescriptionNumber(agreementPrescriptionResponse.getPrescriptionCode());
                orderAgreementInvoiceVO.setPrescriptionName(agreementPrescriptionResponse.getPrescriptionName());
                orderAgreementInvoiceVO.setZbProductCode(agreementPrescriptionResponse.getZbProductCode());
                orderAgreementInvoiceVO.setInstanceNum(agreementPrescriptionResponse.getInstanceNum());
            }
            orderAgreementInvoiceVO.setStoreName(storeIdAndAgencyStoreVOMap.getOrDefault(orderAgreementInvoiceVO.getStoreId(), new AgencyStoreVO()).getStoreName());
            orderAgreementInvoiceVO.setSupplierName(Objects.nonNull(supplierIdAndSupplierInfoResponseMap.get(orderAgreementInvoiceVO.getSupplierId())) ? supplierIdAndSupplierInfoResponseMap.get(orderAgreementInvoiceVO.getSupplierId()).getSupplierName() : null);
            if (Objects.nonNull(orderAgreementInvoiceVO.getInvoiceType())) {
                if (orderAgreementInvoiceVO.getInvoiceType().equals(InvoiceTypeEnum.POSITIVE_INVOICE.getCode())) {
                    orderAgreementInvoiceVO.setInvoiceTypeName("蓝票");
                } else if (orderAgreementInvoiceVO.getInvoiceType().equals(InvoiceTypeEnum.RED_INVOICE.getCode())) {
                    orderAgreementInvoiceVO.setInvoiceTypeName(InvoiceTypeEnum.RED_INVOICE.getName());
                }
            }
            orderAgreementInvoiceVO.setInvoiceStatusName(Objects.nonNull(orderAgreementInvoiceVO.getInvoiceStatus()) ? InvoiceStatusEnum.getByCode(orderAgreementInvoiceVO.getInvoiceStatus()).getName() : null);
            orderAgreementInvoiceVO.setInvoiceTotalAmount(com.drstrong.health.product.util.BigDecimalUtil.F2Y(Long.valueOf(orderAgreementInvoiceVO.getInvoiceTotalAmount())).toString() + "元");
            //药费 + 诊后服务管理费
            OmsOrderSkuIncentivePolicyDO policyDO = skuIncentivePolicyDOMap.get(orderAgreementInvoiceVO.getOrderSn());
            if (Objects.nonNull(policyDO) && StrUtil.isNotEmpty(policyDO.getSaleFeeInfo())) {
                OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
                orderAgreementInvoiceVO.setMedicineFee(BigDecimalUtil.F2Y(saleFeeInfo.getMedicineFee()) + "元");
                orderAgreementInvoiceVO.setPostServiceFee(BigDecimalUtil.F2Y(saleFeeInfo.getPolicyFee().add(saleFeeInfo.getDoctorSelfSetFee())) + "元");
            } else {
                OrderDO orderDO = orderDOMap.get(orderAgreementInvoiceVO.getOrderSn());
                orderAgreementInvoiceVO.setMedicineFee(BigDecimalUtil.F2Y(orderDO.getProductTotalAmount()) + "元");
                orderAgreementInvoiceVO.setPostServiceFee("0.00元");
            }
        }
    }

    /**
     * 协定方发票列表查询
     *
     * @param orderAgreementInvoiceRequest
     * @return
     */
    @Override
    public List<OrderAgreementInvoiceVO> queryOrderAgreementInvoiceList(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest) {
        Map<String, AgreementPrescriptionResponse> prescriptionSnAndResponseMap = Maps.newHashMap();
        if (StringUtil.isNotEmpty(orderAgreementInvoiceRequest.getPrescriptionName()) || StringUtil.isNotEmpty(orderAgreementInvoiceRequest.getPrescriptionNumber())) {
            //调用处方接口获取协定方关联处方的详情信息
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            queryAgreementRequest.setPrescriptionNumber(orderAgreementInvoiceRequest.getPrescriptionNumber());
            queryAgreementRequest.setPrescriptionName(orderAgreementInvoiceRequest.getPrescriptionName());
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            if (CollectionUtil.isEmpty(agreementPrescriptionResponseList)) {
                return Lists.newArrayList();
            }
            orderAgreementInvoiceRequest.setPrescriptionSnList(agreementPrescriptionResponseList.stream().map(AgreementPrescriptionResponse::getPrescriptionSn).collect(Collectors.toList()));
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        List<OrderAgreementInvoiceVO> orderAgreementInvoiceVOList = orderInvoiceMapper.queryOrderAgreementInvoiceVOList(orderAgreementInvoiceRequest);
        if (CollectionUtil.isEmpty(orderAgreementInvoiceVOList)) {
            return Lists.newArrayList();
        }
        if (CollectionUtil.isEmpty(prescriptionSnAndResponseMap)) {
            QueryAgreementRequest queryAgreementRequest = new QueryAgreementRequest();
            List<String> snList = Lists.newArrayList();
            for (OrderAgreementInvoiceVO orderAgreementInvoiceVO : orderAgreementInvoiceVOList) {
                String prescriptionSn = Arrays.asList(orderAgreementInvoiceVO.getPrescriptionSn().split(",")).get(0);
                snList.add(prescriptionSn);
            }
            queryAgreementRequest.setPrescriptionSnList(snList);
            List<AgreementPrescriptionResponse> agreementPrescriptionResponseList = recommendRemotePlus.queryByAgreementRequest(queryAgreementRequest);
            prescriptionSnAndResponseMap = agreementPrescriptionResponseList.stream().collect(Collectors.toMap(AgreementPrescriptionResponse::getPrescriptionSn, Function.identity()));
        }
        //组装协定方发票集合
        buildOrderAgreementInvoiceVOList(prescriptionSnAndResponseMap, orderAgreementInvoiceVOList);
        return orderAgreementInvoiceVOList;
    }

    private Boolean buildTreatmentPlanDetailParam(TreatmentPlanDetailRequest treatmentPlanDetailRequest) {
        if (StrUtil.isNotEmpty(treatmentPlanDetailRequest.getParentOrderSn())) {
            OrderCombineDO orderCombineDO = orderCombineService.getByCombineOrderSn(treatmentPlanDetailRequest.getParentOrderSn());
            if (Objects.nonNull(orderCombineDO)) {
                treatmentPlanDetailRequest.setParentOrderSn(orderCombineDO.getMallOrderSn());
            }
        }
        OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest = cn.hutool.core.bean.BeanUtil.copyProperties(treatmentPlanDetailRequest, OrderDrugPurchaseDetailRequest.class);
        doctorQueryParam(orderDrugPurchaseDetailRequest);
        treatmentPlanDetailRequest.setDoctorIds(orderDrugPurchaseDetailRequest.getDoctorIds());
        if (StrUtil.isNotEmpty(treatmentPlanDetailRequest.getDoctorName()) || Objects.nonNull(treatmentPlanDetailRequest.getDoctorId())) {
            if (CollectionUtil.isNotEmpty(treatmentPlanDetailRequest.getDoctorIds()) && treatmentPlanDetailRequest.getDoctorIds().iterator().next() == -1L) {
                return Boolean.FALSE;
            }
        }
        if (CollectionUtil.isNotEmpty(orderDrugPurchaseDetailRequest.getDoctorIds())) {
            List<String> instanceSnList = prescriptionRemotePlusService.getInstanceSnByDoctorId(orderDrugPurchaseDetailRequest.getDoctorIds());
            if (CollectionUtil.isNotEmpty(instanceSnList)) {
                treatmentPlanDetailRequest.setInstanceSnList(instanceSnList);
            }
        }
        if (Objects.nonNull(treatmentPlanDetailRequest.getPatientId()) || StringUtil.isNotEmpty(treatmentPlanDetailRequest.getPatientName()) || StringUtil.isNotEmpty(treatmentPlanDetailRequest.getPatientPhone())) {
            QueryPatientReq queryPatientReq = QueryPatientReq.builder()
                    .userId(treatmentPlanDetailRequest.getPatientId())
                    .name(treatmentPlanDetailRequest.getPatientName())
                    .phone(treatmentPlanDetailRequest.getPatientPhone())
                    .build();
            List<PatientVO> patientVOS = userRemotePlusService.queryPatientByParame(queryPatientReq);
            if (CollectionUtil.isNotEmpty(patientVOS)) {
                treatmentPlanDetailRequest.setPatientUcIdList(patientVOS.stream().map(PatientVO::getUcUserId).distinct().collect(Collectors.toList()));
            } else {
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 治疗方案订单明细分页
     *
     * @param treatmentPlanDetailRequest
     * @return
     */
    @Override
    public Page<TreatmentPlanPurchaseDetailVO> pageQueryTreatmentPlanDetail(TreatmentPlanDetailRequest treatmentPlanDetailRequest) {
        log.info("pageQueryTreatmentPlanDetail 入参:{}", JSONObject.toJSONString(treatmentPlanDetailRequest));
        Page<TreatmentPlanPurchaseDetailVO> page = new Page<>(treatmentPlanDetailRequest.getPageNo(), treatmentPlanDetailRequest.getPageSize());
        Boolean flag = buildTreatmentPlanDetailParam(treatmentPlanDetailRequest);
        if (!flag) {
            return page;
        }
        Page<TreatmentPlanPurchaseDetailVO> orderPrescriptionInstanceDOPage = orderPrescriptionInstanceService.pageQueryTreatmentPlan(treatmentPlanDetailRequest);
        page.setTotal(orderPrescriptionInstanceDOPage.getTotal());
        List<TreatmentPlanPurchaseDetailVO> records = orderPrescriptionInstanceDOPage.getRecords();
        buildTreatmentPlanDetailList(records);
        page.setRecords(records);
        return page;
    }



    @Override
    public List<TreatmentPlanPurchaseDetailVO> queryTreatmentPlanDetailList(TreatmentPlanDetailRequest treatmentPlanDetailRequest) {
        log.info("queryTreatmentPlanDetailList 入参:{}", JSONObject.toJSONString(treatmentPlanDetailRequest));
        Boolean flag = buildTreatmentPlanDetailParam(treatmentPlanDetailRequest);
        if (!flag) {
            return Lists.newArrayList();
        }
        List<TreatmentPlanPurchaseDetailVO> treatmentPlanPurchaseDetailVOS = orderPrescriptionInstanceService.queryTreatmentPlanList(treatmentPlanDetailRequest);
        buildTreatmentPlanDetailList(treatmentPlanPurchaseDetailVOS);
        return treatmentPlanPurchaseDetailVOS;
    }

    private void buildTreatmentPlanDetailList(List<TreatmentPlanPurchaseDetailVO> treatmentPlanPurchaseDetailVOS) {
        if (CollectionUtil.isEmpty(treatmentPlanPurchaseDetailVOS)) {
            return;
        }
        //医生信息
        Map<String, OrderCombineDO> orderCombineDOMap = orderCombineService.findByMallOrderSns(treatmentPlanPurchaseDetailVOS.stream().map(TreatmentPlanPurchaseDetailVO::getParentOrderSn).collect(Collectors.toSet())).stream().collect(Collectors.toMap(OrderCombineDO::getMallOrderSn, Function.identity()));
        List<TreatmentPlanFeeInfo> treatmentPlanFeeInfo = prescriptionRemotePlusService.getTreatmentPlanFeeInfo(treatmentPlanPurchaseDetailVOS.stream().map(TreatmentPlanPurchaseDetailVO::getInstanceSn).distinct().collect(Collectors.toList()));
        Map<String, TreatmentPlanFeeInfo> treatmentPlanFeeInfoMap = treatmentPlanFeeInfo.stream().collect(Collectors.toMap(TreatmentPlanFeeInfo::getInstanceSn, Function.identity()));
        Set<Long> doctorIds = treatmentPlanFeeInfo.stream().map(TreatmentPlanFeeInfo::getDoctorId).collect(Collectors.toSet());
        Map<Long, DoctorInfoVO> doctorInfoVOMap = doctorRemotePlusService.getDoctorInfoByIds(doctorIds).stream().collect(Collectors.toMap(DoctorInfoVO::getId, Function.identity()));
        Map<String, OrderReceiverDO> orderReceiverMap = orderReceiverServiceImpl.findReceiverByOrderSns(treatmentPlanPurchaseDetailVOS.stream().map(TreatmentPlanPurchaseDetailVO::getParentOrderSn).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(OrderReceiverDO::getOrderSn, Function.identity()));
        //诊疗费
        Map<String, TreatmentServiceFeeSettingLogResponse> feeSettingLogResponseMap = cureRemotePlus.getByParentSnList(treatmentPlanPurchaseDetailVOS.stream().map(TreatmentPlanPurchaseDetailVO::getInstanceSn).collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(TreatmentServiceFeeSettingLogResponse::getParentSn, Function.identity()));
        List<OrderDO> orderDOList = orderServiceImpl.findByOrderSnList(treatmentPlanPurchaseDetailVOS.stream().map(TreatmentPlanPurchaseDetailVO::getParentOrderSn).collect(Collectors.toList()));
        Map<String, OrderDO> orderDOMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        List<Long> patientUserIds = orderDOList.stream().map(OrderDO::getUserId).distinct().collect(Collectors.toList());
        Map<Long, PatientVO> patientVOMap = userRemotePlusService.selectByUcUserIdsWithBody(patientUserIds).stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity()));
        for (TreatmentPlanPurchaseDetailVO treatmentPlanPurchaseDetailVO : treatmentPlanPurchaseDetailVOS) {
            OrderCombineDO orderCombineDO = orderCombineDOMap.get(treatmentPlanPurchaseDetailVO.getParentOrderSn());
            if (Objects.nonNull(orderCombineDO)) {
                treatmentPlanPurchaseDetailVO.setParentOrderSn(orderCombineDO.getOrderSn());
            }
            treatmentPlanPurchaseDetailVO.setStoreName(treatmentPlanPurchaseDetailVO.getAgencyId().equals(AgencyConstant.HAINAN_AGENCY) ? AgencyConstant.HAINAN_AGENCY_NAME : AgencyConstant.TONGLU_AGENCY_NAME);
            TreatmentPlanFeeInfo feeInfo = treatmentPlanFeeInfoMap.get(treatmentPlanPurchaseDetailVO.getInstanceSn());
            if (Objects.nonNull(feeInfo)) {
                treatmentPlanPurchaseDetailVO.setMedicineFee(feeInfo.getMedicineFee());
                treatmentPlanPurchaseDetailVO.setPostServiceFee(feeInfo.getPostServiceFee());
                treatmentPlanPurchaseDetailVO.setDoctorId(feeInfo.getDoctorId());
            }
            TreatmentServiceFeeSettingLogResponse treatmentServiceFeeSettingLogResponse = feeSettingLogResponseMap.get(treatmentPlanPurchaseDetailVO.getInstanceSn());
            if (Objects.nonNull(treatmentServiceFeeSettingLogResponse)) {
                treatmentPlanPurchaseDetailVO.setTreatmentServiceFee(BigDecimalUtil.F2Y(treatmentServiceFeeSettingLogResponse.getPayAmount()));
            }
            treatmentPlanPurchaseDetailVO.setDoctorName(Objects.nonNull(doctorInfoVOMap.get(treatmentPlanPurchaseDetailVO.getDoctorId())) ? doctorInfoVOMap.get(treatmentPlanPurchaseDetailVO.getDoctorId()).getName() : CharSequenceUtil.EMPTY);
            OrderReceiverDO orderReceiverDO = orderReceiverMap.get(orderCombineDO.getMallOrderSn());
            OrderDO orderDO = orderDOMap.get(orderCombineDO.getMallOrderSn());
            PatientVO patientVO = patientVOMap.get(orderDO.getUserId());
            if (Objects.nonNull(patientVO)) {
                treatmentPlanPurchaseDetailVO.setPatientId(patientVO.getId());
                treatmentPlanPurchaseDetailVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
                treatmentPlanPurchaseDetailVO.setPatientPhone(patientVO.getPhone());
            }
            treatmentPlanPurchaseDetailVO.setReceiverPhone(Optional.ofNullable(orderReceiverDO).map(OrderReceiverDO::getPhone).orElse(CharSequenceUtil.EMPTY));
            treatmentPlanPurchaseDetailVO.setPayTotalAmount(BigDecimalUtil.F2Y(orderCombineDO.getPayTotalAmount()));
            treatmentPlanPurchaseDetailVO.setPayTransactionId(Optional.of(orderDO).map(OrderDO::getPayTransactionId).orElse(CharSequenceUtil.EMPTY));
        }
    }

    /**
     * 分页查询订单商品明细
     *
     * @param orderDrugDetailRequest
     * @return
     */
    @Override
    public Page<OrderDrugPurchaseDetailVO> pageQueryOrderDrugPurchaseDetail(OrderDrugPurchaseDetailRequest orderDrugDetailRequest) {
        log.info("pageQueryOrderDrugPurchaseDetail 入参:{}", JSONObject.toJSONString(orderDrugDetailRequest));
        Page<OrderDrugPurchaseDetailVO> page = new Page<>(orderDrugDetailRequest.getPageNo(), orderDrugDetailRequest.getPageSize());
        try {
            doctorQueryParam(orderDrugDetailRequest);
            Pair<List<OrderDrugPurchaseDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderDrugPurchaseDetail(orderDrugDetailRequest, Boolean.TRUE);
            page.setTotal(pair.getRight());
            List<OrderDrugPurchaseDetailVO> orderDrugPurchaseDetailVOS = pair.getLeft();
            if (CollectionUtil.isNotEmpty(orderDrugPurchaseDetailVOS)) {
                buildOrderDrugPurchaseDetailList(orderDrugPurchaseDetailVOS);
            }
            page.setRecords(orderDrugPurchaseDetailVOS);
        } catch (UncategorizedMongoDbException e) {
            log.error("invoke pageQueryOrderDrugPurchaseDetail UncategorizedMongoDbException error", e);
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            log.error("invoke pageQueryOrderDrugPurchaseDetail MongoQueryException error", e);
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke pageQueryOrderDrugPurchaseDetail error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return page;
    }

    /**
     * @title
     * @description 医生查询参数过滤
     * @author liuyi
     * @create 2024/8/28
     * @version 1.0
     * @param[1] cmsOrderRequest
     * \
     */
    private void doctorQueryParam(OrderDrugPurchaseDetailRequest orderDrugDetailRequest) {
        if (StrUtil.isBlank(orderDrugDetailRequest.getDoctorName()) && orderDrugDetailRequest.getDoctorId() == null) {
            return;
        }
        List<Long> doctorIds = new ArrayList<>();
        if (StrUtil.isBlank(orderDrugDetailRequest.getDoctorName()) && orderDrugDetailRequest.getDoctorId() != null) {
            doctorIds.add(orderDrugDetailRequest.getDoctorId());
            orderDrugDetailRequest.setDoctorIds(doctorIds);
            return;
        }
        DoctorQueryRequest doctorQueryRequest = new DoctorQueryRequest();
        doctorQueryRequest.setName(orderDrugDetailRequest.getDoctorName());
        List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByName(doctorQueryRequest);
        doctorIds = doctorList.stream().map(DoctorInfoVO::getId).collect(Collectors.toList());
        if (StrUtil.isNotBlank(orderDrugDetailRequest.getDoctorName()) && orderDrugDetailRequest.getDoctorId() == null) {
            if (CollectionUtils.isEmpty(doctorIds)) {
                doctorIds.add(-1L);
            }
            orderDrugDetailRequest.setDoctorIds(doctorIds);
        } else if (StrUtil.isNotBlank(orderDrugDetailRequest.getDoctorName()) && orderDrugDetailRequest.getDoctorId() != null) {
            List<Long> doctors1 = doctorIds.stream().filter(doctorId -> doctorId.equals(orderDrugDetailRequest.getDoctorId())).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(doctors1)) {
                doctors1.add(-1L);
            }
            orderDrugDetailRequest.setDoctorIds(doctors1);
        }
    }

    /**
     * 查询订单商品明细列表
     *
     * @param orderDrugDetailRequest
     * @return
     */
    @Override
    public List<OrderDrugPurchaseDetailVO> queryOrderDrugPurchaseDetailList(OrderDrugPurchaseDetailRequest orderDrugDetailRequest) {
        List<OrderDrugPurchaseDetailVO> result = Lists.newArrayList();
        try {
            doctorQueryParam(orderDrugDetailRequest);
            Pair<List<OrderDrugPurchaseDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderDrugPurchaseDetail(orderDrugDetailRequest, Boolean.FALSE);
            List<OrderDrugPurchaseDetailVO> orderDrugPurchaseDetailVOS = pair.getLeft();
            buildOrderDrugPurchaseDetailList(orderDrugPurchaseDetailVOS);
            result.addAll(orderDrugPurchaseDetailVOS);
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke queryOrderDrugPurchaseDetailList error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return result;
    }

    /**
     * 组装订单商品明细返回值
     *
     * @param orderDrugPurchaseDetailVOS
     */
    public void buildOrderDrugPurchaseDetailList(List<OrderDrugPurchaseDetailVO> orderDrugPurchaseDetailVOS) {
        //医生信息
        Set<Long> doctorIds = Sets.newHashSetWithExpectedSize(8);
        orderDrugPurchaseDetailVOS.forEach(orderDrugPurchaseDetailVO -> {
            doctorIds.add(orderDrugPurchaseDetailVO.getDoctorId());
        });
        List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByIds(doctorIds);
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierIdAndSupplierInfoResponseMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderDrugPurchaseDetailVOS.stream().map(OrderDrugPurchaseDetailVO::getStoreId).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeIdAndAgencyStoreVOMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        //后台品类信息
        Set<Long> backCategoryIdList = orderDrugPurchaseDetailVOS.stream().map(OrderDrugPurchaseDetailVO::getBackCategoryId).collect(Collectors.toSet());
        Map<Long, BackCategorySearchVO> backCategoryInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(backCategoryIdList)) {
            backCategoryInfoMap.putAll(storeSkuRemotePlusService.getBackCategoryInfo(backCategoryIdList).stream().collect(Collectors.toMap(BackCategorySearchVO::getId, Function.identity())));
        }
        //商品优惠信息
        Set<String> codeList = orderDrugPurchaseDetailVOS.stream().filter(s -> Objects.nonNull(s.getDiscountInfo())).map(s -> s.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode()).collect(Collectors.toSet());
        Map<String, ProductDiscountInfoVO> discountInfoVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(codeList)) {
            discountInfoVOMap.putAll(storeSkuRemotePlusService.getDiscountInfo(codeList).stream().collect(Collectors.toMap(ProductDiscountInfoVO::getDiscountCode, Function.identity())));
        }
        //订单商品政策信息
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyService.list(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>().in(OmsOrderSkuIncentivePolicyDO::getOrderSn, orderDrugPurchaseDetailVOS.stream().map(OrderDrugPurchaseDetailVO::getOrderSn).collect(Collectors.toSet()))
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        Map<String, List<OmsOrderSkuIncentivePolicyDO>> skuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyDOS.stream().collect(Collectors.groupingBy(s -> s.getOrderSn() + StrUtil.C_COLON + s.getBusinessId() + StrUtil.C_COLON + s.getSkuCode()));
        for (OrderDrugPurchaseDetailVO orderDrugPurchaseDetailVO : orderDrugPurchaseDetailVOS) {
            orderDrugPurchaseDetailVO.setStoreName(storeIdAndAgencyStoreVOMap.get(orderDrugPurchaseDetailVO.getStoreId()).getStoreName());
            orderDrugPurchaseDetailVO.setSupplierName(supplierIdAndSupplierInfoResponseMap.get(orderDrugPurchaseDetailVO.getSupplierId()).getSupplierName());
            orderDrugPurchaseDetailVO.setOrderTypeName(OrderTypeEnum.getByCode(orderDrugPurchaseDetailVO.getOrderType()).getName() + "订单");
            if (OrderTypeEnum.isChineseMedicineType(orderDrugPurchaseDetailVO.getOrderType())) {
                orderDrugPurchaseDetailVO.setBuyQuantity(BigDecimalUtil.MG2G(orderDrugPurchaseDetailVO.getBuyQuantity()));
            }
            if (StrUtil.isEmpty(orderDrugPurchaseDetailVO.getMedicineFee()) || Long.valueOf(orderDrugPurchaseDetailVO.getMedicineFee()) == 0) {
                orderDrugPurchaseDetailVO.setMedicineFee(orderDrugPurchaseDetailVO.getOneSkuPayAmount());
            }
            BigDecimal productAmount = BigDecimal.valueOf(Long.parseLong(orderDrugPurchaseDetailVO.getProductAmount()));
            BigDecimal productTotalAmount = BigDecimal.valueOf(Long.parseLong(orderDrugPurchaseDetailVO.getProductAmount())).multiply(orderDrugPurchaseDetailVO.getBuyQuantity());
            orderDrugPurchaseDetailVO.setProductTotalAmount(BigDecimalUtil.F2Y(productTotalAmount).toString() + "元");
            //诊后病程服务费 = 政策费用 + 医生自设费用
            //Long postServiceFee = Long.valueOf(orderDrugPurchaseDetailVO.getPayTotalAmount()) - Long.valueOf(orderDrugPurchaseDetailVO.getMedicineFee()) * orderDrugPurchaseDetailVO.getBuyQuantity().longValue();
            //Long postServiceFee = (Long.valueOf(orderDrugPurchaseDetailVO.getOneSkuPayAmount()) - Long.valueOf(orderDrugPurchaseDetailVO.getMedicineFee())) * orderDrugPurchaseDetailVO.getBuyQuantity().longValue();
            BigDecimal postServiceFee = BigDecimal.ZERO;
            List<OmsOrderSkuIncentivePolicyDO> policyDOS = skuIncentivePolicyDOMap.get(orderDrugPurchaseDetailVO.getOrderSn() + StrUtil.C_COLON + orderDrugPurchaseDetailVO.getBusinessId() + StrUtil.C_COLON + orderDrugPurchaseDetailVO.getSkuCode());
            if (CollectionUtil.isNotEmpty(policyDOS)) {
                for (OmsOrderSkuIncentivePolicyDO policyDO : policyDOS) {
                    OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
                    if (Objects.nonNull(saleFeeInfo)) {
                        postServiceFee = postServiceFee.add(saleFeeInfo.getPolicyFee()).add(saleFeeInfo.getDoctorSelfSetFee());
                    }
                }
            }
            orderDrugPurchaseDetailVO.setPostServiceFee(BigDecimalUtil.F2Y(postServiceFee) + "元");
            orderDrugPurchaseDetailVO.setMedicineFee(BigDecimalUtil.F2Y(Long.valueOf(orderDrugPurchaseDetailVO.getMedicineFee())) + "元");
            orderDrugPurchaseDetailVO.setPayTotalAmount(BigDecimalUtil.F2Y(Long.valueOf(orderDrugPurchaseDetailVO.getPayTotalAmount())).toString() + "元");
            orderDrugPurchaseDetailVO.setProductAmount(BigDecimalUtil.F2Y(Long.valueOf(orderDrugPurchaseDetailVO.getProductAmount())).toString() + "元");
            if (Objects.nonNull(orderDrugPurchaseDetailVO.getDiscountInfo()) && CollectionUtil.isNotEmpty(orderDrugPurchaseDetailVO.getDiscountInfo().getDiscountDeatilInfoList()) && CollectionUtil.isNotEmpty(discountInfoVOMap)) {
                List<OrderItemDO.OrderDiscountInfo.DiscountDeatilInfo> discountDeatilInfoList = orderDrugPurchaseDetailVO.getDiscountInfo().getDiscountDeatilInfoList();
                BigDecimal discountPrice = BigDecimal.ZERO;
                for (OrderItemDO.OrderDiscountInfo.DiscountDeatilInfo discountDeatilInfo : discountDeatilInfoList) {
                    ProductDiscountInfoVO productDiscountInfoVO = discountInfoVOMap.get(discountDeatilInfo.getCode());
                    if (Objects.isNull(productDiscountInfoVO)) {
                        continue;
                    }
                    Long packageTotalAmount = (orderDrugPurchaseDetailVO.getBuyQuantity().longValue() / productDiscountInfoVO.getCount()) * productDiscountInfoVO.getTotalAmount();
                    discountPrice = discountPrice.add(productTotalAmount.subtract(BigDecimal.valueOf(packageTotalAmount)));
                }
                orderDrugPurchaseDetailVO.setDiscountAmount(BigDecimalUtil.F2Y(productAmount.subtract(BigDecimal.valueOf(Long.valueOf(orderDrugPurchaseDetailVO.getOneSkuPayAmount())))).toString() + "元");
                orderDrugPurchaseDetailVO.setDiscountTotalAmount(BigDecimalUtil.F2Y(discountPrice).toString() + "元");
                orderDrugPurchaseDetailVO.setDiscountInfo(null);
            } else {
                orderDrugPurchaseDetailVO.setDiscountAmount("0.00元");
                orderDrugPurchaseDetailVO.setDiscountTotalAmount("0.00元");
            }
            orderDrugPurchaseDetailVO.setOneSkuPayAmount(BigDecimalUtil.F2Y(Long.valueOf(orderDrugPurchaseDetailVO.getOneSkuPayAmount())).toString() + "元");
            orderDrugPurchaseDetailVO.setBackCategoryName(Objects.nonNull(backCategoryInfoMap.get(orderDrugPurchaseDetailVO.getBackCategoryId())) ? backCategoryInfoMap.get(orderDrugPurchaseDetailVO.getBackCategoryId()).getNamePath().replaceAll(",", ">") : CharSequenceUtil.EMPTY);
            orderDrugPurchaseDetailVO.setPayChannelTypeName(Objects.nonNull(orderDrugPurchaseDetailVO.getPayChannelType()) ? ChannelType.getChannelTypeByCode(orderDrugPurchaseDetailVO.getPayChannelType()).getChannelDesc() : CharSequenceUtil.EMPTY);
            orderDrugPurchaseDetailVO.setOrderStatusName(Objects.nonNull(CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDrugPurchaseDetailVO.getOrderSubStatus())) ? CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDrugPurchaseDetailVO.getOrderSubStatus()).getName() : CharSequenceUtil.EMPTY);
            orderDrugPurchaseDetailVO.setOrderPayTime(orderDrugPurchaseDetailVO.getPayStatus() > PayStatusEnum.NOT_PAID.getCode() ? orderDrugPurchaseDetailVO.getOrderPayTime() : null);
            orderDrugPurchaseDetailVO.setDeliveryTime(OrderStatusEnum.WAIT_DELIVER.getCode() < orderDrugPurchaseDetailVO.getOrderStatus() && Objects.nonNull(orderDrugPurchaseDetailVO.getDeliveryId()) ? orderDrugPurchaseDetailVO.getDeliveryTime() : null);
            if (Objects.nonNull(orderDrugPurchaseDetailVO.getInvoiceCode())) {
                List<String> invoiceCodes = Arrays.asList(orderDrugPurchaseDetailVO.getInvoiceCode().split(StrUtil.COMMA));
                orderDrugPurchaseDetailVO.setInvoiceCode(invoiceCodes.get(invoiceCodes.size() - 1));
            }
            //获取医生信息
            if (Objects.nonNull(orderDrugPurchaseDetailVO.getDoctorId())) {
                Optional<String> doctorName = doctorList.stream().filter(doctorInfoVO -> doctorInfoVO.getId().equals(orderDrugPurchaseDetailVO.getDoctorId())).map(DoctorInfoVO::getName).findFirst();
                doctorName.ifPresent(orderDrugPurchaseDetailVO::setDoctorName);
            }
        }
    }

    /**
     * 分页查询订单售后明细
     *
     * @param orderDrugPostsaleDetailRequest
     * @return
     */
    @Override
    public Page<OrderDrugPostsaleDetailVO> pageQueryOrderDrugPostsaleDetail(OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        Page<OrderDrugPostsaleDetailVO> page = new Page<>(orderDrugPostsaleDetailRequest.getPageNo(), orderDrugPostsaleDetailRequest.getPageSize());
        try {
            doctorQueryParam1(orderDrugPostsaleDetailRequest);
            List<OrderInfoMongoDO> orderInfoMongoDOS = orderInfoMongoDAO.queryOrderDrugPostsaleDetail(orderDrugPostsaleDetailRequest);
            Pair<List<OrderDrugPostsaleDetailVO>, Long> pair = filterOrderDrugPostsaleDetailList(orderDrugPostsaleDetailRequest, orderInfoMongoDOS, Boolean.TRUE);
            page.setTotal(pair.getRight());
            page.setRecords(pair.getLeft());
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke pageQueryOrderDrugPostsaleDetail error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return page;
    }

    private void doctorQueryParam1(OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        if (StrUtil.isBlank(orderDrugPostsaleDetailRequest.getDoctorName()) && orderDrugPostsaleDetailRequest.getDoctorId() == null) {
            return;
        }
        List<Long> doctorIds = new ArrayList<>();
        if (StrUtil.isBlank(orderDrugPostsaleDetailRequest.getDoctorName()) && orderDrugPostsaleDetailRequest.getDoctorId() != null) {
            doctorIds.add(orderDrugPostsaleDetailRequest.getDoctorId());
            orderDrugPostsaleDetailRequest.setDoctorIds(doctorIds);
            return;
        }
        DoctorQueryRequest doctorQueryRequest = new DoctorQueryRequest();
        doctorQueryRequest.setName(orderDrugPostsaleDetailRequest.getDoctorName());
        List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByName(doctorQueryRequest);
        doctorIds = doctorList.stream().map(DoctorInfoVO::getId).collect(Collectors.toList());
        if (StrUtil.isNotBlank(orderDrugPostsaleDetailRequest.getDoctorName()) && orderDrugPostsaleDetailRequest.getDoctorId() == null) {
            if (CollectionUtils.isEmpty(doctorIds)) {
                doctorIds.add(-1L);
            }
            orderDrugPostsaleDetailRequest.setDoctorIds(doctorIds);
        } else if (StrUtil.isNotBlank(orderDrugPostsaleDetailRequest.getDoctorName()) && orderDrugPostsaleDetailRequest.getDoctorId() != null) {
            List<Long> doctors1 = doctorIds.stream().filter(doctorId -> doctorId.equals(orderDrugPostsaleDetailRequest.getDoctorId())).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(doctors1)) {
                doctors1.add(-1L);
            }
            orderDrugPostsaleDetailRequest.setDoctorIds(doctors1);
        }
    }

    /**
     * 过滤售后商品返回值
     *
     * @param orderDrugPostsaleDetailRequest
     * @return
     */
    private Pair<List<OrderDrugPostsaleDetailVO>, Long> filterOrderDrugPostsaleDetailList(OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest, List<OrderInfoMongoDO> orderInfoMongoDOS, Boolean isPage) {
        Integer startIndex = (orderDrugPostsaleDetailRequest.getPageNo() - 1) * orderDrugPostsaleDetailRequest.getPageSize();
        Integer endIndex = startIndex + orderDrugPostsaleDetailRequest.getPageSize();
        Long count = 0L;
        Map<String, OrderInfoMongoDO> records = Maps.newHashMap();
        for (OrderInfoMongoDO orderInfoMongoDO : orderInfoMongoDOS) {
            Map<String, OrderInfoMongoDO.OrderItemMongoDO> orderItemMap = orderInfoMongoDO.getOrderItemList().stream().collect(Collectors.toMap(OrderInfoMongoDO.OrderItemMongoDO::getSkuCode, dto -> dto, (v1, v2) -> v1));
            Map<String, OrderInfoMongoDO.PostsaleMongoDO> postsaleMongoDOMap = orderInfoMongoDO.getPostsaleMongoDOList().stream().collect(Collectors.toMap(OrderInfoMongoDO.PostsaleMongoDO::getPostsaleSn, Function.identity()));
            List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOList = Lists.newArrayList();
            Map<String, OrderInfoMongoDO.PostsaleMongoDO> postsaleMap = Maps.newHashMap();
            for (OrderInfoMongoDO.PostsaleItemMongoDO postsaleItemMongoDO : orderInfoMongoDO.getPostsaleItemMongoDOList()) {
                if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getPostsaleSn()) && !postsaleItemMongoDO.getPostsaleSn().equals(orderDrugPostsaleDetailRequest.getPostsaleSn())) {
                    continue;
                }
                if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getSkuCode()) && !orderDrugPostsaleDetailRequest.getSkuCode().equals(postsaleItemMongoDO.getSkuCode())) {
                    continue;
                }
                if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getSkuName()) && (!orderDrugPostsaleDetailRequest.getSkuName().equals(postsaleItemMongoDO.getSkuName()) && !postsaleItemMongoDO.getSkuName().contains(orderDrugPostsaleDetailRequest.getSkuName()))) {
                    continue;
                }
                if (Objects.nonNull(orderDrugPostsaleDetailRequest.getBackCategoryId())) {
                    OrderInfoMongoDO.OrderItemMongoDO orderItemMongoDO = orderItemMap.get(postsaleItemMongoDO.getSkuCode());
                    if (!orderDrugPostsaleDetailRequest.getBackCategoryId().equals(orderItemMongoDO.getProductCategoryId())) {
                        continue;
                    }
                }
                if (Objects.nonNull(orderDrugPostsaleDetailRequest.getCreateStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getCreateEndTime())) {
                    if (Objects.isNull(postsaleItemMongoDO.getCreatedAt()) || DateUtil.toLocalDateTime(orderDrugPostsaleDetailRequest.getCreateStartTime()).isAfter(postsaleItemMongoDO.getCreatedAt()) || DateUtil.toLocalDateTime(orderDrugPostsaleDetailRequest.getCreateEndTime()).isBefore(postsaleItemMongoDO.getCreatedAt())) {
                        continue;
                    }
                }
                if (Objects.nonNull(orderDrugPostsaleDetailRequest.getRefundStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getRefundEndTime())) {
                    OrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO = postsaleMongoDOMap.get(postsaleItemMongoDO.getPostsaleSn());
                    if (Objects.isNull(postsaleMongoDO) || Objects.isNull(postsaleMongoDO.getRefundAt()) || DateUtil.toLocalDateTime(orderDrugPostsaleDetailRequest.getRefundStartTime()).isAfter(postsaleMongoDO.getRefundAt()) || DateUtil.toLocalDateTime(orderDrugPostsaleDetailRequest.getRefundEndTime()).isBefore(postsaleMongoDO.getRefundAt())) {
                        continue;
                    }
                }
                if (Objects.nonNull(orderDrugPostsaleDetailRequest.getReturnedStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getReturnedEndTime())) {
                    OrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO = postsaleMongoDOMap.get(postsaleItemMongoDO.getPostsaleSn());
                    if (Objects.isNull(postsaleMongoDO) || Objects.isNull(postsaleMongoDO.getReturnedAt()) || DateUtil.toLocalDateTime(orderDrugPostsaleDetailRequest.getReturnedStartTime()).isAfter(postsaleMongoDO.getReturnedAt()) || DateUtil.toLocalDateTime(orderDrugPostsaleDetailRequest.getReturnedEndTime()).isBefore(postsaleMongoDO.getReturnedAt())) {
                        continue;
                    }
                }
                if ((isPage && startIndex <= count && count < endIndex) || !isPage) {
                    postsaleItemMongoDOList.add(postsaleItemMongoDO);
                    postsaleMap.putIfAbsent(postsaleItemMongoDO.getPostsaleSn(), postsaleMongoDOMap.get(postsaleItemMongoDO.getPostsaleSn()));
                    OrderInfoMongoDO infoMongoDO = records.getOrDefault(orderInfoMongoDO.getOrderBaseInfo().getOrderSn(), orderInfoMongoDO);
                    infoMongoDO.setPostsaleMongoDOList(postsaleMap.values().stream().collect(Collectors.toList()));
                    infoMongoDO.setPostsaleItemMongoDOList(postsaleItemMongoDOList);
                    records.put(orderInfoMongoDO.getOrderBaseInfo().getOrderSn(), infoMongoDO);
                }
                count++;
            }
        }
        List<OrderDrugPostsaleDetailVO> orderDrugPostsaleDetailVOS = buildOrderDrugPostsaleDetailVO(records.values().stream().collect(Collectors.toList()));
        return Pair.of(orderDrugPostsaleDetailVOS, count);
    }

    private List<OrderDrugPostsaleDetailVO> buildOrderDrugPostsaleDetailVO(List<OrderInfoMongoDO> orderInfoMongoDOList) {
        //医生信息
        Set<Long> doctorIds = orderInfoMongoDOList.stream().flatMap(order -> order.getOrderItemList().stream().map(orderItem -> orderItem.getDoctorId())).collect(Collectors.toSet());
        List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByIds(doctorIds);
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderInfoMongoDOList.stream().map(s -> s.getOrderBaseInfo().getStoreId()).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        //后台品类信息
        Set<Long> backCategoryIdList = orderInfoMongoDOList.stream().flatMap(order -> order.getOrderItemList().stream()).map(orderItem -> orderItem.getProductCategoryId()).collect(Collectors.toSet());
        Map<Long, BackCategorySearchVO> backCategoryInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(backCategoryIdList)) {
            backCategoryInfoMap.putAll(storeSkuRemotePlusService.getBackCategoryInfo(backCategoryIdList).stream().collect(Collectors.toMap(BackCategorySearchVO::getId, Function.identity())));
        }
        List<OrderDrugPostsaleDetailVO> result = Lists.newArrayList();
        for (OrderInfoMongoDO orderInfoMongoDO : orderInfoMongoDOList) {
            OrderInfoMongoDO.OrderMongoDO orderBaseInfo = orderInfoMongoDO.getOrderBaseInfo();
            Map<String, OrderInfoMongoDO.OrderItemMongoDO> orderItemMap = orderInfoMongoDO.getOrderItemList().stream().collect(Collectors.toMap(s -> s.getSkuCode() + StrUtil.C_COLON + s.getBusinessSn(), dto -> dto, (v1, v2) -> v1));
            Map<String, OrderInfoMongoDO.PostsaleMongoDO> postsaleMongoDOMap = orderInfoMongoDO.getPostsaleMongoDOList().stream().collect(Collectors.toMap(OrderInfoMongoDO.PostsaleMongoDO::getPostsaleSn, Function.identity()));
            Map<String, List<OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO>> skuMap = CollectionUtil.isNotEmpty(orderInfoMongoDO.getOrderSkuIncentivePolicyMongoDOList()) ? orderInfoMongoDO.getOrderSkuIncentivePolicyMongoDOList().stream()
                    .collect(Collectors.groupingBy(s -> s.getSkuCode() + StrUtil.C_COLON + s.getSerialNumber())) : new HashMap<>();
            for (OrderInfoMongoDO.PostsaleItemMongoDO postsaleItemMongoDO : orderInfoMongoDO.getPostsaleItemMongoDOList()) {
                OrderInfoMongoDO.OrderItemMongoDO orderItemMongoDO = orderItemMap.get(postsaleItemMongoDO.getSkuCode() + StrUtil.C_COLON + postsaleItemMongoDO.getBusinessSn());
                OrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO = postsaleMongoDOMap.get(postsaleItemMongoDO.getPostsaleSn());
                List<OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO> orderSkuIncentivePolicyMongoDOS = skuMap.get(postsaleItemMongoDO.getSkuCode() + StrUtil.C_COLON + postsaleItemMongoDO.getBusinessSn());
                OrderDrugPostsaleDetailVO postsaleDetailVO = OrderDrugPostsaleDetailVO.builder()
                        .postsaleSn(postsaleMongoDO.getPostsaleSn())
                        .orderSn(postsaleMongoDO.getOrderSn())
                        .skuCode(postsaleItemMongoDO.getSkuCode())
                        .skuName(postsaleItemMongoDO.getSkuName())
                        .backCategoryId(orderItemMongoDO.getProductCategoryId())
                        .backCategoryName(Objects.nonNull(orderItemMongoDO.getProductCategoryId()) && Objects.nonNull(backCategoryInfoMap.get(orderItemMongoDO.getProductCategoryId())) ? backCategoryInfoMap.get(orderItemMongoDO.getProductCategoryId()).getNamePath().replaceAll(",", ">") : CharSequenceUtil.EMPTY)
                        .storeId(orderBaseInfo.getStoreId())
                        .storeName(storeMap.get(orderBaseInfo.getStoreId()).getStoreName())
                        .supplierId(orderBaseInfo.getSupplierId())
                        .supplierName(supplierMap.get(orderBaseInfo.getSupplierId()).getSupplierName())
                        .orderType(orderBaseInfo.getOrderType())
                        .orderTypeName(OrderTypeEnum.getByCode(orderBaseInfo.getOrderType()).getName() + "订单")
                        .oneSkuPayAmount(BigDecimalUtil.F2Y(orderItemMongoDO.getOneSkuPayAmount()) + "元")
                        .payTotalAmount(BigDecimalUtil.F2Y(orderItemMongoDO.getPayAmount()) + "元")
                        .returnQuantity(OrderTypeEnum.isChineseMedicineType(orderBaseInfo.getOrderType()) ? BigDecimalUtil.MG2G(postsaleItemMongoDO.getReturnQuantity()) : postsaleItemMongoDO.getReturnQuantity())
                        .returnShouldAmount(BigDecimalUtil.F2Y(postsaleItemMongoDO.getReturnShould()) + "元")
                        .returnAmount((postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.RECEIVED_REFUND.getCode()) || postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode())) && Objects.nonNull(postsaleItemMongoDO.getReturnPrice()) ? BigDecimalUtil.F2Y(postsaleItemMongoDO.getReturnPrice()) + "元" : null)
                        .postsaleCreatedAt(postsaleMongoDO.getCreatedAt())
                        .orderPayTime(orderBaseInfo.getPayStatus() > PayStatusEnum.NOT_PAID.getCode() ? orderBaseInfo.getPaymentTime() : null)
                        .payChannelType(postsaleMongoDO.getPayChannel())
                        .payChannelTypeName(ChannelType.getChannelTypeByCode(postsaleMongoDO.getPayChannel()).getChannelDesc())
                        .payTransactionId(orderBaseInfo.getPayTransactionId())
                        .refundAt(postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.RECEIVED_REFUND.getCode()) || postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode()) ? postsaleMongoDO.getRefundAt() : null)
                        .sendTime(OrderStatusEnum.WAIT_DELIVER.getCode() < orderBaseInfo.getOrderStatus() && Objects.nonNull(orderInfoMongoDO.getLogisticsOrderMongoDO()) ? orderBaseInfo.getDeliveryTime() : null)
                        .returnedTime(postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.RECEIVED_NO_REFUND.getCode()) || postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.RECEIVED_REFUND.getCode()) ? postsaleMongoDO.getReturnedAt() : null)
                        .postsaleStatus(postsaleMongoDO.getPostsaleStatus())
                        .postsaleStatusStr(PostsaleStatusEnum.val(postsaleMongoDO.getPostsaleStatus()).getContent())
                        .doctorId(orderItemMongoDO.getDoctorId())
                        .build();
                if (CollectionUtil.isNotEmpty(orderSkuIncentivePolicyMongoDOS)) {
                    BigDecimal medicineFee = orderSkuIncentivePolicyMongoDOS.stream().filter(s -> Objects.nonNull(s.getMedicineFee())).map(OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO::getMedicineFee).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal medicineRefund = orderSkuIncentivePolicyMongoDOS.stream().filter(s -> Objects.nonNull(s.getMedicineRefund())).map(OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO::getMedicineRefund).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal policyFee = orderSkuIncentivePolicyMongoDOS.stream().filter(s -> Objects.nonNull(s.getPolicyFee())).map(OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO::getPolicyFee).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal ploicyRefund = orderSkuIncentivePolicyMongoDOS.stream().filter(s -> Objects.nonNull(s.getPloicyRefund())).map(OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO::getPloicyRefund).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal doctorSelfSetFee = orderSkuIncentivePolicyMongoDOS.stream().filter(s -> Objects.nonNull(s.getDoctorSelfSetFee())).map(OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO::getDoctorSelfSetFee).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal doctorSelfSetRefund = orderSkuIncentivePolicyMongoDOS.stream().filter(s -> Objects.nonNull(s.getDoctorSelfSetRefund())).map(OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO::getDoctorSelfSetRefund).reduce(BigDecimal.ZERO, BigDecimal::add);
                    //实退占实付比例
                    BigDecimal ratio = BigDecimal.valueOf(postsaleItemMongoDO.getReturnShould()).divide(BigDecimal.valueOf(orderItemMongoDO.getPayAmount()), 4, RoundingMode.HALF_UP);
                    BigDecimal returnShouldMedicineFee = ratio.multiply(medicineFee).setScale(0, RoundingMode.HALF_UP);
                    BigDecimal returnShouldPostServiceFee = BigDecimal.valueOf(postsaleItemMongoDO.getReturnShould()).subtract(returnShouldMedicineFee);
                    if (policyFee.add(doctorSelfSetFee).compareTo(BigDecimal.ZERO) == 0) {
                        returnShouldPostServiceFee = BigDecimal.ZERO;
                        returnShouldMedicineFee = BigDecimal.valueOf(postsaleItemMongoDO.getReturnShould());
                    } else if (medicineFee.compareTo(BigDecimal.ZERO) == 0) {
                        returnShouldMedicineFee = BigDecimal.ZERO;
                        returnShouldPostServiceFee = BigDecimal.valueOf(postsaleItemMongoDO.getReturnShould());
                    }
                    postsaleDetailVO.setReturnShouldMedicineFee(BigDecimalUtil.F2Y(returnShouldMedicineFee.longValue()) + "元");
                    postsaleDetailVO.setReturnMedicineFee(BigDecimalUtil.F2Y(medicineRefund) + "元");
                    postsaleDetailVO.setReturnShouldPostServiceFee(BigDecimalUtil.F2Y(returnShouldPostServiceFee) + "元");
                    if (postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.RECEIVED_REFUND.getCode()) || postsaleMongoDO.getPostsaleStatus().equals(PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode())) {
                        postsaleDetailVO.setReturnPostServiceFee(BigDecimalUtil.F2Y(ploicyRefund.add(doctorSelfSetRefund)) + "元");
                    }
                } else {
                    postsaleDetailVO.setReturnShouldMedicineFee(BigDecimalUtil.F2Y(postsaleItemMongoDO.getReturnShould()) + "元");
                    postsaleDetailVO.setReturnMedicineFee(postsaleDetailVO.getReturnAmount());
                }
                //获取医生信息
                if (Objects.nonNull(postsaleDetailVO.getDoctorId())) {
                    Optional<String> doctorName = doctorList.stream().filter(doctorInfoVO -> doctorInfoVO.getId().equals(postsaleDetailVO.getDoctorId())).map(DoctorInfoVO::getName).findFirst();
                    doctorName.ifPresent(postsaleDetailVO::setDoctorName);
                }
                result.add(postsaleDetailVO);
            }
        }
        return result.stream().sorted(Comparator.comparing(OrderDrugPostsaleDetailVO::getPostsaleCreatedAt).reversed()).collect(Collectors.toList());
    }

    /**
     * 查询订单商品售后明细列表
     *
     * @param orderDrugPostsaleDetailRequest
     * @return
     */
    @Override
    public List<OrderDrugPostsaleDetailVO> queryOrderDrugPostsaleDetailList(OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        List<OrderDrugPostsaleDetailVO> result = Lists.newArrayList();
        try {
            doctorQueryParam1(orderDrugPostsaleDetailRequest);
            List<OrderInfoMongoDO> orderInfoMongoDOS = orderInfoMongoDAO.queryOrderDrugPostsaleDetail(orderDrugPostsaleDetailRequest);
            Pair<List<OrderDrugPostsaleDetailVO>, Long> pair = filterOrderDrugPostsaleDetailList(orderDrugPostsaleDetailRequest, orderInfoMongoDOS, Boolean.FALSE);
            result.addAll(pair.getLeft());
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke queryOrderDrugPostsaleDetailList error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return result;
    }

    /**
     * 分页运费收入明细
     *
     * @param freightIncomeDetailRequest
     * @return
     */
    @Override
    public Page<OrderFreightIncomeDetailVO> pageQueryOrderFreightIncomeDetail(OrderFreightIncomeDetailRequest freightIncomeDetailRequest) {
        Page<OrderFreightIncomeDetailVO> page = new Page<>(freightIncomeDetailRequest.getPageNo(), freightIncomeDetailRequest.getPageSize());
        try {
            Pair<List<OrderFreightIncomeDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderFreightIncomeDetail(freightIncomeDetailRequest, Boolean.TRUE);
            page.setTotal(pair.getRight());
            List<OrderFreightIncomeDetailVO> freightIncomeDetailVOS = pair.getLeft();
            buildOrderFreightIncomeDetailVO(freightIncomeDetailVOS);
            page.setRecords(freightIncomeDetailVOS);
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke pageQueryOrderFreightIncomeDetail error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return page;
    }

    /**
     * 组装订单运费明细返回值
     *
     * @param orderDrugPostsaleDetailVOS
     */
    private void buildOrderFreightIncomeDetailVO(List<OrderFreightIncomeDetailVO> orderDrugPostsaleDetailVOS) {
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierIdAndSupplierInfoResponseMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderDrugPostsaleDetailVOS.stream().map(OrderFreightIncomeDetailVO::getStoreId).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeIdAndAgencyStoreVOMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        for (OrderFreightIncomeDetailVO orderDrugPostsaleDetailVO : orderDrugPostsaleDetailVOS) {
            orderDrugPostsaleDetailVO.setStoreName(Objects.nonNull(storeIdAndAgencyStoreVOMap.get(orderDrugPostsaleDetailVO.getStoreId())) ? storeIdAndAgencyStoreVOMap.get(orderDrugPostsaleDetailVO.getStoreId()).getStoreName() : CharSequenceUtil.EMPTY);
            orderDrugPostsaleDetailVO.setSupplierName(Objects.nonNull(supplierIdAndSupplierInfoResponseMap.get(orderDrugPostsaleDetailVO.getSupplierId())) ? supplierIdAndSupplierInfoResponseMap.get(orderDrugPostsaleDetailVO.getSupplierId()).getSupplierName() : CharSequenceUtil.EMPTY);
            orderDrugPostsaleDetailVO.setOrderTypeName(OrderTypeEnum.getByCode(orderDrugPostsaleDetailVO.getOrderType()).getName() + "订单");
            orderDrugPostsaleDetailVO.setFreightAmount(Objects.nonNull(orderDrugPostsaleDetailVO.getFreightAmount()) ? BigDecimalUtil.F2Y(Long.valueOf(orderDrugPostsaleDetailVO.getFreightAmount())).toString() + "元" : null);
            orderDrugPostsaleDetailVO.setPayChannelTypeName(Objects.nonNull(orderDrugPostsaleDetailVO.getPayChannelType()) ? ChannelType.getChannelTypeByCode(orderDrugPostsaleDetailVO.getPayChannelType()).getChannelDesc() : null);
            orderDrugPostsaleDetailVO.setOrderStatusName(Objects.nonNull(CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDrugPostsaleDetailVO.getOrderSubStatus())) ? CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDrugPostsaleDetailVO.getOrderSubStatus()).getName() : null);
            orderDrugPostsaleDetailVO.setPayTime(orderDrugPostsaleDetailVO.getPayStatus() > PayStatusEnum.NOT_PAID.getCode() ? orderDrugPostsaleDetailVO.getPayTime() : null);
        }
    }

    /**
     * 分页运费收入明细
     *
     * @param freightIncomeDetailRequest
     * @return
     */
    @Override
    public List<OrderFreightIncomeDetailVO> queryOrderFreightIncomeDetailList(OrderFreightIncomeDetailRequest freightIncomeDetailRequest) {
        List<OrderFreightIncomeDetailVO> result = Lists.newArrayList();
        try {
            Pair<List<OrderFreightIncomeDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderFreightIncomeDetail(freightIncomeDetailRequest, Boolean.FALSE);
            List<OrderFreightIncomeDetailVO> orderDrugPostsaleDetailVOS = pair.getLeft();
            buildOrderFreightIncomeDetailVO(orderDrugPostsaleDetailVOS);
            result.addAll(orderDrugPostsaleDetailVOS);
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke queryOrderFreightIncomeDetailList error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return result;
    }

    /**
     * 分页运费售后明细
     *
     * @param orderFreightPostsaleDetailRequest
     * @return
     */
    @Override
    public Page<OrderFreightPostsaleDetailVO> pageQueryOrderFreightPostsaleDetail(OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest) {
        Page<OrderFreightPostsaleDetailVO> page = new Page<>(orderFreightPostsaleDetailRequest.getPageNo(), orderFreightPostsaleDetailRequest.getPageSize());
        try {
            Pair<List<OrderFreightPostsaleDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderFreightPostsaleDetail(orderFreightPostsaleDetailRequest, Boolean.TRUE);
            page.setTotal(pair.getRight());
            List<OrderFreightPostsaleDetailVO> orderFreightPostsaleDetailVOS = pair.getLeft();
            buildOrderFreightPostsaleDetailVO(orderFreightPostsaleDetailVOS);
            page.setRecords(orderFreightPostsaleDetailVOS);
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            log.error("invoke pageQueryOrderFreightPostsaleDetail error", e);
            throw new BusinessException(QUERY_ERROR);
        }
        return page;
    }

    /**
     * 组装订单运费售后明细返回值
     *
     * @param orderFreightPostsaleDetailVOS
     */
    private void buildOrderFreightPostsaleDetailVO(List<OrderFreightPostsaleDetailVO> orderFreightPostsaleDetailVOS) {
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierIdAndSupplierInfoResponseMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderFreightPostsaleDetailVOS.stream().map(OrderFreightPostsaleDetailVO::getStoreId).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeIdAndAgencyStoreVOMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        for (OrderFreightPostsaleDetailVO orderFreightPostsaleDetailVO : orderFreightPostsaleDetailVOS) {
            orderFreightPostsaleDetailVO.setStoreName(Objects.nonNull(storeIdAndAgencyStoreVOMap.get(orderFreightPostsaleDetailVO.getStoreId())) ? storeIdAndAgencyStoreVOMap.get(orderFreightPostsaleDetailVO.getStoreId()).getStoreName() : CharSequenceUtil.EMPTY);
            orderFreightPostsaleDetailVO.setSupplierName(Objects.nonNull(supplierIdAndSupplierInfoResponseMap.get(orderFreightPostsaleDetailVO.getSupplierId())) ? supplierIdAndSupplierInfoResponseMap.get(orderFreightPostsaleDetailVO.getSupplierId()).getSupplierName() : CharSequenceUtil.EMPTY);
            orderFreightPostsaleDetailVO.setOrderTypeName(OrderTypeEnum.getByCode(orderFreightPostsaleDetailVO.getOrderType()).getName() + "订单");
            orderFreightPostsaleDetailVO.setFreightPayAmount(Objects.nonNull(orderFreightPostsaleDetailVO.getFreightPayAmount()) ? BigDecimalUtil.F2Y(Long.valueOf(orderFreightPostsaleDetailVO.getFreightPayAmount())).toString() + "元" : null);
            orderFreightPostsaleDetailVO.setFreightShouldReturnAmount(Objects.nonNull(orderFreightPostsaleDetailVO.getFreightShouldReturnAmount()) ? BigDecimalUtil.F2Y(Long.valueOf(orderFreightPostsaleDetailVO.getFreightShouldReturnAmount())).toString() + "元" : null);
            orderFreightPostsaleDetailVO.setPayChannelTypeName(Objects.nonNull(orderFreightPostsaleDetailVO.getPayChannelType()) ? ChannelType.getChannelTypeByCode(orderFreightPostsaleDetailVO.getPayChannelType()).getChannelDesc() : null);
            orderFreightPostsaleDetailVO.setPostsaleStatusName(PostsaleStatusEnum.val(orderFreightPostsaleDetailVO.getPostsaleStatus()).getContent());
            orderFreightPostsaleDetailVO.setPayTime(orderFreightPostsaleDetailVO.getPayStatus() > PayStatusEnum.NOT_PAID.getCode() ? orderFreightPostsaleDetailVO.getPayTime() : null);
            if (orderFreightPostsaleDetailVO.getPostsaleStatus().equals(PostsaleStatusEnum.RECEIVED_REFUND.getCode()) || orderFreightPostsaleDetailVO.getPostsaleStatus().equals(PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode())) {
                orderFreightPostsaleDetailVO.setFreightReturnAmount(Objects.nonNull(orderFreightPostsaleDetailVO.getFreightReturnAmount()) ? BigDecimalUtil.F2Y(Long.valueOf(orderFreightPostsaleDetailVO.getFreightReturnAmount())).toString() + "元" : null);
            } else {
                orderFreightPostsaleDetailVO.setFreightReturnAmount(null);
                orderFreightPostsaleDetailVO.setRefundAt(null);
            }
        }
    }

    /**
     * 查询运费售后明细列表
     *
     * @param freightIncomeDetailRequest
     * @return
     */
    @Override
    public List<OrderFreightPostsaleDetailVO> queryOrderFreightPostsaleDetail(OrderFreightPostsaleDetailRequest freightIncomeDetailRequest) {
        List<OrderFreightPostsaleDetailVO> result = Lists.newArrayList();
        try {
            Pair<List<OrderFreightPostsaleDetailVO>, Long> pair = orderInfoMongoDAO.queryOrderFreightPostsaleDetail(freightIncomeDetailRequest, Boolean.FALSE);
            List<OrderFreightPostsaleDetailVO> orderFreightPostsaleDetailVOS = pair.getLeft();
            buildOrderFreightPostsaleDetailVO(orderFreightPostsaleDetailVOS);
            result.addAll(pair.getLeft());
        } catch (UncategorizedMongoDbException e) {
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (MongoQueryException e) {
            log.error("invoke queryOrderFreightPostsaleDetail error", e);
            throw new BusinessException(MONGO_OUT_OF_MEMORY_ERROR);
        } catch (Exception e) {
            throw new BusinessException(QUERY_ERROR);
        }
        return result;
    }

    /**
     * 分页查询订单发票明细
     *
     * @param orderInvoiceDetailRequest
     * @return
     */
    @Override
    public Page<OrderInvoiceDetailVO> pageQueryOrderInvoiceDetailVO(OrderInvoiceDetailRequest orderInvoiceDetailRequest) {
        Page<OrderInvoiceDetailVO> entityPage = new Page<>(orderInvoiceDetailRequest.getPageNo(), orderInvoiceDetailRequest.getPageSize());
        if (orderInvoiceDetailRequest.getPageSize() > 100) {
            entityPage.setSize(-1);
        }
        Page<OrderInvoiceDetailVO> detailVOPage = orderInvoiceMapper.pageQueryOrderInvoiceDetailVO(entityPage, orderInvoiceDetailRequest);
        Page<OrderInvoiceDetailVO> page = new Page<>(orderInvoiceDetailRequest.getPageNo(), orderInvoiceDetailRequest.getPageSize());
        List<OrderInvoiceDetailVO> orderInvoiceDetailVOS = detailVOPage.getRecords();
        page.setTotal(detailVOPage.getTotal());
        buildOrderInvoiceDetailVO(orderInvoiceDetailVOS);
        page.setRecords(orderInvoiceDetailVOS);
        return page;
    }

    /**
     * 组装订单发票明细
     *
     * @param orderInvoiceDetailVOS
     */
    private void buildOrderInvoiceDetailVO(List<OrderInvoiceDetailVO> orderInvoiceDetailVOS) {
        if (CollectionUtil.isEmpty(orderInvoiceDetailVOS)) {
            return;
        }
        //供应商信息
        List<SupplierInfoResponse> supplierInfoResponseList = supplierManageRemoteApi.queryAll().getData();
        Map<Long, SupplierInfoResponse> supplierIdAndSupplierInfoResponseMap = supplierInfoResponseList.stream().collect(Collectors.toMap(SupplierInfoResponse::getSupplierId, Function.identity()));
        //店铺信息
        List<AgencyStoreVO> agencyStoreVOList = chineseRemoteApi.listAgencyByStoreIds(orderInvoiceDetailVOS.stream().map(OrderInvoiceDetailVO::getStoreId).collect(Collectors.toSet())).getData();
        Map<Long, AgencyStoreVO> storeIdAndAgencyStoreVOMap = agencyStoreVOList.stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, Function.identity()));
        //商品供应商编码信息
        Map<Long, List<OrderInvoiceDetailVO>> storeIdDetailVOMap = orderInvoiceDetailVOS.stream().collect(Collectors.groupingBy(OrderInvoiceDetailVO::getStoreId));
        storeIdDetailVOMap.forEach((storeId, detailVOList) -> {
            Map<Long, List<OrderInvoiceDetailVO>> supplierIdDetailVOMap = detailVOList.stream().collect(Collectors.groupingBy(OrderInvoiceDetailVO::getSupplierId));
            supplierIdDetailVOMap.forEach((supplierId, detailVOS) -> {
                List<String> skuCodeList = detailVOS.stream().map(OrderInvoiceDetailVO::getSkuCode).collect(Collectors.toList());
                List<List<String>> partition = Lists.partition(skuCodeList, 200);
                Map<String, String> goodCodeMap = Maps.newHashMap();
                for (List<String> skuCodeS : partition) {
                    ResultVO<Map<String, String>> result = stockManageRemoteApi.getSupplierSkuInfoBySkuCode(storeId, supplierId, skuCodeS);
                    goodCodeMap.putAll(result.getData());
                }
                if (CollectionUtil.isNotEmpty(goodCodeMap)) {
                    for (OrderInvoiceDetailVO detailVO : detailVOS) {
                        detailVO.setGoodsCode(goodCodeMap.get(detailVO.getSkuCode()));
                    }
                }
            });
        });
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyService.list(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>().in(OmsOrderSkuIncentivePolicyDO::getOrderSn, orderInvoiceDetailVOS.stream().map(OrderInvoiceDetailVO::getOrderSn).collect(Collectors.toList()))
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        Map<String, List<OmsOrderSkuIncentivePolicyDO>> skuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyDOS.stream().collect(Collectors.groupingBy(s -> s.getOrderSn() + StrUtil.C_COLON + s.getBusinessId() + StrUtil.C_COLON + s.getSkuCode()));
        for (OrderInvoiceDetailVO orderInvoiceDetailVO : orderInvoiceDetailVOS) {
            orderInvoiceDetailVO.setStoreName(Objects.nonNull(storeIdAndAgencyStoreVOMap.get(orderInvoiceDetailVO.getStoreId())) ? storeIdAndAgencyStoreVOMap.get(orderInvoiceDetailVO.getStoreId()).getStoreName() : CharSequenceUtil.EMPTY);
            orderInvoiceDetailVO.setSupplierName(Objects.nonNull(supplierIdAndSupplierInfoResponseMap.get(orderInvoiceDetailVO.getSupplierId())) ? supplierIdAndSupplierInfoResponseMap.get(orderInvoiceDetailVO.getSupplierId()).getSupplierName() : CharSequenceUtil.EMPTY);
            orderInvoiceDetailVO.setOrderTypeName(OrderTypeEnum.getByCode(orderInvoiceDetailVO.getOrderType()).getName() + "订单");
            orderInvoiceDetailVO.setInvoiceTotalAmount(Objects.nonNull(orderInvoiceDetailVO.getInvoiceTotalAmount()) ? BigDecimalUtil.F2Y(Long.valueOf(orderInvoiceDetailVO.getInvoiceTotalAmount())).toString() + "元" : null);
            orderInvoiceDetailVO.setSkuPayAmount(Objects.nonNull(orderInvoiceDetailVO.getSkuPayAmount()) ? BigDecimalUtil.F2Y(Long.valueOf(orderInvoiceDetailVO.getSkuPayAmount())).toString() + "元" : null);
            if (Objects.nonNull(orderInvoiceDetailVO.getInvoiceType())) {
                if (orderInvoiceDetailVO.getInvoiceType().equals(InvoiceTypeEnum.POSITIVE_INVOICE.getCode())) {
                    orderInvoiceDetailVO.setInvoiceTypeName("蓝票");
                } else if (orderInvoiceDetailVO.getInvoiceType().equals(InvoiceTypeEnum.RED_INVOICE.getCode())) {
                    orderInvoiceDetailVO.setInvoiceTypeName(InvoiceTypeEnum.RED_INVOICE.getName());
                }
            }
            orderInvoiceDetailVO.setQuantity(OrderTypeEnum.isChineseMedicineType(orderInvoiceDetailVO.getOrderType()) ? BigDecimalUtil.MG2G(BigDecimal.valueOf(orderInvoiceDetailVO.getQuantity())).longValue() : orderInvoiceDetailVO.getQuantity());
            orderInvoiceDetailVO.setInvoiceStatusName(Objects.nonNull(orderInvoiceDetailVO.getInvoiceStatus()) ? InvoiceStatusEnum.getByCode(orderInvoiceDetailVO.getInvoiceStatus()).getName() : null);
            //药费 + 诊后服务管理费
            List<OmsOrderSkuIncentivePolicyDO> policyDOS = skuIncentivePolicyDOMap.get(orderInvoiceDetailVO.getOrderSn() + StrUtil.C_COLON + orderInvoiceDetailVO.getBusinessId() + StrUtil.C_COLON + orderInvoiceDetailVO.getSkuCode());
            if (CollectionUtil.isNotEmpty(policyDOS)) {
                BigDecimal medicineFee = BigDecimal.ZERO;
                BigDecimal postServiceFee = BigDecimal.ZERO;
                for (OmsOrderSkuIncentivePolicyDO policyDO : policyDOS) {
                    OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
                    if (Objects.nonNull(saleFeeInfo)) {
                        medicineFee = medicineFee.add(saleFeeInfo.getMedicineFee());
                        postServiceFee = postServiceFee.add(saleFeeInfo.getPolicyFee()).add(saleFeeInfo.getDoctorSelfSetFee());
                    }
                }
                orderInvoiceDetailVO.setMedicineFee(BigDecimalUtil.F2Y(medicineFee) + "元");
                orderInvoiceDetailVO.setPostServiceFee(BigDecimalUtil.F2Y(postServiceFee) + "元");
            } else {
                orderInvoiceDetailVO.setMedicineFee(orderInvoiceDetailVO.getSkuPayAmount());
            }
        }
    }

    /**
     * 查询订单发票明细列表
     *
     * @param orderInvoiceDetailRequest
     * @return
     */
    @Override
    public List<OrderInvoiceDetailVO> queryOrderInvoiceDetailVOList(OrderInvoiceDetailRequest orderInvoiceDetailRequest) {
        List<OrderInvoiceDetailVO> orderInvoiceDetailVOS = orderInvoiceMapper.queryOrderInvoiceDetailVOList(orderInvoiceDetailRequest);
        if (CollectionUtil.isEmpty(orderInvoiceDetailVOS)) {
            return Lists.newArrayList();
        }
        buildOrderInvoiceDetailVO(orderInvoiceDetailVOS);
        return orderInvoiceDetailVOS;
    }

}
