package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.OrderConstant;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.enums.PostsaleStatusEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.Order;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.OrderDrugMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.OrderDrugService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/10/15
 * @Description:
 */
@Service
@Slf4j
public class OrderDrugServiceImpl extends ServiceImpl<OrderDrugMapper, OrderDrugVO>  implements OrderDrugService{
    private final String[] ORDER_STATUS_STR = new String[]{"","待付款","待审核","订单审核完成","库房分配完成","药店已确认订单","订单已发货","订单已签收","已取消","退货中","已退货"};
    private final String[] SALES_STATUS_STR = new String[]{ "待收货未退款","已收货待退款","已结束","已取消","待收货已退款", "需报损"};
    private final String[] AGENCY_NAME = new String[]{ "","海南施强互联网医院","桐庐施强互联网医院"};
    private final String[] CHANNEL_TYPE_STR = new String[]{"", "微信", "宁波银行", "支付宝", "支付宝"};

    @Autowired
    private IDictService iDictService;

    @Override
    public PageVO<OrderDrugVO> queryPage(PageParamsVO pageParamsVO, OrderDrugVO orderDrug) throws BusinessException {

        QueryWrapper<OrderDrugVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderDrug);
        pageParamsVO.setOrderByField("id");
        pageParamsVO.setOrderBy("DESC");
        Page<OrderDrugVO> page = baseMapper.selectDrugPage(pageParamsVO.getPage(), orderVOQueryWrapper);
        page.getRecords().stream().forEach(e->{
            e.setProductName((e.getSkuName() !=null)?e.getSkuName():e.getDmrdName());
            e.setProductUnitPrice(new BigDecimal(e.getProductUnitPrice()).divide(new BigDecimal(100)).toString());
            e.setProductPrice(new BigDecimal(e.getProductUnitPrice()).multiply(new BigDecimal(e.getProcuctQuantity())).toString());
            e.setTotalCost(new BigDecimal(e.getCostUnitPrice()).multiply(new BigDecimal(e.getProcuctQuantity())).toString());
            e.setRealPay(e.getProductPrice());
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            if (e.getReturned() == OrderConstant.return_status_returning){
                e.setOrderStatus(OrderConstant.order_status_returning);
            }else if(e.getReturned() == OrderConstant.return_status_returned){
                e.setOrderStatus(OrderConstant.order_status_returned);
            }
            e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
            if (e.getChannelType()!=null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
        });
        //10毫克转为克
        handleChineseGram(page.getRecords());
        return  PageVO.toPageVo(page);
    }

    @Override
    public PageVO<ReturnOrderDrugVO> queryReturnPage(PageParamsVO pageParamsVO, OrderDrugVO orderDrug) throws BusinessException {

        QueryWrapper<OrderDrugVO> orderVOQueryWrapper = buildPostsaleWrapper(pageParamsVO, orderDrug);
        buildTimeWrapper(orderVOQueryWrapper, orderDrug);
        pageParamsVO.setOrderByField("id");
        pageParamsVO.setOrderBy("DESC");
        Page<ReturnOrderDrugVO> page = baseMapper.selectReturnDrugPage(pageParamsVO.getPage(), orderVOQueryWrapper);
        page.getRecords().stream().forEach(e->{
            e.setReturnTotPrice(new BigDecimal(e.getReturnPrice()).divide(new BigDecimal(100)).toString());
            e.setShouldRefund(e.getShouldRefund()!=null?BigDecimalUtil.F2Y(e.getShouldRefund()):null);
            if (e.getRecomType().equals(Order.RECOM_TYPE_CHINESE)){
                e.setReturnPrice(e.getReturnPrice());
            }else {
                e.setReturnPrice(new BigDecimal(e.getSalePrice()).divide(new BigDecimal(100)).toString());
            }
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            e.setSalesStatusStr(SALES_STATUS_STR[e.getSalesStatus()]);
            if (e.getReturnedAt() !=null){
                e.setReturnedAt( e.getReturnedAt().substring(0, e.getReturnedAt().indexOf(".")));
            }
            if (e.getRefundAt() !=null){
                e.setRefundAt( e.getRefundAt().substring(0, e.getRefundAt().indexOf(".")));
            }
            if (e.getChannelType()!= null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
        });
        //10毫克转为克
        handleChineseGramReturn(page.getRecords());
        return  PageVO.toPageVo(page);
    }
    private void handleChineseGramReturn(List<ReturnOrderDrugVO> orderDrugList){
        if(CollectionUtils.isNotEmpty(orderDrugList)){
            orderDrugList.stream().forEach(o->{
                Integer recomType = o.getRecomType();
                if(OtherContants.RECOM_TYPE_CH.equals(recomType)) {
                    o.setRecomTypeStr(OtherContants.RECOM_TYPE_CH_STR);
                    o.setReturnPrice(new BigDecimal(o.getReturnPrice()).divide(new BigDecimal(100)).toString());
                    o.setReturnQuantity(new BigDecimal(o.getReturnQuantity()).divide(new BigDecimal(100)).toString());
                }
            });
        }
    }
    @Override
    public void export(PageParamsVO pageParamsVO, OrderDrugVO orderDrug, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {

        QueryWrapper<OrderDrugVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderDrug);
        List<OrderDrugVO> orderDrugList= baseMapper.selectAllDrug(orderVOQueryWrapper);
        orderDrugList.stream().forEach(e->{
            e.setProductName((e.getSkuName() !=null)?e.getSkuName():e.getDmrdName());
            if (e.getProductUnitPrice() != null){
                e.setProductUnitPrice(new BigDecimal(e.getProductUnitPrice()).divide(new BigDecimal(100)).toString());
                e.setProductPrice(new BigDecimal(e.getProductUnitPrice()).multiply(new BigDecimal(e.getProcuctQuantity())).toString());
            }
            if (e.getCostUnitPrice() !=  null && e.getProcuctQuantity() != null){
                e.setTotalCost(new BigDecimal(e.getCostUnitPrice()).multiply(new BigDecimal(e.getProcuctQuantity())).toString());
            }
            e.setRealPay(e.getProductPrice());
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            if (e.getReturned() == OrderConstant.return_status_returning){
                e.setOrderStatus(OrderConstant.order_status_returning);
            }else if(e.getReturned() == OrderConstant.return_status_returned){
                e.setOrderStatus(OrderConstant.order_status_returned);
            }
            e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
        });
        //10毫克转为克，价格计算
        handleChineseGram(orderDrugList);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("药品明细-购买明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), OrderDrugVO.class).sheet("药品明细-购买明细").doWrite(orderDrugList);
    }

    @Override
    public PageVO<FeightIncomeVO> queryFreightIncome(PageParamsVO pageParamsVO, FeightParamVO feightIncome) throws BusinessException {
        QueryWrapper<FeightParamVO> entityWrapper = buildFeightWrapper(pageParamsVO, feightIncome);
        Integer agencyId = feightIncome.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("eo.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("eo.agency_id",agencyId);
            }
        }
        pageParamsVO.setOrderByField("id");
        pageParamsVO.setOrderBy("DESC");
        Page<FeightIncomeVO> page = baseMapper.selectFeightIncome(pageParamsVO.getPage(), entityWrapper);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_PHARACY_DRUGSTORE);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        page.getRecords().stream().forEach(e->{
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            if (OrderConstant.return_status_returning.equals(e.getReturned())) {
                e.setOrderStatus(OrderConstant.order_status_returning);
            } else if (OrderConstant.return_status_returned.equals(e.getReturned())) {
                e.setOrderStatus(OrderConstant.order_status_returned);
            }
            e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(e.getWpId()));
            if (!org.springframework.util.CollectionUtils.isEmpty(dictVOs)) {
                e.setWpName(dictVOs.get(0).getValue());
            }
        });
        return  PageVO.toPageVo(page);
    }

    /**
     * 售后单号；精确搜索
     * 订单号：精确搜索
     * SKU名称：模糊搜索
     * 流水号：精确搜索，仅数字
     * 归属互联网医院：下拉单选，海南互联网医院、桐庐互联网医院
     * 所属药房/药店：下拉单选：海南药房、桐庐药房、振康药店、英特药店、天江药店
     * 创建时间：时间筛选，最多时间跨度1年
     * 支付时间：时间筛选，最多时间跨度1年
     * 默认显示支付时间为1月的订单
     * 点击搜索时，至少有1项筛选内容才可，否则报错：至少有1项筛选
     * @param pageParamsVO
     * @return
     */
    private QueryWrapper<FeightParamVO> buildFeightWrapper(PageParamsVO pageParamsVO, FeightParamVO feightVo ) throws BusinessException {
        QueryWrapper<FeightParamVO> entityWrapper = pageParamsVO.getEntityWrapper("eo");
        entityWrapper.gt("eo.freight",0);
        entityWrapper.eq(StringUtils.isNotBlank(feightVo.getOrderSn()), "eo.order_sn", feightVo.getOrderSn());
        entityWrapper.eq(StringUtils.isNotBlank(feightVo.getSalesSn()), "eo.sales_sn", feightVo.getSalesSn());
        entityWrapper.eq(StringUtils.isNotBlank(feightVo.getPaySerialNumber()), "spi.channel_trade_sn", feightVo.getPaySerialNumber());
        Integer channelType = feightVo.getChannelType();
        if (  channelType !=null ){
            entityWrapper.eq("spi.channel_type", channelType);
        }
        String createdAtFrom = feightVo.getCreatedAtFrom();
        String createdAtTo = feightVo.getCreatedAtTo();
        if (  createdAtFrom !=null && !createdAtTo.isEmpty()){
            if(DateUtils.getDateStringDiff(createdAtFrom, createdAtTo, NewPageParamsVO.DAY_TYPE) > 367){
                throw new BusinessException("查询创建时间需要在一年之内");
            }
            entityWrapper.ge(  " eo.created_at ", createdAtFrom);
            entityWrapper.lt(  " eo.created_at", DateUtils.getDayLeter(createdAtTo));
        }
        String payTimeFrom = feightVo.getPayTimeFrom();
        String payTimeTo = feightVo.getPayTimeTo();
        if (  payTimeFrom !=null && !payTimeTo.isEmpty()){
            if(DateUtils.getDateStringDiff(payTimeFrom, payTimeTo, NewPageParamsVO.DAY_TYPE) > 367){
                throw new BusinessException("查询支付时间需要在一年之内");
            }
            entityWrapper.ge(  " spi.pay_time ", payTimeFrom);
            entityWrapper.lt(  " spi.pay_time", DateUtils.getDayLeter(payTimeTo));
        }
        String refundAtFrom = feightVo.getRefundAtFrom();
        String refundAtTo = feightVo.getRefundAtTo();
        if (  refundAtFrom !=null && !refundAtTo.isEmpty()){
            if(DateUtils.getDateStringDiff(refundAtFrom, refundAtTo, NewPageParamsVO.DAY_TYPE) > 367){
                throw new BusinessException("查询退款时间需要在一年之内");
            }
            entityWrapper.ge(  " IFNULL(sri.changed_at,eo.refund_at) ", refundAtFrom);
            entityWrapper.lt(  " IFNULL(sri.changed_at,eo.refund_at)", DateUtils.getDayLeter(refundAtTo));
        }
        Long wpId = feightVo.getWpId();
        Integer wpType = feightVo.getWpType();
        if(wpType !=null && wpId !=null){
            if(wpType == WarehousePharmacyConstants.WAREHOUSE_TYPE){
                entityWrapper.eq("eo.warehouse_id", wpId);
            }else if (wpType == WarehousePharmacyConstants.PHARMACY_TYPE){
                entityWrapper.eq("eo.pharmacy_id", wpId);
            }
        }
        return entityWrapper;
    }

    @Override
    public PageVO<FeightRefundVO> queryFeightRefund(PageParamsVO pageParamsVO, FeightParamVO feightRefund) throws BusinessException {
        QueryWrapper<FeightParamVO> entityWrapper = buildFeightWrapper(pageParamsVO, feightRefund);
        Integer agencyId = feightRefund.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("eod.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("eod.agency_id",agencyId);
            }
        }
        pageParamsVO.setOrderByField("id");
        pageParamsVO.setOrderBy("DESC");
        Page<FeightRefundVO> page = baseMapper.selectFeightRefund(pageParamsVO.getPage(), entityWrapper);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_PHARACY_DRUGSTORE);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        page.getRecords().stream().forEach(e->{
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            e.setSalesStatusStr(SALES_STATUS_STR[e.getSalesStatus()]);
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(e.getWpId()));
            if (!org.springframework.util.CollectionUtils.isEmpty(dictVOs)) {
                e.setWpName(dictVOs.get(0).getValue());
            }
        });
        return  PageVO.toPageVo(page);
    }



    @Override
    public void exportFreightIncome(PageParamsVO pageParamsVO, FeightParamVO feightIncome, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        QueryWrapper<FeightParamVO> orderVOQueryWrapper = buildFeightWrapper(pageParamsVO, feightIncome);
         Integer agencyId = feightIncome.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                orderVOQueryWrapper.eq("eo.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                orderVOQueryWrapper.eq("eo.agency_id",agencyId);
            }
        }
        List<FeightIncomeVO> page = baseMapper.getFeightIncome(orderVOQueryWrapper);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_PHARACY_DRUGSTORE);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        page.stream().forEach(e->{
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            if (OrderConstant.return_status_returning.equals(e.getReturned())) {
                e.setOrderStatus(OrderConstant.order_status_returning);
            } else if (OrderConstant.return_status_returned.equals(e.getReturned())) {
                e.setOrderStatus(OrderConstant.order_status_returned);
            }
            e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(e.getWpId()));
            if (!org.springframework.util.CollectionUtils.isEmpty(dictVOs)) {
                e.setWpName(dictVOs.get(0).getValue());
            }
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("财务管理-运费收入明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), FeightIncomeVO.class).sheet("财务管理-运费收入明细").doWrite(page);
    }

    @Override
    public void exportFeightRefund(PageParamsVO pageParamsVO, FeightParamVO feightRefund, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        QueryWrapper<FeightParamVO> orderVOQueryWrapper = buildFeightWrapper(pageParamsVO, feightRefund);
        Integer agencyId = feightRefund.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                orderVOQueryWrapper.eq("eod.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                orderVOQueryWrapper.eq("eod.agency_id",agencyId);
            }
        }
        List<FeightRefundVO> page = baseMapper.getFeightRefund(orderVOQueryWrapper);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_PHARACY_DRUGSTORE);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        page.stream().forEach(e->{
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            e.setSalesStatusStr(SALES_STATUS_STR[e.getSalesStatus()]);
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(e.getWpId()));
            if (!org.springframework.util.CollectionUtils.isEmpty(dictVOs)) {
                e.setWpName(dictVOs.get(0).getValue());
            }
            if (PostsaleStatusEnum.CANCELLED.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_RECEIVED_HAVE_NOT_REFUND.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_REFUND_HAVE_RECEIVED.code.equals(e.getSalesStatus()) ) {
                e.setFreight(null);
            }
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("财务管理-运费退款明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), FeightRefundVO.class).sheet("财务管理-运费退款明细").doWrite( page);
    }

    @Override
    public void exportReturnData(PageParamsVO pageParamsVO, OrderDrugVO orderDrug, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {

        QueryWrapper<OrderDrugVO> orderVOQueryWrapper = buildPostsaleWrapper(pageParamsVO, orderDrug);
        buildTimeWrapper(orderVOQueryWrapper, orderDrug);
        List<ReturnOrderDrugVO> orderDrugList= baseMapper.selectAllReturnDrug( orderVOQueryWrapper);
        //10毫克转为克，价格计算
        handleChineseGramReturn(orderDrugList);
        orderDrugList.stream().forEach(e->{
            e.setShouldRefund(e.getShouldRefund()!=null? BigDecimalUtil.F2Y(e.getShouldRefund()):null);
            if (e.getRecomType().equals(Order.RECOM_TYPE_CHINESE)){
                e.setReturnPrice(e.getReturnPrice());
            }else {
                e.setReturnTotPrice(new BigDecimal(e.getReturnPrice()).divide(new BigDecimal(100)).toString());
                e.setReturnPrice(new BigDecimal(e.getSalePrice()).divide(new BigDecimal(100)).toString());
            }
            e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
            e.setSalesStatusStr(SALES_STATUS_STR[e.getSalesStatus()]);
            if (e.getReturnedAt() !=null){
                e.setReturnedAt( e.getReturnedAt().substring(0, e.getReturnedAt().indexOf(".")));
            }
            if (e.getRefundAt() !=null){
                e.setRefundAt( e.getRefundAt().substring(0, e.getRefundAt().indexOf(".")));
            }
            if (e.getChannelType() != null){
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
            }
            if (PostsaleStatusEnum.CANCELLED.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_RECEIVED_HAVE_NOT_REFUND.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_REFUND_HAVE_RECEIVED.code.equals(e.getSalesStatus()) ) {
                e.setReturnTotPrice(null);
            }
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("药品明细-退货明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ReturnOrderDrugVO.class).sheet("药品明细-退货明细").doWrite(orderDrugList);
    }
    /**
     * 处理中医克数
     * @param orderDrugList
     */
    private void handleChineseGram(List<OrderDrugVO> orderDrugList){
        if(CollectionUtils.isNotEmpty(orderDrugList)){
            orderDrugList.stream().forEach(o->{
                Integer recomType = o.getRecomType();
                if(OtherContants.RECOM_TYPE_CH.equals(recomType)) {
                    o.setRecomTypeStr(OtherContants.RECOM_TYPE_CH_STR);
                    String procuctQuantity = o.getProcuctQuantity();
                    if(StringUtils.isNotEmpty(procuctQuantity)){
                        BigDecimal procuctQuantityGram = new BigDecimal(procuctQuantity).divide(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_UP);
                        o.setProcuctQuantity(procuctQuantityGram.toString());
                        String getProductUnitPrice = o.getProductUnitPrice();
                        if(StringUtils.isNotEmpty(getProductUnitPrice)){
                            BigDecimal pay =new BigDecimal(getProductUnitPrice).multiply(procuctQuantityGram).setScale(2,BigDecimal.ROUND_HALF_UP);
                            o.setProductPrice(pay.toString());
                            o.setRealPay(pay.multiply(new BigDecimal(o.getPostsNum())).setScale(2,BigDecimal.ROUND_HALF_UP).toString());
                        }
                    }
                }
            });
        }
    }
    private void buildTimeWrapper(QueryWrapper<OrderDrugVO> entityWrapper , OrderDrugVO orderDrug) throws BusinessException {

        String createdAtFrom = orderDrug.getCreatedAtFrom();
        String createdAtTo = orderDrug.getCreatedAtTo();
        if (  createdAtFrom !=null && !createdAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(createdAtFrom, createdAtTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询订单时间需要在三个月之内");
            }
            entityWrapper.ge(" epo.created_at ", createdAtFrom);
            entityWrapper.lt("epo.created_at ", DateUtils.getDayLeter(createdAtTo));
        }
        String sendTimeFrom = orderDrug.getSendTimeFrom();
        String sendTimeTo = orderDrug.getSendTimeTo();
        if (  sendTimeFrom !=null && !sendTimeFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(sendTimeFrom, sendTimeTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询发货时间需要在三个月之内");
            }
            entityWrapper.ge(  " eo.send_time ", sendTimeFrom);
            entityWrapper.lt(  " eo.send_time", DateUtils.getDayLeter(sendTimeTo));
        }
        String refundAtFrom = orderDrug.getRefundAtFrom();
        String refundAtTo = orderDrug.getRefundAtTo();
        if (  refundAtTo !=null && !refundAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(refundAtFrom, refundAtTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询退款时间需要在三个月之内");
            }
            entityWrapper.ge(  " IFNULL(sri.changed_at,epo.refund_at) ", refundAtFrom);
            entityWrapper.lt(  " IFNULL(sri.changed_at,epo.refund_at)  ", DateUtils.getDayLeter(refundAtTo));
        }
        String returnedAtFrom = orderDrug.getReturnedAtFrom();
        String returnedAtTo = orderDrug.getReturnedAtTo();
        if ( returnedAtTo !=null && !returnedAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(returnedAtFrom, returnedAtTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询退货时间需要在三个月之内");
            }
            entityWrapper.ge(  " epo.returned_at ", returnedAtFrom);
            entityWrapper.lt(  " epo.returned_at ", DateUtils.getDayLeter(returnedAtTo));
        }
    }
    private QueryWrapper<OrderDrugVO> buildEntityWrapper(PageParamsVO pageParamsVO, OrderDrugVO orderDrug)  throws BusinessException {
        QueryWrapper<OrderDrugVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        String orderSn = orderDrug.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "t.order_sn", orderSn);
        entityWrapper.eq(StringUtils.isNotBlank(orderDrug.getPaySerialNumber()), "epi.channel_trade_sn", orderDrug.getPaySerialNumber());
        entityWrapper.eq("t.pay_status" ,1);
        Integer agencyId = orderDrug.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("t.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("t.agency_id",agencyId);
            }
        }
        Integer recomType = orderDrug.getRecomType();
        if (recomType!=null){
            if (recomType==2){
                entityWrapper.eq("t.recom_type", recomType);
            }else {
                entityWrapper.and(t->t.eq("t.recom_type", recomType).or().isNull("t.recom_type"));
            }
        }else {
            entityWrapper.in("t.recom_type", OtherContants.RECOM_TYPE_CH,OtherContants.RECOM_TYPE_XI);
        }
        String productName = orderDrug.getProductName();
        entityWrapper.like(StringUtils.isNotBlank(productName),"IFNULL(eoi.sku_name,dmrdc.name)",productName);
        entityWrapper.eq(StringUtils.isNotBlank(orderDrug.getSkuCode()),"ps.number",orderDrug.getSkuCode());
        Long wpId = orderDrug.getWpId();
        Integer wpType = orderDrug.getWpType();
        if(wpType !=null && wpId !=null){
            if(wpType == WarehousePharmacyConstants.WAREHOUSE_TYPE){
                entityWrapper.eq("t.warehouse_id", wpId);
            }else if (wpType == WarehousePharmacyConstants.PHARMACY_TYPE){
                entityWrapper.eq("t.pharmacy_id", wpId);
            }
        }
        String createdAtFrom = orderDrug.getCreatedAtFrom();
        String createdAtTo = orderDrug.getCreatedAtTo();
        if (  createdAtFrom !=null && !createdAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(createdAtFrom, createdAtTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询订单时间需要在三个月之内");
            }

            entityWrapper.ge("t.created_at ", createdAtFrom);
            entityWrapper.lt("t.created_at ", DateUtils.getDayLeter(createdAtTo));
        }

        Integer channelType = orderDrug.getChannelType();
        if (  channelType !=null ){
            if(channelType < 1 || channelType > 2){
                throw new BusinessException("收款渠道需要在1 和 2 之间");
            }
            entityWrapper.eq("epi.channel_type", channelType);
        }

        String payTimeFrom = orderDrug.getPayTimeFrom();
        String payTimeTo = orderDrug.getPayTimeTo();
        if (   payTimeFrom !=null && !payTimeFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(payTimeFrom, payTimeTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询支付时间需要在三个月之内");
            }
            entityWrapper.ge( " epi.pay_time ", payTimeFrom);
            entityWrapper.lt( " epi.pay_time ",DateUtils.getDayLeter(payTimeTo));
        }
        String sendTimeFrom = orderDrug.getSendTimeFrom();
        String sendTimeTo = orderDrug.getSendTimeTo();
        if (  sendTimeFrom !=null && !sendTimeFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(sendTimeFrom, sendTimeTo, NewPageParamsVO.DAY_TYPE) > 93){
                throw new BusinessException("查询发货时间需要在三个月之内");
            }
            entityWrapper.ge(  " t.send_time ", sendTimeFrom);
            entityWrapper.lt(  " t.send_time ", DateUtils.getDayLeter(sendTimeTo));
        }
        return entityWrapper;
    }
    private QueryWrapper<OrderDrugVO> buildPostsaleWrapper(PageParamsVO pageParamsVO, OrderDrugVO orderDrug) {
        QueryWrapper<OrderDrugVO> entityWrapper = pageParamsVO.getEntityWrapper("epo");
        String orderSn = orderDrug.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "epo.order_sn", orderSn);
        entityWrapper.eq(StringUtils.isNotBlank(orderDrug.getSalesSn()), "epo.sales_sn", orderDrug.getSalesSn());
        entityWrapper.eq(StringUtils.isNotBlank(orderDrug.getTradeSn()), "spi.channel_trade_sn", orderDrug.getTradeSn());
        entityWrapper.eq(StringUtils.isNotBlank(orderDrug.getSkuCode()),"ps.number",orderDrug.getSkuCode());
        String skuName = orderDrug.getSkuName();
        entityWrapper.like(StringUtils.isNotBlank(skuName), "epi.sku_name", skuName);
        Integer agencyId = orderDrug.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("eo.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("eo.agency_id",agencyId);
            }
        }
        Integer recomType = orderDrug.getRecomType();
        if (recomType!=null){
            if (recomType==2){
                entityWrapper.eq("eo.recom_type", recomType);
            }else {
                entityWrapper.and(t->t.eq("eo.recom_type", recomType).or().isNull("eo.recom_type"));
            }
        }else {
            entityWrapper.in("eo.recom_type", OtherContants.RECOM_TYPE_CH,OtherContants.RECOM_TYPE_XI);
        }
        Integer channelType = orderDrug.getChannelType();
        if (channelType != null){
            entityWrapper.eq("spi.channel_type", channelType);
        }
        Long wpId = orderDrug.getWpId();
        Integer wpType = orderDrug.getWpType();
        if(wpType !=null && wpId !=null){
            if(wpType == WarehousePharmacyConstants.WAREHOUSE_TYPE){
                entityWrapper.eq("epo.warehouse_id", wpId);
            }else if (wpType == WarehousePharmacyConstants.PHARMACY_TYPE){
                entityWrapper.eq("epo.pharmacy_id", wpId);
            }
        }
        return entityWrapper;
    }
}