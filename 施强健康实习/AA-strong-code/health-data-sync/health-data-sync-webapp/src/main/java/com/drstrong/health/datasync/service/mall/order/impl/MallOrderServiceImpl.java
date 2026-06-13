package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.datasync.dao.mybatis.ehp.BsUserDoctorMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.mongo.MallOrderMongoMapper;
import com.drstrong.health.datasync.model.ehp.entity.BdApprovalProcessEntity;
import com.drstrong.health.datasync.model.ehp.entity.BsUserDoctorEntity;
import com.drstrong.health.datasync.model.ehp.entity.ErpDataRepairRequest;
import com.drstrong.health.datasync.model.ehp.entity.Order;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckResultDTO;
import com.drstrong.health.datasync.model.mall.order.entity.MallOrderDataCheckResultMongoDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderPrescriptionDO;
import com.drstrong.health.datasync.model.mall.order.event.MallOrderDataCheckEvent;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.datasync.model.mall.ware.SkuStockManageEntity;
import com.drstrong.health.datasync.service.data.OrderDataCheckOperationHandler;
import com.drstrong.health.datasync.service.mall.order.IMallOrderService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemService;
import com.drstrong.health.datasync.service.mall.order.IOrderPrescriptionService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderItemService;
import com.drstrong.health.datasync.service.mall.ware.impl.SkuStockManageServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2022/11/16 09:53
 */
@Slf4j
@Service
public class MallOrderServiceImpl implements IMallOrderService {

    @Resource
    OrderMapper orderMapper;

    @Resource
    MallOrderMongoMapper mallOrderMongoMapper;

    @Resource
    OrderDataCheckOperationHandler orderDataCheckOperationHandler;

    @Resource
    IOmsOrderService omsOrderService;

    @Resource
    SkuStockManageServiceImpl skuStockManageService;

    @Resource
    PostSaleOrderService postSaleOrderService;

    @Resource
    IOrderItemService orderItemService;

    @Resource
    IOrderPrescriptionService orderPrescriptionService;

    @Resource
    PostsaleOrderItemService postsaleOrderItemService;

    @Resource
    BsUserDoctorMapper bsUserDoctorMapper;

    /**
     * 异步执行对比的方法
     *
     * @param dataCheckEvent 参数
     * @author liuqiuyi
     * @date 2022/11/28 14:26
     */
    @Override
    @EventListener(classes = {MallOrderDataCheckEvent.class})
    @Async("asyncServiceExecutor")
    public void doDateCheck(MallOrderDataCheckEvent dataCheckEvent) {
        OrderDataCheckRequest source = (OrderDataCheckRequest) dataCheckEvent.getSource();
        String checkResultMongoId = source.getCheckResultMongoId();
        String tableName = source.getTableName();
        List<Long> eOrderIdList = source.getOldOrderIdList();

        log.info("开始执行mallOrder数据对比任务,任务id是:{}", checkResultMongoId);
        // 5.根据找到的 e_orderId,循环进行实时比对
        List<OrderDataCheckResultDTO> totalResult = Lists.newArrayList();
        eOrderIdList.forEach(eOrderId -> {
            OrderDataCheckResultDTO totalOrderDataCheckResult = orderDataCheckOperationHandler.doCheckDataTotal(checkResultMongoId, tableName, eOrderId);
            if (ObjectUtil.isNotNull(totalOrderDataCheckResult)) {
                if (log.isDebugEnabled()) {
                    log.debug("老订单id:{},{}的总条数比对结果为:{}", eOrderId, tableName, JSONUtil.toJsonStr(totalOrderDataCheckResult));
                }
                totalResult.add(totalOrderDataCheckResult);
                return;
            }
            List<OrderDataCheckResultDTO> result = orderDataCheckOperationHandler.doCheckData(checkResultMongoId, tableName, eOrderId);
            if (CollectionUtil.isNotEmpty(result)) {
                if (log.isDebugEnabled()) {
                    log.debug("老订单id:{},{}的详细数据比对结果为:{}", eOrderId, tableName, JSONUtil.toJsonStr(result));
                }
                totalResult.addAll(result);
            }
        });
        mallOrderMongoMapper.updateById(checkResultMongoId, totalResult, MallOrderDataCheckResultMongoDO.SUCCESS);
        log.info("执行mallOrder数据对比任务完成,任务id是:{}", checkResultMongoId);
    }

    /**
     * 执行数据对比
     *
     * @param orderDataCheckRequest 数据对比入参
     * @return 任务 id
     * @author liuqiuyi
     * @date 2022/11/28 14:25
     */
    @Override
    public String checkOrderInfo(OrderDataCheckRequest orderDataCheckRequest) {
        // 1.校验入参
        List<Long> eOrderIdList = checkParamAndBuildOrderInfo(orderDataCheckRequest);
        // 2.保存校验任务
        MallOrderDataCheckResultMongoDO checkResultMongoDO = MallOrderDataCheckResultMongoDO.buildDefaultDO(orderDataCheckRequest);
        String checkResultMongoId = checkResultMongoDO.getId().toString();
        mallOrderMongoMapper.saveTask(checkResultMongoDO);
        // 3.异步执行
        orderDataCheckRequest.setOldOrderIdList(eOrderIdList);
        orderDataCheckRequest.setCheckResultMongoId(checkResultMongoId);
        SpringUtil.getBean(IMallOrderService.class).doDateCheck(new MallOrderDataCheckEvent(orderDataCheckRequest));
        return checkResultMongoId;
    }

    /**
     * 删除迁移的数据
     *
     * @param orderDataCheckRequest
     * @author liuqiuyi
     * @date 2022/11/30 16:24
     */
    @Override
    public void deleteMoveData(OrderDataCheckRequest orderDataCheckRequest) {
        // 1.校验要操作的表是否存在
        orderDataCheckOperationHandler.checkOperationIsExist(orderDataCheckRequest.getTableName());
        List<OmsOrderDO> omsOrderDOList = omsOrderService.queryWesternOrder(orderDataCheckRequest);
        if (CollectionUtil.isEmpty(omsOrderDOList)) {
            log.info("未找到需要删除的数据!参数为:{}", JSONUtil.toJsonStr(orderDataCheckRequest));
            return;
        }
        // 2.循环处理
        List<String> orderSnList = omsOrderDOList.stream().map(OmsOrderDO::getOrderSn).collect(Collectors.toList());
        List<List<String>> allOrderSnList = Lists.partition(orderSnList, 5000);
        allOrderSnList.forEach(orderSns -> orderDataCheckOperationHandler.doDeletedData(orderDataCheckRequest.getTableName(), orderSns, orderDataCheckRequest.getDeleteType()));
    }

    private List<Long> checkParamAndBuildOrderInfo(OrderDataCheckRequest orderDataCheckRequest) {
        // 1.校验要操作的表是否存在
        orderDataCheckOperationHandler.checkOperationIsExist(orderDataCheckRequest.getTableName());
        // 2.优先取传入的 id
        if (CollectionUtil.isNotEmpty(orderDataCheckRequest.getOldOrderIdList())) {
            List<Long> eOrderIdList = orderDataCheckRequest.getOldOrderIdList();
            List<Order> orderDOList = orderMapper.selectBatchIds(eOrderIdList);
            if (CollectionUtil.isEmpty(orderDOList) || ObjectUtil.notEqual(orderDOList.size(), eOrderIdList.size())) {
                throw new BusinessException("有id在e_order中不存在,请检查传参中的id字段!!");
            }
            return eOrderIdList;
        }

        // 3.设置默认的开始时间,默认前 15 天
        if (ObjectUtil.isNotNull(orderDataCheckRequest) && ObjectUtil.isNull(orderDataCheckRequest.getStartTime()) && ObjectUtil.isNull(orderDataCheckRequest.getEndTime())) {
            LocalDateTime startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().minusDays(15L));
            orderDataCheckRequest.setStartTime(startTime);
        }
        // 4.按条件查询老的订单id
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .ge(ObjectUtil.isNotEmpty(orderDataCheckRequest.getStartTime()), Order::getCreatedAt, orderDataCheckRequest.getStartTime())
                .le(ObjectUtil.isNotEmpty(orderDataCheckRequest.getEndTime()), Order::getCreatedAt, orderDataCheckRequest.getEndTime())
                .eq(Order::getRecomType, 1)
                .select(Order::getId);

        List<Order> orderList = orderMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(orderList)) {
            throw new BusinessException("未找到符合要求的e_order数据,不进行新表的数据校验");
        }
        return orderList.stream().map(Order::getId).collect(Collectors.toList());
    }

    /**
     * 订单 sku 占用库存校准
     *
     * @author liuqiuyi
     * @date 2024/2/7 15:56
     */
    @Override
    public void orderStockVerify() {
        // 1.获取 待支付 或 待发货 的订单 skuCode，这部分数据就是要校准的
        Set<String> skuCodes = omsOrderService.queryNeedSyncSkuCode();
        if (CollectionUtil.isEmpty(skuCodes)) {
            log.info("未找到需要处理库存数据的sku");
            return;
        }
        // 最终更新的结果集
        Map<String, SkuStockManageEntity> updateResultMap = Maps.newHashMapWithExpectedSize(skuCodes.size());
        skuCodes.forEach(skuCode -> {
            // 2.查询sku的预占库存数
            Map<Long, Long> supplierIdWillQuantityMap = omsOrderService.queryWillQuantity(skuCode);
            // 3.查询sku的占用库存数
            Map<Long, Long> supplierIdTakeUpQuantityMap = omsOrderService.queryTakeUpQuantity(skuCode);
            buildSkuStock(skuCode, updateResultMap, supplierIdWillQuantityMap, supplierIdTakeUpQuantityMap);
        });
        if (CollectionUtil.isEmpty(updateResultMap)) {
            log.info("未查询到sku的占用和预占信息,不处理");
            return;
        }
        // 4.更新 sku 的库存数
        List<List<SkuStockManageEntity>> splitAllList = CollectionUtil.split(updateResultMap.values(), 200);
        splitAllList.forEach(skuStockManageList -> skuStockManageService.updateSkuStock(skuStockManageList));
    }

    private void buildSkuStock(String skuCode,
                               Map<String, SkuStockManageEntity> updateResultMap,
                               Map<Long, Long> supplierIdWillQuantityMap,
                               Map<Long, Long> supplierIdTakeUpQuantityMap) {

        if (CollectionUtil.isNotEmpty(supplierIdWillQuantityMap)) {
            supplierIdWillQuantityMap.forEach((supplierId, willQuantity) -> {
                String uniqueKey = supplierId + "_" + skuCode;
                if (updateResultMap.containsKey(uniqueKey)) {
                    updateResultMap.get(uniqueKey).setWillQuantity(willQuantity);
                } else {
                    SkuStockManageEntity skuStockManageEntity = SkuStockManageEntity.builder()
                            .supplierId(supplierId)
                            .skuCode(skuCode)
                            .build();
                    updateResultMap.put(uniqueKey, skuStockManageEntity);
                }
            });
        }
        if (CollectionUtil.isNotEmpty(supplierIdTakeUpQuantityMap)) {
            supplierIdTakeUpQuantityMap.forEach((supplierId, takeUpQuantity) -> {
                String uniqueKey = supplierId + "_" + skuCode;
                if (updateResultMap.containsKey(uniqueKey)) {
                    updateResultMap.get(uniqueKey).setTakeUpQuantity(takeUpQuantity);
                } else {
                    SkuStockManageEntity skuStockManageEntity = SkuStockManageEntity.builder()
                            .supplierId(supplierId)
                            .skuCode(skuCode)
                            .build();
                    updateResultMap.put(uniqueKey, skuStockManageEntity);
                }
            });
        }
    }

    /**
     * 20250613 协定方售后明细异常数据处理
     * https://txnbzwmryle.feishu.cn/wiki/MfgFwIVNli882wkTmoscawz8nXb?docs_banner_login=
     *
     * @param mallPostSaleSnList
     * @author liuqiuyi
     * @date 2025/6/13 10:18
     */
    @Override
    public void repairPostSaleOrderItem(Set<String> mallPostSaleSnList) {
        if (CollectionUtil.isEmpty(mallPostSaleSnList)) {
            log.info("修复协定方数据参数为空，不处理");
            return;
        }
        // 1.根据售后单查询售后单主表
        Map<String, PostsaleOrderDO> postSaleSnPostsaleOrderDoMap = postSaleOrderService.listByPostSaleSns(mallPostSaleSnList).stream().collect(Collectors.toMap(PostsaleOrderDO::getPostsaleSn, dto -> dto, (v1, v2) -> v1));
        if (CollectionUtil.isEmpty(postSaleSnPostsaleOrderDoMap)) {
            return;
        }
        // 2.查询order_item
        Set<String> orderSnList = postSaleSnPostsaleOrderDoMap.values().stream().map(PostsaleOrderDO::getOrderSn).collect(Collectors.toSet());
        List<OmsOrderItemDO> orderItemServiceByOrderSnList = orderItemService.getByOrderSnList(orderSnList);
        Map<String, List<OmsOrderItemDO>> orderSnOrderItemDoListMap = orderItemServiceByOrderSnList.stream().collect(Collectors.groupingBy(OmsOrderItemDO::getOrderSn));
        // 查询处方编号
        Set<Long> businessIds = orderItemServiceByOrderSnList.stream().map(OmsOrderItemDO::getBusinessId).collect(Collectors.toSet());
        Map<Long, String> businessIdSnMap = orderPrescriptionService.listByBusinessIds(businessIds, 21).stream().collect(Collectors.toMap(OrderPrescriptionDO::getBusinessId, OrderPrescriptionDO::getBusinessSn, (v1, v2) -> v1));
        // 3.补充数据
        List<PostsaleOrderItemDO> postsaleOrderItemDoList = Lists.newArrayList();
        postSaleSnPostsaleOrderDoMap.forEach((postSaleSn, postsaleOrderDO) -> {
            // 获取订单sku明细
            List<OmsOrderItemDO> omsOrderItemDoList = orderSnOrderItemDoListMap.get(postsaleOrderDO.getOrderSn());
            if (CollectionUtil.isEmpty(omsOrderItemDoList)) {
                return;
            }
            for (OmsOrderItemDO omsOrderItemDO : omsOrderItemDoList) {
                PostsaleOrderItemDO postsaleOrderItemDO = new PostsaleOrderItemDO();
                postsaleOrderItemDO.setPostsaleId(postsaleOrderDO.getId());
                postsaleOrderItemDO.setSkuId(omsOrderItemDO.getSkuId());
                postsaleOrderItemDO.setSkuName(omsOrderItemDO.getSkuName());
                postsaleOrderItemDO.setSkuCode(omsOrderItemDO.getSkuCode());
                postsaleOrderItemDO.setProductType(omsOrderItemDO.getProductType());
                postsaleOrderItemDO.setBuyWay(omsOrderItemDO.getBuyWay());
                postsaleOrderItemDO.setBuyQuantity(new BigDecimal(omsOrderItemDO.getQuantity()));
                postsaleOrderItemDO.setReturnQuantity(new BigDecimal(omsOrderItemDO.getQuantity()));
                postsaleOrderItemDO.setSalePrice(0);
                postsaleOrderItemDO.setRealAmount(0);
                postsaleOrderItemDO.setReturnShould(0);
                postsaleOrderItemDO.setReturnPrice(0);
                postsaleOrderItemDO.setBusinessId(omsOrderItemDO.getBusinessId());
                postsaleOrderItemDO.setBusinessType(21);
                postsaleOrderItemDO.setBusinessSn(businessIdSnMap.get(omsOrderItemDO.getBusinessId()));
                postsaleOrderItemDO.setCreatedBy(postsaleOrderDO.getCreatedBy());
                postsaleOrderItemDO.setCreatedAt(postsaleOrderDO.getCreatedAt());
                postsaleOrderItemDO.setChangedBy(postsaleOrderDO.getChangedBy());
                postsaleOrderItemDO.setChangedAt(postsaleOrderDO.getChangedAt());
                postsaleOrderItemDO.setPostsaleSn(postsaleOrderDO.getPostsaleSn());
                postsaleOrderItemDoList.add(postsaleOrderItemDO);
            }
        });
        // 保存修复的数据
        postsaleOrderItemService.saveBatch(postsaleOrderItemDoList);
        Set<String> savePostSaleSns = postsaleOrderItemDoList.stream().map(PostsaleOrderItemDO::getPostsaleSn).collect(Collectors.toSet());
        log.info("数据修复完成，插入的售后单编号为：{}", savePostSaleSns);
    }

    /**
     * 20250630 erp 数据修复
     *
     * @author liuqiuyi
     * @date 2025/6/30 21:32
     */
    @Override
    public void erpDataRepair(List<ErpDataRepairRequest> erpDataRepairRequestList) {
        if (CollectionUtil.isEmpty(erpDataRepairRequestList)) {
            return;
        }
        for (ErpDataRepairRequest erpDataRepairRequest : erpDataRepairRequestList) {
            // 1.查询bd_approval_process表
            Long businessId = erpDataRepairRequest.getBusinessId();
            BdApprovalProcessEntity bdApprovalProcessEntity = bsUserDoctorMapper.selectBdApprovalProcessById(businessId);
            if (ObjectUtil.isNull(bdApprovalProcessEntity)) {
                log.error("根据id未获取到BdApprovalProcess数据，参数为：{}", businessId);
                continue;
            }
            // 2.查询新老bd的id
            Long oldBsUserId = null;
            if (StrUtil.isNotBlank(bdApprovalProcessEntity.getOldErpId())) {
                oldBsUserId = bsUserDoctorMapper.selectIdByErpId(bdApprovalProcessEntity.getOldErpId());
            }
            Long newBsUserId = bsUserDoctorMapper.selectIdByErpId(bdApprovalProcessEntity.getNewErpId());
            // 3.如果老的erp为空，新的erpId有值，说明是新绑定医生，无需处理老数据，直接修改时间即可
            if (ObjectUtil.isNull(oldBsUserId)) {
                List<Long> doctorIds = Lists.newArrayList(bdApprovalProcessEntity.getDoctorId().split(",")).stream().map(Long::valueOf).collect(Collectors.toList());
                doctorIds.forEach(doctorId -> {
                    BsUserDoctorEntity bsUserDoctorEntity = bsUserDoctorMapper.selectByDoctorAndBusinessId(doctorId, newBsUserId);
                    if (ObjectUtil.isNull(bsUserDoctorEntity)) {
                        log.error("BD和医生新绑定，未找到要修复的数据，医生Id为：{},Bd的ID为：{},BdApprovalProcess的ID为：{}", doctorId, newBsUserId, businessId);
                        return;
                    }
                    log.info("[备份]BD和医生新绑定，原始数据为：{}", JSONUtil.toJsonStr(bsUserDoctorEntity));
                    // 更新时间
                    bsUserDoctorEntity.setCreatedAt(DateUtil.parseStrToDateTime(erpDataRepairRequest.getUpdateTime()));
                    bsUserDoctorMapper.updateById(bsUserDoctorEntity);
                });
            } else {
                List<Long> doctorIds = Lists.newArrayList(bdApprovalProcessEntity.getDoctorId().split(",")).stream().map(Long::valueOf).collect(Collectors.toList());
                for (Long doctorId : doctorIds) {
                    // 4.新老erpId都有值，换绑场景
                    BsUserDoctorEntity bsUserDoctorEntity = bsUserDoctorMapper.selectDisabledRelation(doctorId, oldBsUserId);
                    if (ObjectUtil.isNull(bsUserDoctorEntity)) {
                        log.error("BD和医生换绑，未找到要修复的老数据，医生Id为：{},Bd的ID为：{},BdApprovalProcess的ID为：{}", doctorId, oldBsUserId, businessId);
                        continue;
                    }
                    log.info("[备份]BD和医生已存在绑定，原始数据为：{}", JSONUtil.toJsonStr(bsUserDoctorEntity));
                    // 更新老数据的修改时间
                    bsUserDoctorEntity.setChangedAt(DateUtil.parseStrToDateTime(erpDataRepairRequest.getUpdateTime()));
                    bsUserDoctorMapper.updateById(bsUserDoctorEntity);

                    // 更新新数据的创建时间
                    BsUserDoctorEntity newBsUserDoctorEntity = bsUserDoctorMapper.selectStatusDisabledRelation(doctorId, newBsUserId);
                    if (ObjectUtil.isNull(newBsUserDoctorEntity)) {
                        log.error("BD和医生换绑，未找到要修复的新数据，医生Id为：{},Bd的ID为：{},BdApprovalProcess的ID为：{}", doctorId, newBsUserId, businessId);
                        continue;
                    }
                    log.info("[备份]BD和医生已存在绑定，新绑定的数据为：{}", JSONUtil.toJsonStr(newBsUserDoctorEntity));
                    newBsUserDoctorEntity.setCreatedAt(DateUtil.parseStrToDateTime(erpDataRepairRequest.getUpdateTime()));
                    bsUserDoctorMapper.updateById(newBsUserDoctorEntity);
                }
            }
        }
    }
}
