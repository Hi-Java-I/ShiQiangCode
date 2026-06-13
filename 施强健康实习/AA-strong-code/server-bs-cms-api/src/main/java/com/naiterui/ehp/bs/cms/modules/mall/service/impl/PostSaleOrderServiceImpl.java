package com.naiterui.ehp.bs.cms.modules.mall.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.storage.client.StorageClient;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.mq.RefundToConfirmMqMsg;
import com.drstrong.health.postsale.model.dto.PostsaleExcelDTO;
import com.drstrong.health.postsale.model.request.PostsaleListRequest;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessRefundBO;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.enums.PostsaleStatusEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.FileNameUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.mall.entity.PostSale;
import com.naiterui.ehp.bs.cms.modules.mall.entity.PostSaleRecord;
import com.naiterui.ehp.bs.cms.modules.mall.service.IPostSaleOrderService;
import com.naiterui.ehp.bs.cms.modules.mall.vo.*;
import com.naiterui.ehp.bs.cms.modules.oms.entity.Order;
import com.naiterui.ehp.bs.cms.modules.oms.entity.mongo.OrderLogEntity;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.PostSaleOrderMapper;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.PostsaleRecordMapper;
import com.naiterui.ehp.bs.cms.modules.oms.mongo.IOrderLogMongoRepository;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.RecomAuditLogMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicationRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PostSaleOrderServiceImpl extends ServiceImpl<PostSaleOrderMapper, PostSale> implements IPostSaleOrderService {

    @Autowired
    private PostSaleOrderMapper postSaleOrderMapper;
    @Autowired
    private RecomAuditLogMapper recomAuditLogMapper;
    @Autowired
    private IMedicationRecomService medicationRecomService;
    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Autowired
    private IDictService iDictService;
    @Value("${ehp.tempsalepath}")
    private String tempUploadPath;

    @Value("${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;
    @Resource
    private StorageClient storageClient;

    @Resource
    private IOrderLogMongoRepository orderLogMongoRepository;

    @Autowired
    private PostsaleRecordMapper postsaleRecordMapper;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${file.url.prefix.postsale}")
    private String imgHost;

    @Value("${health.cms.send.event.topic}")
    private String workOrderEventTopic;

    @Value("${health.cms.refund.invalid.tag}")
    private String refundInvalidTag;


    private final String[] ORDER_STATUS_STR = new String[]{"待收货未退款","已收货待退款","已结束","已取消","待收货已退款","需报损"};
    private final String[] REFUND_METHOD_STR = new String[]{"线上","线下"};
    private final String[] AGENCY_NAME = new String[]{ "","海南施强互联网医院","桐庐施强互联网医院"};
    private final String[] CHANNEL_TYPE_STR = new String[]{"", "微信", "宁波银行", "支付宝", "支付宝"};
    private final String[] ORDER_STATUS = new String[]{"","待付款","待审核","订单审核完成","库房分配完成","药店已确认订单","订单已发货","订单已签收","已取消","退货中","已退货"};


    private QueryWrapper<PostSaleVO> buildEntityWrapper(PageParamsVO pageParamsVO, PostSaleVO orderVO) {
        QueryWrapper<PostSaleVO> entityWrapper = pageParamsVO.getEntityWrapper("ep");
        String saleSn = orderVO.getSalesSn();
        entityWrapper.eq(StringUtils.isNotBlank(saleSn), "ep.sales_sn", saleSn);
        String orderSn = orderVO.getOrderSn();
        entityWrapper.like(StringUtils.isNotBlank(orderSn), "ep.order_sn", orderSn);
        String userName = orderVO.getReceiver();
        entityWrapper.eq(StringUtils.isNotBlank(userName), "ep.receiver", userName);
        entityWrapper.eq(StringUtils.isNotBlank(orderVO.getCreatedBy()), "ep.created_by", orderVO.getCreatedBy());
        //订单类型(处方类型)
        entityWrapper.eq(orderVO.getRecomType() != null,"recom_type" ,orderVO.getRecomType());
        //售后类型
        Integer salesType = orderVO.getSalesType();
        entityWrapper.eq(salesType != null  ,"ep.sales_type", salesType);
        Integer channelType = orderVO.getChannelType();
        entityWrapper.eq(channelType != null, "epi.channel_type", channelType);
        //售后状态
        Integer salesStatus = orderVO.getSalesStatus();
        entityWrapper.eq(salesStatus != null  ,"ep.sales_status", salesStatus);
        String orderTimeFrom = orderVO.getCreatedAtFrom();
        String orderTimeTo = orderVO.getCreatedAtTo();
        entityWrapper.ge( orderTimeFrom!=null," ep.created_at ", orderTimeFrom);
        entityWrapper.le( orderTimeTo!=null, " ep.created_at ",  DateUtils.getDayLeter(orderTimeTo));
        if(orderVO.getWpType() == WarehousePharmacyConstants.WAREHOUSE_TYPE){
            entityWrapper.eq("ep.warehouse_id",  orderVO.getWpId());
        }else if(orderVO.getWpType() == WarehousePharmacyConstants.PHARMACY_TYPE){
            entityWrapper.eq("ep.pharmacy_id",  orderVO.getWpId());
        }
        return entityWrapper;
    }
    @Override
    public PostSaleVO processImages(PostSaleVO saleVO) throws BusinessException {
        List<String> images = saleVO.getImages();
        if (images ==null){
            return  saleVO;
        }
        String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "3");
        List<String> replaceImages = images.stream().map(s -> s.replace(imgHost, tempUploadPath)).collect(Collectors.toList());
        saleVO.setImageb2c(replaceImages);
        return  saleVO;
    }

    @Override
    public NotifyBusinessRefundBO tiggerReFund(PostSaleVO updateOrder){
        if (updateOrder.getRefundMethod() == 1){
            NotifyBusinessRefundBO    businessRefundBO = new NotifyBusinessRefundBO();
            businessRefundBO.setStatus(2);
            return businessRefundBO;
        }
        NotifyBusinessRefundBO businessRefundBO = new NotifyBusinessRefundBO();
        List<PostSale> postSales =  this.list(new LambdaQueryWrapper<PostSale>()
                .eq(PostSale::getOrderSn, updateOrder.getOrderSn())
                .in(PostSale::getSalesStatus, Arrays.asList(PostsaleStatusEnum.FINISHED.code, PostsaleStatusEnum.WAIT_RECEIVED_HAVE_REFUND.code, PostsaleStatusEnum.HAVE_LOSS.code))
                .select(PostSale::getId)
        );
        if(CollectionUtil.isNotEmpty(postSales)){
            businessRefundBO.setStatus(2);
            businessRefundBO.setOrderSn(updateOrder.getOrderSn());
            return businessRefundBO;
        }else {
            businessRefundBO =new NotifyBusinessRefundBO();
            businessRefundBO.setStatus(4);
            businessRefundBO.setErrMsg("退款处理中");
        }
        return businessRefundBO;

    }





    /**
     * 根据订单id获取售后所需相关信息
     * @param orderId
     * @return
     */
    @Override
    public PostSaleVO add(Long orderId) {
        //获取订单表数据
        PostSaleVO postSaleVO   = postSaleOrderMapper.getByOrderId(orderId);
        if (postSaleVO.getRecomType() == 2) {
            MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(postSaleVO.getRecomId());
            List<MedicineDetail> medicineDetails = medicationRecomService.getMedicineDetailsOld(detailVO);
            medicineDetails.stream().forEach(m ->{
              m.setGram(m.getGram().multiply(new BigDecimal(detailVO.getPostsNum())));
              m.setDecoctionGram(m.getDecoctionGram().multiply(new BigDecimal(detailVO.getPostsNum())));
            });

            postSaleVO.setMedicineDetails(medicineDetails);
        }else {
            //获取明细表数据
            List<PostSaleItemVO> postSaleItemVos = postSaleOrderMapper.getOrderItem(orderId);
            postSaleVO.setSalesItemVos(postSaleItemVos);
        }

        return postSaleVO;
    }

    /**
     * 商品/药品里展示售后信息
     * @param orderSn
     * @return
     */
    @Override
    public PostSaleVO getOrderDetails(String orderSn) {
        PostSaleVO orderVO = this.postSaleOrderMapper.getByorderSn(orderSn);
        if (orderVO != null && orderVO.getShouldRefund() != null) orderVO.setShouldRefund(BigDecimalUtil.F2Y(orderVO.getShouldRefund()));
        if (orderVO != null && orderVO.getShouldRefundFreight() != null) orderVO.setShouldRefundFreight(BigDecimalUtil.F2Y(orderVO.getShouldRefundFreight()));
        orderVO.setFreight(orderVO.getFreight().divide(new BigDecimal(100)));
        if(orderVO != null){
            List<PostSaleItemVO>  saleItemVOS=  this.postSaleOrderMapper.getBySaleId(orderVO.getId());
            if (orderVO.getRecomType() == 2){
                MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(orderVO.getRecomId());
                saleItemVOS.stream().forEach(p -> {
                    p.setReturnQuantity(p.getReturnQuantity().divide(new BigDecimal(100)));
                    p.setQuantity(p.getQuantity().divide(new BigDecimal(100)));
                    p.setRealPay((new BigDecimal(p.getSalePrice()).multiply(new BigDecimal(detailVO.getPostsNum()))).toString());
                });
            }
            orderVO.setSalesItemVos(saleItemVOS);
            //订单日志
            List<PostSaleLogVO> logs = this.baseMapper.getLogById(orderVO.getId());
            orderVO.setLogVos(logs);
        }
        return orderVO;
    }

    /**
     * 根据销售id 查询售后详情
     * @param saleId
     * @return
     */
    @Override
    public PostSaleVO getPostSaleDetails(Long saleId) throws BusinessException {
        PostSaleVO orderVO = this.postSaleOrderMapper.getById(saleId);
        if(orderVO == null){
            throw new BusinessException("售后订单不存在");
        }
        orderVO.setFreight(orderVO.getFreight().divide(new BigDecimal(100)));
        orderVO.setShouldRefund(BigDecimalUtil.F2Y(orderVO.getShouldRefund()));
        orderVO.setShouldRefundFreight(BigDecimalUtil.F2Y(orderVO.getShouldRefundFreight()));
          if (orderVO.getRefundAt() !=null){
              orderVO.setRefundAt( orderVO.getRefundAt().substring(0, orderVO.getRefundAt().indexOf(".")));
        }
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_SALES_SELECTION);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
         //增加药品属性
        List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(orderVO.getSaleSelection()));
        if (!CollectionUtils.isEmpty(dictVOs)) {
            orderVO.setSaleSelectionStr(dictVOs.get(0).getValue());
        }
        List<PostSaleItemVO>  saleItemVOS=  this.postSaleOrderMapper.getBySaleId(saleId);
          if (orderVO.getRecomType() == 2){
              MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(orderVO.getRecomId());
              saleItemVOS.stream().forEach(p -> {
                  p.setQuantity(p.getQuantity().divide(new BigDecimal(100)));
                  p.setReturnQuantity(p.getReturnQuantity().divide(new BigDecimal(100)));
                  p.setRealPay((new BigDecimal(p.getSalePrice()).multiply(new BigDecimal(detailVO.getPostsNum()))).toString());
              });
        }
        orderVO.setSalesItemVos(saleItemVOS);
        //订单日志
        List<PostSaleLogVO> logs = this.baseMapper.getLogById(saleId);
        orderVO.setLogVos(logs);
        List<String> images = this.baseMapper.getImg(saleId,3);
        List<String> replaceImages = images.stream().map(s -> s.replace(tempUploadPath,"")).collect(Collectors.toList());
        orderVO.setImages(replaceImages);
        return orderVO;
    }

    @Override
    public PostSaleVO getInfo(String orderSn) throws BusinessException {
        Long saleId = this.postSaleOrderMapper.getSaleIdByOrderSn(orderSn);
        if(saleId == null){
            throw new BusinessException("售后订单不存在");
        }
        PostSaleVO orderVO = this.postSaleOrderMapper.getById(saleId);
        orderVO.setFreight(orderVO.getFreight().divide(new BigDecimal(100)));
        if (orderVO.getRefundAt() !=null){
            orderVO.setRefundAt( orderVO.getRefundAt().substring(0, orderVO.getRefundAt().indexOf(".")));
        }
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_SALES_SELECTION);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //增加药品属性
        List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(orderVO.getSaleSelection()));
        if (!CollectionUtils.isEmpty(dictVOs)) {
            orderVO.setSaleSelectionStr(dictVOs.get(0).getValue());
        }
        List<PostSaleItemVO>  saleItemVOS=  this.postSaleOrderMapper.getAppBySaleId(saleId);
        if (orderVO.getRecomType() == 2){
            MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(orderVO.getRecomId());
            saleItemVOS.stream().forEach(p -> {
                p.setQuantity(p.getQuantity().divide(new BigDecimal(100)));
                p.setReturnQuantity(p.getReturnQuantity().divide(new BigDecimal(100)));
                p.setRealPay((new BigDecimal(p.getSalePrice()).multiply(new BigDecimal(detailVO.getPostsNum()))).toString());
            });
        }
        orderVO.setSalesItemVos(saleItemVOS);

        List<OrderLogEntity> orderLogs = this.orderLogMongoRepository.findByOrderId(orderVO.getOrderId()).stream().filter(o -> Objects.nonNull(o.getBeforeOrderStatus())).collect(Collectors.toList());
        if(CollectionUtil.isNotEmpty(orderLogs)){
            Integer beforeOrderStatus = orderLogs.stream().max(Comparator.comparing(OrderLogEntity::getBeforeOrderStatus)).get().getBeforeOrderStatus();
            orderVO.setHasCheck(beforeOrderStatus >= 3);
        }else {
            orderVO.setHasCheck(Boolean.FALSE);
        }

        List<PostSaleLogVO> logByStatus = this.baseMapper.getLogById(saleId);
        List<PostSaleLogVO> receipt = logByStatus.stream().filter(l -> l.getBeforeOrderStatus().equals(PostSaleLogVO.CONFIRM_RECEIPT)).collect(Collectors.toList());
        List<PostSaleLogVO> refund = logByStatus.stream().filter(l -> l.getBeforeOrderStatus().equals(PostSaleLogVO.CONFIRM_REFUND)).collect(Collectors.toList());
        List<PostSaleLogVO> cancle = logByStatus.stream().filter(l -> l.getBeforeOrderStatus().equals(PostSaleLogVO.CANCLE_POSTSALE)).collect(Collectors.toList());
        if(CollectionUtil.isNotEmpty(cancle)){
          orderVO.setCancleTime(cancle.stream().max(Comparator.comparing(PostSaleLogVO::getCreatedAt)).get().getCreatedAt());
        }
        Date receiptTime = null;
        Date refundTime = null;
        if(orderVO.getHasCheck()){
            if(CollectionUtil.isNotEmpty(receipt)){
                receiptTime = receipt.stream().max(Comparator.comparing(PostSaleLogVO::getCreatedAt)).get().getCreatedAt();
            }
            if(CollectionUtil.isNotEmpty(refund)){
                refundTime = refund.stream().max(Comparator.comparing(PostSaleLogVO::getCreatedAt)).get().getCreatedAt();
            }
            PostSaleOrderStatusVO saleOrderStatusVO = PostSaleOrderStatusVO.builder().toReceivedTime(orderVO.getCreatedAt())
                    .hasReceivedTime(receiptTime)
                    .toRefundTime(receiptTime)
                    .refundedTime(refundTime).build();
            orderVO.setPostSaleOrderStatusVO(saleOrderStatusVO);
        }else {
            if(CollectionUtil.isNotEmpty(refund)){
                refundTime = refund.stream().max(Comparator.comparing(PostSaleLogVO::getCreatedAt)).get().getCreatedAt();
            }
            PostSaleOrderStatusVO saleOrderStatusVO = PostSaleOrderStatusVO.builder().toReceivedTime(orderVO.getCreatedAt())
                    .toRefundTime(orderVO.getCreatedAt())
                    .refundedTime(refundTime).build();
            orderVO.setPostSaleOrderStatusVO(saleOrderStatusVO);
        }


        List<String> images = this.baseMapper.getImg(saleId,3);
        List<String> replaceImages = images.stream().map(s -> s.replace(tempUploadPath,"")).collect(Collectors.toList());
        orderVO.setImages(replaceImages);
        return orderVO;
    }

    @Override
    public PageVO<PostSaleVO> queryPage(PageParamsVO pageParamsVO, PostSaleVO order) {
        QueryWrapper<PostSaleVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, order);
        String payTimeFrom = order.getRefundAtFrom();
        String payTimeTo = order.getRefundAtTo();
        entityWrapper.ge( payTimeFrom!=null, " IFNULL(sri.changed_at,ep.refund_at) ", payTimeFrom);
        entityWrapper.le( payTimeTo!=null," IFNULL(sri.changed_at,ep.refund_at) ", DateUtils.getDayLeter(payTimeTo));
        Page<PostSaleVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        page.getRecords().stream().forEach(p -> {
            if (p.getConfirmStatus() !=null && p.getConfirmStatus() == 0) {
                List<PostSaleItemVO>  items=  postSaleOrderMapper.getBySaleId(p.getId());
                for (PostSaleItemVO itemVO:items){
                    if (!Objects.equals(itemVO.getErpcount(),itemVO.getReturnQuantity().intValue() )&& p.getSalesStatus()==PostSale.SALE_STATUS_TO_RECEIVED) {
                        p.setConfirmTips(true);
                    }
                }
            }
        });
         return PageVO.toPageVo(page);
    }

    @Override
    public String upload(MultipartFile file) throws  BusinessException {
        String url = "";
        String saveLog = "";
        try {
            String fileName = FileNameUtils.generateName(file);
            if (upload2OldServer){
               // String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "3");
                String imgHost = this.imgHost;
                String filePath = tempUploadPath + "temp/" + fileName;
                FileUtils.copyInputStreamToFile(file.getInputStream(), new File(filePath));
                url = imgHost + "temp/" + fileName;
                saveLog = String.format("postsale img upload temp old url: %s ; old temp filePath:%s ",url,filePath);
            }
            log.info(saveLog);
            url = String.format(FileUrlRoleConstants.TEMP_POSTSALE_IMG,fileName);
            log.info("postsale file temp upload : start upload to qiniu, uri:{}", url);
            storageClient.upload(url, file.getInputStream());
            log.info("postsale file temp upload : upload to qiniu success, uri:{}", url);
            saveLog = saveLog + String.format("; postsale file temp qiniu url: %s" , qiniuDomain+"/"+url);
            log.info(saveLog);
            System.out.println(saveLog);
        }catch (Exception e){
            log.error("postsale file temp upload fail");
            throw new BusinessException("文件上传错误");
        }
        // 原返回 old url
        return qiniuDomain+"/"+url;
    }

    @Override
    public void exportData(PageParamsVO pageParamsVO, PostSaleVO order, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("订单列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        pageParamsVO.setOrderByField("ep.sales_sn");
        pageParamsVO.setOrderBy("DESC");
        QueryWrapper<PostSaleVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, order);
        String payTimeFrom = order.getRefundAtFrom();
        String payTimeTo = order.getRefundAtTo();
        entityWrapper.ge( payTimeFrom!=null, "  ep.refund_at  ", payTimeFrom);
        entityWrapper.le( payTimeTo!=null,"  ep.refund_at  ", DateUtils.getDayLeter(payTimeTo));
        List<PostSaleExcelVO> excelOrderList  = this.baseMapper.getExcelPage(entityWrapper);
        //没有数据不导出
        if(org.apache.commons.collections4.CollectionUtils.isEmpty(excelOrderList)){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        //药店药房
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_PHARACY_DRUGSTORE);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
//        售后类型
        List<DictVO> salesType = iDictService.queryVueList(DictContants.DICT_SALE_TYPE);
        Map<String, List<DictVO>> salesTypeMap = salesType.stream().collect(Collectors.groupingBy(DictVO::getCode));
        List<DictVO> salesSelect = iDictService.queryVueList(DictContants.DICT_SALES_SELECTION);
        Map<String, List<DictVO>> selectMap = salesSelect.stream().collect(Collectors.groupingBy(DictVO::getCode));
        Set<Long> postSaleIdList = excelOrderList.stream().map(PostSaleExcelVO::getPostsaleId).collect(Collectors.toSet());
        List<PostSaleRecord> postSaleRecordList = postsaleRecordMapper.findByPostsaleIdListAndTypes(postSaleIdList,Arrays.asList(PostSaleRecord.RECORD_TYPE_RECEIPT_REMARK,PostSaleRecord.RECORD_TYPE_REFUND_REMARK));
        Map<Long,String> receiptRemarkMap = postSaleRecordList.stream().filter(i->PostSaleRecord.RECORD_TYPE_RECEIPT_REMARK.equals(i.getRecordType())).collect(Collectors.toMap(PostSaleRecord::getPostsaleId,PostSaleRecord::getSalesReason,(v1, v2) -> v1));
        Map<Long,String> refundRemarkMap = postSaleRecordList.stream().filter(i->PostSaleRecord.RECORD_TYPE_REFUND_REMARK.equals(i.getRecordType())).collect(Collectors.toMap(PostSaleRecord::getPostsaleId,PostSaleRecord::getSalesReason,(v1, v2) -> v1));
        Long val=0l;
            excelOrderList.stream().forEach(e->{
                //增加药品属性
                List<DictVO> wpDict = medicineAttributesMap.get(String.valueOf(e.getWpId()));
                if (!CollectionUtils.isEmpty(wpDict)) {
                    e.setWpName(wpDict.get(0).getValue());
                }
                List<DictVO> saleTypeDict = salesTypeMap.get(String.valueOf(e.getSalesType()));
                if (!CollectionUtils.isEmpty(saleTypeDict)) {
                    e.setSalesTyprStr(saleTypeDict.get(0).getValue());
                }
                //增加药品属性
                List<DictVO> selectVOs = selectMap.get(String.valueOf(e.getSaleSelection()));
                if (!CollectionUtils.isEmpty(selectVOs)) {
                    e.setSaleSelectionStr(selectVOs.get(0).getValue());
                }
               e.setSalesStatusStr( ORDER_STATUS_STR[e.getSalesStatus()]);
                if (e.getRefundMethod() != null){
                    e.setRefundMethodStr(REFUND_METHOD_STR[e.getRefundMethod()]);
                }
                if(val.equals(e.getWpId())) {
                   e.setReturnQuantity(e.getReturnQuantity().divide(new BigDecimal(100)));
                }
                e.setAgencyName(e.getAgencyId() != null ? AGENCY_NAME[e.getAgencyId()] : null);
                e.setChannelTypeStr(e.getChannelType() != null ? CHANNEL_TYPE_STR[e.getChannelType()] : null);
                e.setReceiptRemark(receiptRemarkMap.get(e.getPostsaleId())!=null?receiptRemarkMap.get(e.getPostsaleId()):"");
                e.setRefundRemark(refundRemarkMap.get(e.getPostsaleId())!=null?refundRemarkMap.get(e.getPostsaleId()):"");
                if (PostsaleStatusEnum.CANCELLED.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_RECEIVED_HAVE_NOT_REFUND.code.equals(e.getSalesStatus()) || PostsaleStatusEnum.WAIT_REFUND_HAVE_RECEIVED.code.equals(e.getSalesStatus()) ) {
                    e.setReturnPrice(null);
                    e.setSalesPay(null);
                }
            });

        EasyExcel.write(response.getOutputStream(), PostSaleExcelVO.class).sheet("售后订单列表").doWrite(excelOrderList);
    }

    @Override
    public List<PostsaleExcelDTO> findOldPostsaleExcelDTO(PostsaleListRequest postsaleListRequest){
        List<PostsaleExcelDTO> postsaleExcelDTOS = new ArrayList<>();
        List<PostsaleExcelDTO> r = new ArrayList<>();
        //如果存在店铺ID则直接返回
        if (postsaleListRequest.getStoreId() != null) return postsaleExcelDTOS;
        postsaleExcelDTOS = postSaleOrderMapper.findPostsaleExcelDTO(postsaleListRequest);
        //查询当前售后单的 收货  退款 备注
        Set<Long> postSaleIdList = postsaleExcelDTOS.stream().map(PostsaleExcelDTO::getPostsaleId).collect(Collectors.toSet());
        List<PostSaleRecord> postSaleRecordList = postsaleRecordMapper.findByPostsaleIdListAndTypes(postSaleIdList,Arrays.asList(PostSaleRecord.RECORD_TYPE_RECEIPT_REMARK,PostSaleRecord.RECORD_TYPE_REFUND_REMARK));
        Map<Long,String> receiptRemarkMap = postSaleRecordList.stream().filter(i->PostSaleRecord.RECORD_TYPE_RECEIPT_REMARK.equals(i.getRecordType())).collect(Collectors.toMap(PostSaleRecord::getPostsaleId,PostSaleRecord::getSalesReason,(v1, v2) -> v1));
        Map<Long,String> refundRemarkMap = postSaleRecordList.stream().filter(i->PostSaleRecord.RECORD_TYPE_REFUND_REMARK.equals(i.getRecordType())).collect(Collectors.toMap(PostSaleRecord::getPostsaleId,PostSaleRecord::getSalesReason,(v1, v2) -> v1));
        //查询售后类型
        List<DictVO> salesSelect = iDictService.queryVueList(DictContants.DICT_SALES_SELECTION);
        Map<String, List<DictVO>> selectMap = salesSelect.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //开始遍历填充字段。。。。。
        postsaleExcelDTOS.forEach(e->{
            e.setReceiptReasonRemark(receiptRemarkMap.get(e.getPostsaleId())!=null?receiptRemarkMap.get(e.getPostsaleId()):"");
            e.setRefundReasonRemark(refundRemarkMap.get(e.getPostsaleId())!=null?refundRemarkMap.get(e.getPostsaleId()):"");
            //发起售后原因字段填充
            List<DictVO> selectVOs = selectMap.get(String.valueOf(e.getStartReason()));
            if (!CollectionUtils.isEmpty(selectVOs)) {
                e.setStartReasonContent(selectVOs.get(0).getValue());
            }
            //设置支付方式
            e.setPayChannelName(e.getPayChannel() != null ? CHANNEL_TYPE_STR[e.getPayChannel()] : null);
        });

        Map<String, List<PostsaleExcelDTO>> snMap = new LinkedHashMap<>();
        for (PostsaleExcelDTO postsaleExcelDTO : postsaleExcelDTOS) {
            //更具postsaleSn分组
            snMap.computeIfAbsent(postsaleExcelDTO.getPostsaleSn(), key -> new ArrayList<>()).add(postsaleExcelDTO);
        }
        snMap.forEach((k, v) -> {
            r.addAll(v);
            //新增退款邮费DTO
            PostsaleExcelDTO dtoFreight = new PostsaleExcelDTO();
            BeanUtils.copyProperties(v.get(0), dtoFreight);
            dtoFreight.setSkuName("运费");
            dtoFreight.setReturnQuantity(null);
            dtoFreight.setBuyQuantity(null);
            r.add(dtoFreight);
        });
        return r;
    }

    @Override
    public List<OrderInfoVO> prescriptList(Long recomId, Integer recomType) {
        //西药和健康辅助一起；中药一起
        List<OrderInfoVO> orderInfoVOS = new ArrayList<>();
        if (Order.RECOM_TYPE_CHINESE == recomType) {
            orderInfoVOS = this.baseMapper.getOrderInfoChinese(recomId);
        } else {
            orderInfoVOS = this.baseMapper.getOrderInfoById(recomId, recomType);
        }
        orderInfoVOS.stream().forEach(e->{
            e.setOrderStatus(ORDER_STATUS[Integer.valueOf(e.getOrderStatus())]);
            e.setFreight(e.getFreight().divide(new BigDecimal(100)));
            e.setSalesPay(e.getSalesPay().divide(new BigDecimal(100)));
            e.setRealPay(e.getRealPay().divide(new BigDecimal(100)));
            e.setTotalAmount(e.getTotalAmount().divide(new BigDecimal(100)));

        });
        return orderInfoVOS;
    }

    @Override
    public List<PostSaleRelatedVO> prescripSalesList(Long recomId , Integer recomType) {
        List<PostSaleRelatedVO> postSaleRelatedVOS = new ArrayList<>();
        if (Order.RECOM_TYPE_CHINESE == recomType){
            postSaleRelatedVOS = this.baseMapper.getPostChinePrescription(recomId);
        }else {
            postSaleRelatedVOS = this.baseMapper.getPostPrescription(recomId,recomType);
        }
        List<DictVO> salesSelect = iDictService.queryVueList(DictContants.DICT_SALES_SELECTION);
        Map<String, List<DictVO>> selectMap = salesSelect.stream().collect(Collectors.groupingBy(DictVO::getCode));
        postSaleRelatedVOS.stream().forEach(e ->{
            //售后原因
            List<DictVO> selectVOs = selectMap.get(String.valueOf(e.getSalesSelection()));
            if (!CollectionUtils.isEmpty(selectVOs)) {
                e.setSalesReason(selectVOs.get(0).getValue()+";"+e.getSalesReason());
            }
            e.setSalePrice(e.getSalePrice().divide(new BigDecimal(100)));
            e.setReturnPrice(e.getReturnPrice().divide(new BigDecimal(100)));
            e.setShouldRefund(BigDecimalUtil.F2Y(e.getShouldRefund()));
            e.setRealPay(e.getReturnPrice());
            if (Order.RECOM_TYPE_CHINESE == recomType){
                MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(recomId);
                e.setQuantity(e.getQuantity().divide(new BigDecimal(100)));
                e.setReturnQuantity(e.getReturnQuantity().divide(new BigDecimal(100)));
                e.setRealPay(e.getSalePrice().multiply(new BigDecimal(detailVO.getPostsNum())));
            }
        });
        return postSaleRelatedVOS;
    }

    @Override
    @Transactional
    public void cancelDeal(String orderSn, Integer recomType) {
        //售后订单状态是待收货或者待退款的时候取消
        //取消售后单状态
        this.baseMapper.updateDeal(orderSn);
        //取消订单退货状态
        this.baseMapper.updateReturned(orderSn);
        List<RecomTransformVO> msgList = getcorrespond(orderSn,recomType);
        msgList.stream().forEach(e -> {
            //取消完后发送售后取消工单
//            DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.REFUND_TO_CONFIRMED)
//                    .businessId(e.getBusinessId()).build();
//            workOrderMqMsg.setDoctorId(e.getDoctorId());
//            workOrderMqMsg.setPatientId(e.getPatientId());
//            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_expire", 0, workOrderMqMsg);
            RefundToConfirmMqMsg msg = RefundToConfirmMqMsg.builder()
                    .recomSerialNumber(e.getBusinessId())
                    .doctorId(e.getDoctorId())
                    .patientId(e.getPatientId())
                    .build();
            mqMessageHandler.sendMsg(workOrderEventTopic, refundInvalidTag, msg);
            log.info("生成售后取消作废工单：{}", msg);
        });
    }

    @Override
    public List<RecomTransformVO> getcorrespond(String orderSn, Integer recomType) {
        //查询订单处方所对应的医生和患者
        List<RecomTransformVO> msgList = new ArrayList<>();
        if (OtherContants.RECOM_TYPE_JK == recomType) {
            msgList = this.baseMapper.getHealthRecom(orderSn);
        } else if (OtherContants.RECOM_TYPE_XI == recomType) {
            msgList = this.baseMapper.getMedicationRecom(orderSn);
        } else {
            msgList = this.baseMapper.getChineseRecom(orderSn);
        }
        return msgList;
    }

    @Override
    public Map<Long, Integer> getHealthPrescriptionPostSaleStatusInfo(List<Long> healthPrescriptionIds) {
        if (CollectionUtils.isEmpty(healthPrescriptionIds)) {
            return Maps.newHashMap();
        }
        List<Long> distinctIds = healthPrescriptionIds.stream().distinct().collect(Collectors.toList());
        List<HealthPrescriptionPostSaleVO> resultList = this.baseMapper.getHealthPrescriptionPostSaleInfo(distinctIds);
        if (CollectionUtils.isEmpty(resultList)) {
            return Maps.newHashMap();
        }
        return resultList.stream()
                .filter(healthPrescriptionPostSaleVO -> Objects.nonNull(healthPrescriptionPostSaleVO.getSalesStatus()))
                .collect(Collectors.toMap(HealthPrescriptionPostSaleVO::getHealthPrescriptionId, HealthPrescriptionPostSaleVO::getSalesStatus, (v1, v2) -> v1));
    }
}
