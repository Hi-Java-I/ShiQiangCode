package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.OrderConstant;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.enums.PostsaleStatusEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.service.IOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.WarehouseAndPharmacyVO;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.OrderProductMapper;
import com.naiterui.ehp.bs.cms.modules.wms.params.OrderProductParams;
import com.naiterui.ehp.bs.cms.modules.wms.service.OrderProductService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.OrderProductVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ReturnOrderProductVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderProductServiceImpl extends ServiceImpl<OrderProductMapper, OrderProductVO>  implements OrderProductService {
    private final String[] ORDER_STATUS_STR = new String[]{"","待付款","待审核","订单审核完成","库房分配完成","药店已确认订单","订单已发货","订单已签收","已取消","退货中","已退货"};
    private final String[] AGENCY_NAME = new String[]{ "","海南施强互联网医院","桐庐施强互联网医院" };
    private final String[] SALES_STATUS_STR = new String[]{"待收货未退款","已收货待退款","已结束","已取消","待收货已退款", "需报损"};
    private final String[] CHANNEL_TYPE_STR = new String[]{"", "微信", "宁波银行", "支付宝", "支付宝"};

    private final int TIME_FRAME = 93;

    @Autowired
    private IOrderService iOrderService;

    @Override
    public PageVO<OrderProductVO> queryPage(PageParamsVO pageParamsVO, OrderProductParams orderProductParams) throws BusinessException {
        QueryWrapper<OrderProductVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderProductParams);
        buildTimeWrapper(orderVOQueryWrapper, orderProductParams);
        //SKU名称
        String skuName = orderProductParams.getSkuName();
        orderVOQueryWrapper.like(StringUtils.isNotBlank(skuName), "oi.sku_name", skuName);
        orderVOQueryWrapper.gt("o.order_status", 1);
        orderVOQueryWrapper.eq("o.recom_type", 3);
        orderVOQueryWrapper.orderByDesc("o.id");
        Page<OrderProductVO> page = baseMapper.selectProductPage(pageParamsVO.getPage(), orderVOQueryWrapper);
        //获取所属药房/药店名称
        Map<Long,String> map = getWarehouseAndPharmacy();
        page.getRecords().forEach(e->{
            if (OrderConstant.return_status_returning.equals(e.getReturned())){
                e.setOrderStatus(OrderConstant.order_status_returning);
            }else if(OrderConstant.return_status_returned.equals(e.getReturned())){
                e.setOrderStatus(OrderConstant.order_status_returned);
            }
            try{
                e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
                e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
                e.setWpName(map.get(e.getWpId()));
                e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
                e.setProductUnitPrice(e.getProductUnitPrice().divide(new BigDecimal(100)));
                BigDecimal productPrice = e.getProductUnitPrice().multiply(new BigDecimal(e.getProductQuantity()));
                e.setProductPrice(productPrice);
                e.setRealPay(productPrice);
            }catch (Exception ignored) {
            }
        });
        return  PageVO.toPageVo(page);
    }

    @Override
    public PageVO<ReturnOrderProductVO> queryReturnPage(PageParamsVO pageParamsVO, OrderProductParams orderProductParams) throws BusinessException{
        QueryWrapper<OrderProductVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderProductParams);
        buildTimeWrapper(orderVOQueryWrapper, orderProductParams);
        //SKU名称
        String skuName = orderProductParams.getSkuName();
        orderVOQueryWrapper.like(StringUtils.isNotBlank(skuName), "poi.sku_name", skuName);
        orderVOQueryWrapper.eq("po.recom_type", 3);
        orderVOQueryWrapper.eq("po.is_deleted", 0);
        orderVOQueryWrapper.orderByDesc("o.id");
        Page<ReturnOrderProductVO> page = baseMapper.selectReturnProductPage(pageParamsVO.getPage(), orderVOQueryWrapper);
        //获取所属药房/药店名称
        Map<Long,String> map = getWarehouseAndPharmacy();
        page.getRecords().forEach(e->{
            try{
                if (e.getChannelType() != null){
                    e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
                }
                e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
                e.setWpName(map.get(e.getWpId()));
                e.setSalesStatusStr(SALES_STATUS_STR[e.getSalesStatus()]);
                e.setProductUnitPrice(e.getProductUnitPrice().divide(new BigDecimal(100)));
                e.setShouldRefund(e.getShouldRefund()!=null? BigDecimalUtil.F2Y(e.getShouldRefund()):null);
                e.setReturnTotPrice(BigDecimalUtil.F2Y(e.getReturnTotPrice()));
            }catch (Exception ignored) {
            }
        });

        return  PageVO.toPageVo(page);
    }

    @Override
    public void export(PageParamsVO pageParamsVO, OrderProductParams orderProductParams, HttpServletRequest request, HttpServletResponse response) throws Exception{
        QueryWrapper<OrderProductVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderProductParams);
        buildTimeWrapper(orderVOQueryWrapper, orderProductParams);
        //SKU名称
        String skuName = orderProductParams.getSkuName();
        orderVOQueryWrapper.like(StringUtils.isNotBlank(skuName), "oi.sku_name", skuName);
        //入参参数检验
        parameterJudgment(orderVOQueryWrapper,orderProductParams);
        orderVOQueryWrapper.gt("o.order_status", 1);
        orderVOQueryWrapper.eq("o.recom_type", 3);
        orderVOQueryWrapper.orderByDesc("o.id");
        List<OrderProductVO> orderProductList= baseMapper.selectAllProduct(orderVOQueryWrapper);
        //没有数据不导出
        if (CollectionUtils.isEmpty(orderProductList)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        //获取所属药房/药店名称
        Map<Long,String> map = getWarehouseAndPharmacy();
        orderProductList.forEach(e->{
            try{
                if (e.getChannelType() != null){
                    e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
                }
                e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
                e.setWpName(map.get(e.getWpId()));
                e.setOrderStatusStr(ORDER_STATUS_STR[e.getOrderStatus()]);
                e.setProductUnitPrice(e.getProductUnitPrice().divide(new BigDecimal(100)));
                BigDecimal productPrice = e.getProductUnitPrice().multiply(new BigDecimal(e.getProductQuantity()));
                e.setProductPrice(productPrice);
                e.setRealPay(productPrice);
            }catch (Exception ignored) {
            }
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品明细-购买明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), OrderProductVO.class).sheet("商品明细-购买明细").doWrite(orderProductList);
    }

    @Override
    public void exportReturnData(PageParamsVO pageParamsVO, OrderProductParams orderProductParams, HttpServletRequest request, HttpServletResponse response) throws Exception{
        QueryWrapper<OrderProductVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderProductParams);
        buildTimeWrapper(orderVOQueryWrapper, orderProductParams);
        //SKU名称
        String skuName = orderProductParams.getSkuName();
        orderVOQueryWrapper.like(StringUtils.isNotBlank(skuName), "poi.sku_name", skuName);
        //入参参数检验
        parameterJudgment(orderVOQueryWrapper,orderProductParams);
        orderVOQueryWrapper.eq("po.recom_type", 3);
        orderVOQueryWrapper.eq("po.is_deleted", 0);
        orderVOQueryWrapper.orderByDesc("o.id");
        List<ReturnOrderProductVO> returnProductList= baseMapper.selectAllReturnDrug(orderVOQueryWrapper);
        //没有数据不导出
        if (CollectionUtils.isEmpty(returnProductList)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        //获取所属药房/药店名称
        Map<Long,String> map = getWarehouseAndPharmacy();
        returnProductList.forEach(e->{
            try{
                if (e.getChannelType() != null){
                    e.setChannelTypeStr(CHANNEL_TYPE_STR[e.getChannelType()]);
                }
                e.setShouldRefund(BigDecimalUtil.F2Y(e.getShouldRefund()));
                e.setAgencyName(AGENCY_NAME[e.getAgencyId()]);
                e.setWpName(map.get(e.getWpId()));
                e.setSalesStatusStr(SALES_STATUS_STR[e.getSalesStatus()]);
                e.setProductUnitPrice(e.getProductUnitPrice().divide(new BigDecimal(100)));
                BigDecimal productPrice = e.getProductUnitPrice().multiply(new BigDecimal(e.getReturnQuantity()));
                e.setReturnTotPrice(BigDecimalUtil.F2Y(e.getReturnTotPrice()));
                if (PostsaleStatusEnum.CANCELLED.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_RECEIVED_HAVE_NOT_REFUND.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_REFUND_HAVE_RECEIVED.code.equals(e.getSalesStatus()) ) {
                    e.setReturnTotPrice(null);
                }
            }catch (Exception ignored) {
            }
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品明细-退款明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ReturnOrderProductVO.class).sheet("商品明细-退款明细").doWrite(returnProductList);
    }

    /**
     * 入参参数检验
     * @param orderProductParams
     */
    public void parameterJudgment(QueryWrapper<OrderProductVO> orderVOQueryWrapper,OrderProductParams orderProductParams) {
        //判断是否有时间筛选,若没有则默认3个月导出
        if (orderProductParams.getCreatedTimeFrom() == null
                && orderProductParams.getPayTimeFrom() == null
                && orderProductParams.getRefundAtFrom() == null
                && orderProductParams.getSendTimeFrom() == null
                && orderProductParams.getReturnedAtFrom() ==null) {
            Date nowDate = new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(nowDate);
            calendar.add(Calendar.MONTH, -3);
            Date before = calendar.getTime();
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
            String defaultStartDate = sdf.format(before);
            String defaultEndDate = sdf.format(nowDate);
            orderVOQueryWrapper.ge( "spi.pay_time", defaultStartDate+ " 00:00:00");
            orderVOQueryWrapper.le( "spi.pay_time", defaultEndDate+ " 23:59:59");
        }
    }

    /**
     * 获取所属药房/药店名称
     * @return map
     */
    private Map<Long,String> getWarehouseAndPharmacy(){
        return iOrderService.getWarehouseAndPharmacy()
                .stream().collect(Collectors.toMap(WarehouseAndPharmacyVO:: getWpId, WarehouseAndPharmacyVO::getWpName));
    }


    /**
     * 创建条件搜索器（时间）
     */
    private void buildTimeWrapper(QueryWrapper<OrderProductVO> entityWrapper , OrderProductParams orderProduct) throws BusinessException {

        String createdAtFrom = orderProduct.getCreatedTimeFrom();
        String createdAtTo = orderProduct.getCreatedTimeTo();
        if (  createdAtFrom != null && !createdAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(createdAtFrom, createdAtTo, NewPageParamsVO.DAY_TYPE) > TIME_FRAME){
                throw new BusinessException("查询订单时间需要在三个月之内");
            }
            entityWrapper.ge("spi.created_at", createdAtFrom+" 00:00:00");
            entityWrapper.le("spi.created_at", createdAtTo+" 23:59:59");
        }
        String payTimeFrom = orderProduct.getPayTimeFrom();
        String payTimeTo = orderProduct.getPayTimeTo();
        if (   payTimeFrom !=null && !payTimeFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(payTimeFrom, payTimeTo, NewPageParamsVO.DAY_TYPE) > TIME_FRAME){
                throw new BusinessException("查询支付时间需要在三个月之内");
            }
            entityWrapper.ge( "spi.pay_time", payTimeFrom + " 00:00:00");
            entityWrapper.le( "spi.pay_time", payTimeTo + " 23:59:59");
        }
        String sendTimeFrom = orderProduct.getSendTimeFrom();
        String sendTimeTo = orderProduct.getSendTimeTo();
        if (  sendTimeFrom !=null && !sendTimeFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(sendTimeFrom, sendTimeTo, NewPageParamsVO.DAY_TYPE) > TIME_FRAME){
                throw new BusinessException("查询发货时间需要在三个月之内");
            }
            entityWrapper.ge(  "o.send_time", sendTimeFrom + " 00:00:00");
            entityWrapper.le(  "o.send_time", sendTimeTo + " 23:59:59");
        }
        String refundAtFrom = orderProduct.getRefundAtFrom();
        String refundAtTo = orderProduct.getRefundAtTo();
        if (  refundAtTo !=null && !refundAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(refundAtFrom, refundAtTo, NewPageParamsVO.DAY_TYPE) > TIME_FRAME){
                throw new BusinessException("查询退款时间需要在三个月之内");
            }
            entityWrapper.ge(  " IFNULL(sri.changed_at,po.refund_at) ", refundAtFrom+ " 00:00:00");
            entityWrapper.le(  " IFNULL(sri.changed_at,po.refund_at) ", refundAtTo+ " 23:59:59");
        }
        String returnedAtFrom = orderProduct.getReturnedAtFrom();
        String returnedAtTo = orderProduct.getReturnedAtTo();
        if ( returnedAtTo !=null && !returnedAtFrom.isEmpty()){
            if(DateUtils.getDateStringDiff(returnedAtFrom, returnedAtTo, NewPageParamsVO.DAY_TYPE) > TIME_FRAME){
                throw new BusinessException("查询退货时间需要在三个月之内");
            }
            entityWrapper.ge(  "po.returned_at", returnedAtFrom+ " 00:00:00");
            entityWrapper.le(  "po.returned_at", returnedAtTo+ " 23:59:59");
        }
    }

    /**
     * 创建条件搜索器（实体）
     */
    private QueryWrapper<OrderProductVO> buildEntityWrapper(PageParamsVO pageParamsVO, OrderProductParams orderProduct) {
        QueryWrapper<OrderProductVO> entityWrapper = pageParamsVO.getEntityWrapper("o");
        entityWrapper.eq(StringUtils.isNotBlank(orderProduct.getSkuCode()),"ps.number",orderProduct.getSkuCode());
        //退款
        String salesSn = orderProduct.getSalesSn();
        entityWrapper.eq(StringUtils.isNotBlank(salesSn), "po.sales_sn", salesSn);
        //订单号
        String orderSn = orderProduct.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "o.order_sn", orderSn);
        entityWrapper.eq(StringUtils.isNotBlank(orderProduct.getPaySerialNumber()), "spi.channel_trade_sn", orderProduct.getPaySerialNumber());
        Integer agencyId = orderProduct.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("o.agency_id",agencyId);
            }
            //桐庐互联网医院
            else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("o.agency_id",agencyId);
            }
        }
        Integer wpId = orderProduct.getWpId();
        Integer wpType = orderProduct.getWpType();
        if(wpType !=null && wpId !=null){
            //海南，桐庐药房
            if(wpType.equals(WarehousePharmacyConstants.WAREHOUSE_TYPE)){
                entityWrapper.eq("o.warehouse_id", wpId);
            }
            //振康，英特药店
            else if (wpType.equals(WarehousePharmacyConstants.PHARMACY_TYPE)){
                entityWrapper.eq("o.pharmacy_id", wpId);
            }
        }
        Integer channelType = orderProduct.getChannelType();
        if (channelType != null){
            entityWrapper.eq("spi.channel_type", channelType);
        }
        return entityWrapper;
    }

}