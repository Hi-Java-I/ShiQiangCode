package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.order.constants.enums.CmsPageOrderStatusEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.constants.OrderConstant;
import com.naiterui.ehp.bs.cms.common.config.DataMoveConfigProperties;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.constants.RecomConstants;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.mall.service.impl.MallProductServicePlus;
import com.naiterui.ehp.bs.cms.modules.mall.vo.PostSaleVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.Order;
import com.naiterui.ehp.bs.cms.modules.oms.entity.OrderUser;
import com.naiterui.ehp.bs.cms.modules.oms.entity.mongo.OrderLogEntity;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.*;
import com.naiterui.ehp.bs.cms.modules.oms.mongo.IOrderLogMongoRepository;
import com.naiterui.ehp.bs.cms.modules.oms.service.IOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.PharmacyMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.WarehouseMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseSelectVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.MedicationRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.RecomAuditLogMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicationRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.HealthPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

import static com.naiterui.ehp.bs.cms.common.utils.DateUtils.DATE_FORMAT;

@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private OrderUserMapper orderUserMapper;
    @Autowired
    private PostSaleOrderMapper postSaleOrderMapper;
    @Autowired
    private OrderLogMapper orderLogMapper;
    @Autowired
    private RecomAuditLogMapper recomAuditLogMapper;
    @Autowired
    private PharmacyMapper pharmacyMapper;
    @Autowired
    private WarehouseMapper warehouseMapper;
    @Autowired
    private IMedicationRecomService medicationRecomService;
    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Autowired
    private DataMoveConfigProperties dataMoveConfigProperties;
    @Autowired
    private IOrderLogMongoRepository orderLogMongoRepository;
    @Resource
    MallProductServicePlus mallProductServicePlus;
    @Resource
    private Order2CmsRemoteApi order2CmsRemoteApi;

    private static final String ORDER_AUDIT_CONTROL_KEY = "health_mall_order:control";
    public static final List<Integer> RECOMMEND_STATUS = Lists.newArrayList(1, 2);
    
    private final String[] ORDER_STATUS_STR = new String[]{"","待付款","待审核","订单审核完成","库房分配完成","药店已确认订单","订单已发货","订单已签收","已取消","退货中","已退货"};
    private final String[] CHANNEL_TYPE_STR = new String[]{"", "微信", "宁波银行", "支付宝", "支付宝"};

    /**
     * 支付状态(0:未支付,1:已支付,2:退款)
     */
    private final String[] PAY_STATUS_STR = new String[]{"未支付", "已支付", "退款"};
    /**
     * 处方类型(1 西医处方 2 中医处方)
     */
    private final String[] RECOM_TYPE_STR = new String[]{"", "西医处方", "中医处方"};

    private final String[] INVOICE_STATUS = new String[]{"" ,"","开票中","开票成功","开票失败" };

    @Override
    public PageVO<OrderVO> queryPage(PageParamsVO pageParamsVO, OrderVO orderVO) throws BusinessException {
        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, orderVO);
        entityWrapper.notInSql("t.recom_type","3");
        if(pageParamsVO.getDateGte() ==null || pageParamsVO.getDateGte().isEmpty() || DateUtils.getDateStringDiff(pageParamsVO.getDateGte(), pageParamsVO.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 93){
            throw new BusinessException("查询订单时间需要在三个月之内");
        }

        Page<OrderVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        for (OrderVO record : page.getRecords()) {
            if (record.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
                record.setNoAfterSales(true);
            }
            if (record.getReturned() == OrderConstant.return_status_returning){
                record.setOrderStatus(OrderConstant.order_status_returning);
            }else if(record.getReturned() == OrderConstant.return_status_returned){
                record.setOrderStatus(OrderConstant.order_status_returned);
            }
        }
        return PageVO.toPageVo(page);
    }

    /*@Override
    public PageVO<OrderVO2> queryPage2(PageParamsVO pageParamsVO, OrderVO orderVO) throws BusinessException {
        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, orderVO);
        entityWrapper.inSql("t.recom_type", "1, 2");
        Page<OrderVO2> page = this.baseMapper.getPage2(pageParamsVO.getPage(), entityWrapper);
        for (OrderVO2 orderVO2 : page.getRecords()) {
            Integer agencyId = orderVO2.getAgencyId();
            orderVO2.setAgencyName(AgencyEnum.TONGLU.getCode().equals(agencyId) ? "桐庐施强互联网医院" : "海南施强互联网医院");

            orderVO2.setWpName(Objects.isNull(orderVO2.getPwName()) ? orderVO2.getPpName() : orderVO2.getPwName());

            orderVO2.setRefundAt(Objects.isNull(orderVO2.getSriChangedAt()) ? orderVO2.getEpoRefundAt() : orderVO2.getSriChangedAt());

            orderVO2.setOldData(getOldDataFromOrderVo2(orderVO2));
            if (orderVO2.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
                orderVO2.setNoAfterSales(true);
            }
            if (OrderConstant.return_status_returning.equals(orderVO2.getReturned())) {
                orderVO2.setOrderStatus(OrderConstant.order_status_returning);
            } else if (OrderConstant.return_status_returned.equals(orderVO2.getReturned())) {
                orderVO2.setOrderStatus(OrderConstant.order_status_returned);
            }
        }
        return PageVO.toPageVo(page);
    }*/

    @Override
    public PageVO<OrderVO2> queryPage2(PageParamsVO pageParamsVO, OrderVO orderVO) throws BusinessException {

        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, orderVO);
        entityWrapper.inSql("t.recom_type", "1, 2");

        IPage<Object> page = pageParamsVO.getPage();
        long current = page.getCurrent();
        long size = page.getSize();

        Long orderCount = this.baseMapper.getOrderCount(entityWrapper);
        if (Long.valueOf("0").equals(orderCount)) {
            return PageVO.toPageVo(Collections.emptyList(), orderCount, (int)size, (int)current);
        }

        List<OrderVO2> orderList = this.baseMapper.getOrderList((current - 1) * size, size, entityWrapper);
        for (OrderVO2 orderVO2 : orderList) {
            Integer agencyId = orderVO2.getAgencyId();
            orderVO2.setAgencyName(AgencyEnum.TONGLU.getCode().equals(agencyId) ? "桐庐施强互联网医院" : "海南施强互联网医院");

            orderVO2.setWpName(Objects.isNull(orderVO2.getPwName()) ? orderVO2.getPpName() : orderVO2.getPwName());

            orderVO2.setRefundAt(Objects.isNull(orderVO2.getSriChangedAt()) ? orderVO2.getEpoRefundAt() : orderVO2.getSriChangedAt());

            orderVO2.setOldData(getOldDataFromOrderVo2(orderVO2));
            if (orderVO2.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
                orderVO2.setNoAfterSales(true);
            }
            orderVO2.setOrderSubStatusCode(orderVO2.getOrderStatus());
            if (OrderConstant.return_status_returning.equals(orderVO2.getReturned())) {
                orderVO2.setOrderStatus(OrderConstant.order_status_returning);
            } else if (OrderConstant.return_status_returned.equals(orderVO2.getReturned())) {
                orderVO2.setOrderStatus(OrderConstant.order_status_returned);
            }
            if (Objects.isNull(orderVO2.getInvoiceStatus()) && Objects.nonNull(orderVO2.getInvoiceRefundStatus())) {
                orderVO2.setInvoiceStatus(-orderVO2.getInvoiceRefundStatus());
            }
        }
        this.setReason(orderList);
        return PageVO.toPageVo(orderList, orderCount, (int)size, (int)current);
    }

    private void setReason(List<OrderVO2> orderList) {
       orderList.stream().forEach(o -> {
           String orderSn = o.getOrderSn();
           if(RedisUtil.hashOps().hexist(ORDER_AUDIT_CONTROL_KEY,orderSn)){
              o.setReason(RedisUtil.hashOps().hget(ORDER_AUDIT_CONTROL_KEY,orderSn));
           }
       });
    }

    public PageVO<OrderVO2> queryMedicinePage2(PageParamsVO pageParamsVO, OrderVO orderVO) {
        QueryWrapper<OrderVO> entityWrapper = this.buildMedicineEntityWrapper(pageParamsVO, orderVO);
        entityWrapper.inSql("t.recom_type", "1, 2");

        IPage<Object> page = pageParamsVO.getPage();
        long current = page.getCurrent();
        long size = page.getSize();

        Long orderCount = this.baseMapper.getMedicineOrderCount(entityWrapper);
        if (Long.valueOf("0").equals(orderCount)) {
            return PageVO.toPageVo(Collections.emptyList(), orderCount, (int)size, (int)current);
        }

        List<OrderVO2> orderList = this.baseMapper.getMedicineOrderList((current - 1) * size, size, entityWrapper);
        for (OrderVO2 orderVO2 : orderList) {
            Integer agencyId = orderVO2.getAgencyId();
            orderVO2.setAgencyName(AgencyEnum.TONGLU.getCode().equals(agencyId) ? "桐庐施强互联网医院" : "海南施强互联网医院");

            orderVO2.setWpName(Objects.isNull(orderVO2.getPwName()) ? orderVO2.getPpName() : orderVO2.getPwName());

            orderVO2.setRefundAt(Objects.isNull(orderVO2.getSriChangedAt()) ? orderVO2.getEpoRefundAt() : orderVO2.getSriChangedAt());

            orderVO2.setOldData(getOldDataFromOrderVo2(orderVO2));
            if (orderVO2.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
                orderVO2.setNoAfterSales(true);
            }
            if (OrderConstant.return_status_returning.equals(orderVO2.getReturned())) {
                orderVO2.setOrderStatus(OrderConstant.order_status_returning);
            } else if (OrderConstant.return_status_returned.equals(orderVO2.getReturned())) {
                orderVO2.setOrderStatus(OrderConstant.order_status_returned);
            }
            if (Objects.isNull(orderVO2.getInvoiceStatus()) && Objects.nonNull(orderVO2.getInvoiceRefundStatus())) {
                orderVO2.setInvoiceStatus(-orderVO2.getInvoiceRefundStatus());
            }
        }

        return PageVO.toPageVo(orderList, orderCount, (int)size, (int)current);
    }

    private String getOldDataFromOrderVo2(OrderVO2 orderVO2) {
        Integer returned = orderVO2.getReturned();
        if (!Integer.valueOf(1).equals(returned)) {
            return "F";
        }

        Date changedAt = orderVO2.getChangedAt();
        if (Objects.isNull(changedAt)) {
            return "F";
        }
        String dateStr = DateUtils.parseDateToString(changedAt, DATE_FORMAT);

        if (dateStr.compareTo("2021-09-14") > 0) {
            return "F";
        } else {
            return "T";
        }

    }

    @Override
    public PageVO<OrderVO> queryCommodityPage(PageParamsVO pageParamsVO, OrderVO orderVO) {
        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, orderVO);
        entityWrapper.eq("t.recom_type", 3);
        Page<OrderVO> page = this.baseMapper.getCommodityPage(pageParamsVO.getPage(), entityWrapper);
        for (OrderVO record : page.getRecords()) {
            if (record.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
                record.setNoAfterSales(true);
            }
            if (record.getReturned() == OrderConstant.return_status_returning){
                record.setOrderStatus(OrderConstant.order_status_returning);
            }else if(record.getReturned() == OrderConstant.return_status_returned){
                record.setOrderStatus(OrderConstant.order_status_returned);
            }
        }
        return PageVO.toPageVo(page);
    }

    @Override
    public PageVO<OrderVO2> queryCommodityPage2(PageParamsVO pageParamsVO, OrderVO orderVO) {
        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, orderVO);
        entityWrapper.eq("t.recom_type", 3);
        Page<OrderVO2> page = this.baseMapper.getCommodityPage2(pageParamsVO.getPage(), entityWrapper);
        for (OrderVO2 orderVO2 : page.getRecords()) {
            Integer agencyId = orderVO2.getAgencyId();
            orderVO2.setAgencyName(AgencyEnum.TONGLU.getCode().equals(agencyId) ? "桐庐施强互联网医院" : "海南施强互联网医院");

            orderVO2.setWpName(Objects.isNull(orderVO2.getPwName()) ? orderVO2.getPpName() : orderVO2.getPwName());

            orderVO2.setRefundAt(Objects.isNull(orderVO2.getSriChangedAt()) ? orderVO2.getEpoRefundAt() : orderVO2.getSriChangedAt());

            orderVO2.setOldData(getOldDataFromOrderVo2(orderVO2));
            if (orderVO2.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
                orderVO2.setNoAfterSales(true);
            }
            if (orderVO2.getReturned() == OrderConstant.return_status_returning){
                orderVO2.setOrderStatus(OrderConstant.order_status_returning);
            }else if(orderVO2.getReturned() == OrderConstant.return_status_returned){
                orderVO2.setOrderStatus(OrderConstant.order_status_returned);
            }
            if (Objects.isNull(orderVO2.getInvoiceStatus()) && Objects.nonNull(orderVO2.getInvoiceRefundStatus())) {
                orderVO2.setInvoiceStatus(-orderVO2.getInvoiceRefundStatus());
            }
        }
        setReason(page.getRecords());
        return PageVO.toPageVo(page);
    }

    @Override
    public List<StatisticalVO> getStatisticalVO(PageParamsVO pageParamsVO, OrderVO orderVO) {
        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, orderVO);
        return this.baseMapper.getStatistical(entityWrapper);
    }
    private void buildTimeWrapper( QueryWrapper<OrderVO> entityWrapper , OrderVO orderVO) {
        String createdAtFrom = orderVO.getCreatedAtFrom();
        entityWrapper.ge(StringUtils.isNotBlank(createdAtFrom), "DATE_FORMAT(t.created_at, '%Y-%m-%d')", createdAtFrom);
        String createdAtTo = orderVO.getCreatedAtTo();
        entityWrapper.le(StringUtils.isNotBlank(createdAtTo ), "DATE_FORMAT(t.created_at, '%Y-%m-%d')", createdAtTo);
        String payTimeFrom = orderVO.getPayTimeFrom();
        entityWrapper.ge(StringUtils.isNotBlank(payTimeFrom), "DATE_FORMAT(epi.pay_time, '%Y-%m-%d')", payTimeFrom);
        String payTimeTo = orderVO.getPayTimeTo();
        entityWrapper.le(StringUtils.isNotBlank(payTimeTo), "DATE_FORMAT(epi.pay_time, '%Y-%m-%d')", payTimeTo);
        String sendTimeFrom = orderVO.getSendTimeFrom();
        entityWrapper.ge(StringUtils.isNotBlank(sendTimeFrom), "DATE_FORMAT(t.send_time, '%Y-%m-%d')", sendTimeFrom);
        String sendTimeTo = orderVO.getSendTimeTo();
        entityWrapper.le(StringUtils.isNotBlank(sendTimeTo), "DATE_FORMAT(t.send_time, '%Y-%m-%d')", sendTimeTo);
        String refundAtFrom = orderVO.getRefundAtFrom();
        entityWrapper.ge(StringUtils.isNotBlank(refundAtFrom), "DATE_FORMAT(epo.refund_at, '%Y-%m-%d')", refundAtFrom);
        String refundAtTo = orderVO.getRefundAtTo();
        entityWrapper.le(StringUtils.isNotBlank(refundAtTo ), "DATE_FORMAT(epo.refund_at, '%Y-%m-%d')", refundAtTo);
        String receiver = orderVO.getReceiver();
        entityWrapper.like(StringUtils.isNotBlank(receiver), "eu.receiver", receiver);
        Integer payStatus = orderVO.getPayStatus();
        entityWrapper.eq(payStatus != null, "t.pay_status", payStatus);
    }

    private QueryWrapper<OrderVO> buildEntityWrapper(PageParamsVO pageParamsVO, OrderVO orderVO) {
        QueryWrapper<OrderVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        String orderSn = orderVO.getOrderSn();
        entityWrapper.like(StringUtils.isNotBlank(orderSn), "t.order_sn", orderSn);
        String channelTradeSn = orderVO.getChannelTradeSn();
        entityWrapper.eq(StringUtils.isNotBlank(channelTradeSn), "epi.channel_trade_sn", channelTradeSn);
        Integer channelType = orderVO.getChannelType();
        entityWrapper.eq(channelType != null, "epi.channel_type", channelType);
        String phone = orderVO.getPhone();
        entityWrapper.eq(StringUtils.isNotBlank(phone), "u.phone", phone);
        Long userId = orderVO.getUserId();
        entityWrapper.eq(userId != null, "t.user_id", userId);
        Integer orderStatus = orderVO.getOrderStatus();
        entityWrapper.eq(orderStatus != null && orderStatus < OrderConstant.order_status_returning, "t.order_status", orderStatus);
        entityWrapper.and(orderStatus != null && orderStatus < OrderConstant.order_status_returning,
                ew ->
                        ew.isNull("t.returned")
                                .or()
                                .eq("t.returned", 0)
        );
        entityWrapper.eq(orderStatus != null && orderStatus == OrderConstant.order_status_returning, "t.returned", OrderConstant.return_status_returning);
        entityWrapper.eq(orderStatus != null && orderStatus == OrderConstant.order_status_returned, "t.returned", OrderConstant.return_status_returned);
        String doctorName = orderVO.getDoctorName();
        entityWrapper.like(StringUtils.isNotBlank(doctorName), "d.name", doctorName);
        String doctorId = orderVO.getDocId();
        entityWrapper.eq(StringUtils.isNotBlank(doctorId), "d.id", doctorId);
        String userName = orderVO.getUserName();
        entityWrapper.like(StringUtils.isNotBlank(userName), "u.name", userName);
        Integer recomType = orderVO.getRecomType();
        Long recomId = orderVO.getRecomId();
        entityWrapper.eq(recomId != null, "t.recom_id", recomId);
        if (recomType != null) {
            if (recomType == 2) {
                entityWrapper.eq("t.recom_type", recomType);
            } else {
                entityWrapper.and(t -> t.eq("t.recom_type", recomType).or().isNull("t.recom_type"));
            }
        }
        Integer agencyId = orderVO.getAgencyId();
        if (agencyId != null) {
            //海南互联网医院
            if (AgencyContant.HAINAN_AGENCY.equals(agencyId)) {
                entityWrapper.eq("c.agency_id", agencyId);
            } else if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
                entityWrapper.eq("c.agency_id", agencyId);
            }
        }

        //开票状态
        if (orderVO.getInvoiceStatus() != null) {
            if (orderVO.getInvoiceStatus()>0) {
                entityWrapper.eq("t.invoice_status", orderVO.getInvoiceStatus());
                entityWrapper.isNull("t.invoice_refund_status");
            }else {
                entityWrapper.eq("t.invoice_refund_status", -orderVO.getInvoiceStatus());
            }
        }
        if (orderVO.getInvoiceRefundStatus() != null) {
            entityWrapper.eq("t.invoice_refund_status", orderVO.getInvoiceRefundStatus());
        }

        Long wpId = orderVO.getWpId();
        Integer wpType = orderVO.getWpType();
        if(wpType !=null && wpId !=null){
            if(wpType == WarehousePharmacyConstants.WAREHOUSE_TYPE){
                entityWrapper.eq("t.warehouse_id", wpId);
            }else if (wpType == WarehousePharmacyConstants.PHARMACY_TYPE){
                entityWrapper.eq("t.pharmacy_id", wpId);
            }
        }
        buildTimeWrapper(entityWrapper , orderVO);
        return entityWrapper;
    }

    private QueryWrapper<OrderVO> buildMedicineEntityWrapper(PageParamsVO pageParamsVO, OrderVO orderVO) {
        QueryWrapper<OrderVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        Long recomId = orderVO.getRecomId();
        entityWrapper.eq(recomId != null, "eoi.recom_id", recomId);
        return entityWrapper;
    }


    @Override
    public OrderVO getCommodityDetails(Long orderId) {
        OrderVO orderVO = this.baseMapper.getById(orderId);
        if (StringUtils.isNotBlank(orderVO.getInvoiceTitle())){
            orderVO.setInvoiceContent("商品");
        }
        if (orderVO.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
            orderVO.setNoAfterSales(true);
        }
        if (orderVO.getReturned() == OrderConstant.return_status_returning){
            orderVO.setOrderStatus(OrderConstant.order_status_returning);
        }else if(orderVO.getReturned() == OrderConstant.return_status_returned){
            orderVO.setOrderStatus(OrderConstant.order_status_returned);
        }
        OrderUserVO orderUserVO = this.orderUserMapper.getOrderIdAndType(orderId, OrderUser.ORDER_TYPE_SHOPPING);
        orderVO.setOrderUser(orderUserVO);
        if (orderVO.getRecomType() .equals(Order.RECOM_TYPE_CHINESE)) {
            MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(orderVO.getRecomId());
            List<MedicineDetail> medicineDetails = medicationRecomService.getMedicineDetails(detailVO);
            orderVO.setMedicineDetails(medicineDetails);
        }else {
            List<OrderItemVO> orderItemVO = this.orderItemMapper.getByOrderId(orderId);
            if (orderVO.getRecomType() .equals(Order.RECOM_TYPE_PRODUCT)){
                HealthPrescriptionVO detailVO = this.recomAuditLogMapper.getHealthDetail(orderItemVO.get(0).getRecomId());
                 orderVO.setSerialNumber(detailVO.getSerialNumber());
            }
            if(!CollectionUtils.isEmpty(orderItemVO)){
                //获取处方id集合
                List<Long> recomIds = orderItemVO.stream().map(OrderItemVO::getRecomId).collect(Collectors.toList());
                //根据处方id批量查询处方编号
                List<OrderItemVO> recomNumbers=orderItemMapper.getRecomIds(recomIds);
                Map<Long, String> collect = recomNumbers.stream().collect(Collectors.toMap(OrderItemVO::getProductId, OrderItemVO::getRecomNumber));
                //设置处方编码
                orderItemVO.forEach(e->e.setRecomNumber(collect.get(e.getRecomId())));
            }
            orderVO.setOrderItems(orderItemVO);
        }
        //获取订单表数据
        PostSaleVO postSaleVO   = postSaleOrderMapper.getByorderSn(orderVO.getOrderSn());
        if (postSaleVO != null && postSaleVO.getShouldRefund() != null) postSaleVO.setShouldRefund(BigDecimalUtil.F2Y(postSaleVO.getShouldRefund()));
        if (postSaleVO != null && postSaleVO.getShouldRefundFreight() != null) postSaleVO.setShouldRefundFreight(BigDecimalUtil.F2Y(postSaleVO.getShouldRefundFreight()));
        orderVO.setPostSale(postSaleVO);
        // 订单日志
        Boolean read_on = dataMoveConfigProperties.getRead_on();
        if(read_on){
            fillLogsByMongo(orderId,orderVO);
        }else {
            fillLogsByMysql(orderId, orderVO);
        }
        return orderVO;
    }

    @Override
    public OrderVO getOrderDetails(Long orderId) {
        OrderVO orderVO = this.baseMapper.getById(orderId);
        if (StringUtils.isNotBlank(orderVO.getInvoiceTitle())){
            orderVO.setInvoiceContent("药品");
        }
        if (orderVO.getRecomType() == null) {
            orderVO.setRecomType(1);
        }
        if (orderVO.getCreatedAt().before(DateUtils.parseStrToDateTime("2021-06-01"))){
            orderVO.setNoAfterSales(true);
        }
        if (orderVO.getReturned() == OrderConstant.return_status_returning){
            orderVO.setOrderStatus(OrderConstant.order_status_returning);
        }else if(orderVO.getReturned() == OrderConstant.return_status_returned){
            orderVO.setOrderStatus(OrderConstant.order_status_returned);
        }
        OrderUserVO orderUserVO = this.orderUserMapper.getOrderIdAndType(orderId, OrderUser.ORDER_TYPE_SHOPPING);
        orderVO.setOrderUser(orderUserVO);

        Integer recomType = orderVO.getRecomType();
        if (recomType == 1) {
            List<OrderItemVO> orderItemVO = this.orderItemMapper.getByOrderId(orderId);
            orderVO.setOrderItems(orderItemVO);
            //西医处方笺
            List<PrescriptionVO> prescriptionVOS = this.baseMapper.getRecomIdAndSerial(orderId);
            orderVO.setPrescriptionVOS(prescriptionVOS);
        } else {
            MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(orderVO.getRecomId());
            List<MedicineDetail> medicineDetails = medicationRecomService.getMedicineDetailsOld(detailVO);
            orderVO.setMedicineDetails(medicineDetails);
            orderVO.setDosageType("颗粒剂");
            StringBuilder sb = medicationRecomService.getUsageStr(detailVO);
            orderVO.setUsage(sb.toString());
            //中医处方笺
            MedicationRecom medicationRecom = medicationRecomMapper.selectById(orderVO.getRecomId());
            List<PrescriptionVO> prescriptionVOS = new ArrayList<>();
            PrescriptionVO prescriptionVO = new PrescriptionVO();
            prescriptionVO.setPrescriptionSerialNumber(medicationRecom.getSerialNumber());
            prescriptionVO.setRecomId(medicationRecom.getId());
            prescriptionVOS.add(prescriptionVO);
            orderVO.setPrescriptionVOS(prescriptionVOS);
        }
        //获取订单表数据
        PostSaleVO postSaleVO   = postSaleOrderMapper.getByorderSn(orderVO.getOrderSn());
        if (postSaleVO != null && postSaleVO.getShouldRefund() != null) postSaleVO.setShouldRefund(BigDecimalUtil.F2Y(postSaleVO.getShouldRefund()));
        if (postSaleVO != null && postSaleVO.getShouldRefundFreight() != null) postSaleVO.setShouldRefundFreight(BigDecimalUtil.F2Y(postSaleVO.getShouldRefundFreight()));
        orderVO.setPostSale(postSaleVO);
        // 订单日志
        Boolean read_on = dataMoveConfigProperties.getRead_on();
        if(read_on){
            fillLogsByMongo(orderId,orderVO);
        }else {
            fillLogsByMysql(orderId, orderVO);
        }

        //获取医保支付明细：医保支付时才返回
        if (PayTypeEnum.isMedicalInsurance(orderVO.getPayType())) {
            orderVO.setPaymentHisPayDetail(order2CmsRemoteApi.getPaymentHisPayDetail(orderVO.getOrderSn()).getData());
        }
        return orderVO;
    }

    private void fillLogsByMongo(Long orderId, OrderVO orderVO) {
        List<OrderLogEntity> orderLogEntities = this.orderLogMongoRepository.findByOrderId(orderId);
        List<OrderLogVO> logs = orderLogEntities.stream().map(e -> {
            OrderLogVO orderLogVO = new OrderLogVO();
            BeanUtils.copyProperties(e, orderLogVO);
            return orderLogVO;
        }).collect(Collectors.toList());
        orderVO.setLogs(logs);
    }

    private void fillLogsByMysql(Long orderId, OrderVO orderVO) {
        List<OrderLogVO> logs = this.orderLogMapper.getByOrderId(orderId);
        orderVO.setLogs(logs);
    }

    @Override
    public List<OrderVO> getByPatientId(Long pateintId) {
        return this.baseMapper.getByPatientId(pateintId);
    }

    /**
     * 导出商品订单
     * @param pageParamsVO
     * @param order
     * @param request
     * @param response
     * @throws IOException
     * @throws BusinessException
     */
    @Override
    public void exportCommodityData(PageParamsVO pageParamsVO, OrderVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品订单列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        order.setRecomType(3);
        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, order);
        List<CommodityExcelVO> excelOrderList = this.baseMapper.getExcelCommodityData(entityWrapper);
        //没有数据不导出
        if(CollectionUtils.isEmpty(excelOrderList)){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        excelOrderList.forEach(o->o.setInvoiceStatusStr(INVOICE_STATUS[o.getInvoiceStatus()==null ? 0:o.getInvoiceStatus()]));
        for (CommodityExcelVO record : excelOrderList) {
            if (record.getReturned() == OrderConstant.return_status_returning){
                record.setOrderStatus(OrderConstant.order_status_returning);
            }else if(record.getReturned() == OrderConstant.return_status_returned){
                record.setOrderStatus(OrderConstant.order_status_returned);
            }
        }
        excelOrderList.stream().forEach(e->{
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
            e.setPayStatusStr(PAY_STATUS_STR[e.getPayStatus()]);
        });
        EasyExcel.write(response.getOutputStream(), CommodityExcelVO.class).sheet("商品订单列表").doWrite(excelOrderList);
    }


    @Override
    public void exportOrderData(PageParamsVO pageParamsVO, OrderVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("订单列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        QueryWrapper<OrderVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, order);
        entityWrapper.lt("t.recom_type",3);
        List<Long> orderSns = order.getIds();
        entityWrapper.in(!org.springframework.util.CollectionUtils.isEmpty(orderSns),"t.id",orderSns);
        List<OrderExcelVO> excelOrderList = this.baseMapper.getExcelOrderData(entityWrapper);
        //没有数据不导出
        if(CollectionUtils.isEmpty(excelOrderList)){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        excelOrderList.forEach(o->o.setInvoiceStatusStr(INVOICE_STATUS[o.getInvoiceStatus()==null ? 0:o.getInvoiceStatus()]));
        for (OrderExcelVO record : excelOrderList) {
            if (record.getReturned() == OrderConstant.return_status_returning){
                record.setOrderStatus(OrderConstant.order_status_returning);
            }else if(record.getReturned() == OrderConstant.return_status_returned){
                record.setOrderStatus(OrderConstant.order_status_returned);
            }
            if(record.getRecomId() != null && record.getRecomId() == 0){
                record.setRecomId(null);
            }
        }
        excelOrderList.stream().forEach(e->{
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
            e.setPayStatusStr(PAY_STATUS_STR[e.getPayStatus()]);
            e.setRecomTypeStr(RECOM_TYPE_STR[e.getRecomType()]);
        });
        EasyExcel.write(response.getOutputStream(), OrderExcelVO.class).sheet("订单列表").doWrite(excelOrderList);
    }

    @Override
    public List<WarehouseAndPharmacyVO> getWarehouseAndPharmacy() {
        List<WarehouseAndPharmacyVO> warehouseAndPharmacyList = new ArrayList<>();
        
        //获取所有的内部药房
        List<WarehouseSelectVO> warehouseList = warehouseMapper.getSelectList();
        warehouseList.stream().filter(w->w.getStatus() == 0).forEach(p->{
            WarehouseAndPharmacyVO warehouseAndPharmacyVO = new WarehouseAndPharmacyVO();
            warehouseAndPharmacyVO.setWpId(p.getId());
            warehouseAndPharmacyVO.setWpType(WarehousePharmacyConstants.WAREHOUSE_TYPE);
            warehouseAndPharmacyVO.setWpName(p.getName());
            warehouseAndPharmacyList.add(warehouseAndPharmacyVO);
        });
        
        //获取所有的三方药店
        List<PharmacyVO> pharmacyList = pharmacyMapper.getAllPharmacy(0);
        pharmacyList.forEach(p->{
            WarehouseAndPharmacyVO warehouseAndPharmacyVO = new WarehouseAndPharmacyVO();
            warehouseAndPharmacyVO.setWpId(p.getId());
            warehouseAndPharmacyVO.setWpType(WarehousePharmacyConstants.PHARMACY_TYPE);
            warehouseAndPharmacyVO.setWpName(p.getName());
            warehouseAndPharmacyList.add(warehouseAndPharmacyVO);
        });
        return warehouseAndPharmacyList;
    }

    @Override
    public List<ChineseMedicineDeliveryVO> importChineseMedicineDelivery(MultipartFile file) throws BusinessException {
        try {
            return EasyExcel.read(file.getInputStream()).head(ChineseMedicineDeliveryVO.class).sheet().doReadSync();
        } catch (Exception e) {
            log.error("importChineseMedicineDelivery exception, msg={}", e.getMessage(), e);
            throw new BusinessException("请按模板填写");
        }
    }

    //临时修复bug，改动比较粗糙，queryMedicinePage2方法内容大部分为复制粘贴，后续需要优化
    //可能会有重复数据，后期需要优化
    @Override
    public PageVO<OrderVO2> queryMedicinePage(Long recomId) throws BusinessException {
        Ensure.that(recomId).isNotNull().orThrowBusinessException("参数错误");
        MedicationRecom medicationRecom = medicationRecomMapper.selectById(recomId);
        if (medicationRecom == null) {
            throw new BusinessException("处方id有误");
        } else {
            PageParamsVO pageParamsVO = new PageParamsVO();
            pageParamsVO.setPageNo(1);
            pageParamsVO.setPageSize(20);
            pageParamsVO.setOrderByField("id");
            pageParamsVO.setOrderBy("desc");
            OrderVO order = new OrderVO();
            order.setRecomId(recomId);
            if (Objects.equals(medicationRecom.getRecomType(), RecomConstants.MEDICINE)) {
                return this.queryMedicinePage2(pageParamsVO, order);
            } else if (Objects.equals(medicationRecom.getRecomType(), RecomConstants.CHINESE_MEDICINE)) {
                return this.queryPage2(pageParamsVO, order);
            } else {
                throw new BusinessException("处方类型错误");
            }
        }
    }

    /**
     * 根据处方 id 查询商城的订单信息
     *
     * @param recomId 处方 id
     * @return 订单信息
     * @author liuqiuyi
     * @date 2022/9/3 16:42
     */
    @Override
    public List<OrderVO2> queryMallOrderByRecomId(Long recomId) {
        if (Objects.isNull(recomId)) {
            return Lists.newArrayList();
        }
        // 1.根据处方 id 获取处方信息
        MedicationRecom medicationRecom = medicationRecomMapper.selectById(recomId);
        // 如果是中药处方,并且为已购买,并且订单信息查询不到的情况下,才进行兼容
        boolean needQueryMallOrderFlag = Objects.nonNull(medicationRecom) &&
                Objects.equals(2, medicationRecom.getRecomType()) &&
                RECOMMEND_STATUS.contains(medicationRecom.getStatus());
        if (!needQueryMallOrderFlag) {
            return Lists.newArrayList();
        }
        // 2.调用商城的接口获取处方关联的订单
        List<OrderInfoDTO> orderInfoDTOList = mallProductServicePlus.getOrderByPrescriptionId(medicationRecom.getId(), 2);
        List<OrderVO2> orderVOList = Lists.newArrayListWithCapacity(orderInfoDTOList.size());
        orderInfoDTOList.forEach(orderInfoDTO -> {
            OrderVO2 orderVo = new OrderVO2();
            orderVo.setId(orderInfoDTO.getOrderId());
            orderVo.setOrderSn(orderInfoDTO.getOrderSn());
            orderVo.setUserId(orderInfoDTO.getUcUserId());
            orderVo.setReceiver(orderInfoDTO.getReceiverName());
            orderVo.setTotalAmount(orderInfoDTO.getTotalAmount().intValue());
            orderVo.setFreight(orderInfoDTO.getFreight().intValue());
            orderVo.setRealPay(orderInfoDTO.getRealPay().intValue());
            orderVo.setOrderStatus(orderInfoDTO.getOrderStatusCode());
            CmsPageOrderStatusEnum cmsPageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderInfoDTO.getOrderSubStatusCode());
            if (Objects.nonNull(cmsPageOrderStatusEnum)) {
                orderVo.setOrderSubStatusCode(cmsPageOrderStatusEnum.getCode());
                orderVo.setOrderSubStatusCodeName(cmsPageOrderStatusEnum.getName());
            }
            orderVo.setCreatedAt(orderInfoDTO.getCreatedAt());
            orderVOList.add(orderVo);
        });
        return orderVOList;
    }
}
