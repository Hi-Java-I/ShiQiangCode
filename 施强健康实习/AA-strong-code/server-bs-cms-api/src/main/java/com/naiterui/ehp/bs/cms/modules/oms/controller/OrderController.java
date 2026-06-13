package com.naiterui.ehp.bs.cms.modules.oms.controller;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.enums.CmsPageOrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.model.vo.CmsOrderInfoVO;
import com.drstrong.health.order.model.vo.OrderAuditControlVO;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.IOrderAuditControlFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.feign.IOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.feign.IOrderNewFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.service.IOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorExcelVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 订单管理
 */
@Slf4j
@Validated
@Api(tags = "订单管理")
@RestController
@RequestMapping("oms/order")
public class OrderController extends AbstractController {

    @Autowired
    private IOrderService orderService;
    @Autowired
    private IOrderFeignClient orderFeignClient;
    @Autowired
    private IOrderNewFeignClient orderNewFeignClient;

    @Resource
    private IOrderAuditControlFeignClient orderAuditControlFeignClient;

    @Resource
    private Order2CmsRemoteApi order2CmsRemoteApi;

    /**
     * 订单列表
     */
    @GetMapping("/list")
    @ApiOperation("药品订单列表")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<PageVO<OrderVO2>> list(PageParamsVO pageParamsVO, OrderVO order) throws BusinessException {
        log.info("药品订单列表 请求参数：order = {}", order);
        PageVO<OrderVO2> page = this.orderService.queryPage2(pageParamsVO, order);
        return ResponseEntity.ok(page);
    }

    @ApiOperation("处方审核-药品订单列表")
    @GetMapping("/queryOrderListByRecomId")
    public Result<List<CmsOrderInfoVO>> queryOrderListByRecomId(@RequestParam("recomId") Long recomId) {
        return order2CmsRemoteApi.queryOrderListByRecomId(recomId);
    }

    /**
     * 处方审核-药品订单
     */
    @Deprecated
    @GetMapping("/medicine-list")
    @ApiOperation("处方审核-药品订单列表")
    public ResponseEntity<List<OrderVO2>> medicineList(@RequestParam("recomId") Long recomId) throws BusinessException {
        PageVO<OrderVO2> page = this.orderService.queryMedicinePage(recomId);
        List<OrderVO2> orderVOList = page.getList();
        if (CollectionUtils.isEmpty(orderVOList)) {
            // 中药房一期兼容,根据处方 id 查询商城订单信息
            orderVOList = orderService.queryMallOrderByRecomId(recomId);
        }
        //配置是否为b2c订单
        if (CollectionUtils.isNotEmpty(orderVOList)) {
            orderVOList.forEach(i -> {
                i.setOldOrderFlag(OrderTypeEnum.checkB2cOrder(i.getOrderSn()));
                CmsPageOrderStatusEnum cmsPageOrderStatusEnum = i.getOldOrderFlag() ? CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByB2cOrderEnumCode(i.getOrderSubStatusCode())
                        : CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(i.getOrderSubStatusCode());
                if (Objects.nonNull(cmsPageOrderStatusEnum)) {
                    i.setOrderSubStatusCode(cmsPageOrderStatusEnum.getCode());
                    i.setOrderSubStatusCodeName(cmsPageOrderStatusEnum.getName());
                }
            });
        }
        return ResponseEntity.ok(orderVOList);
    }

    /**
     * 商品列表
     */
    @GetMapping("/commodityList")
    @ApiOperation("商品订单列表")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<PageVO<OrderVO2>> commodityList(PageParamsVO pageParamsVO, OrderVO order) {
        log.info("商品订单列表 请求参数：order = {}", order);
        PageVO<OrderVO2> page = this.orderService.queryCommodityPage2(pageParamsVO, order);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/details/{orderId}")
    @ApiOperation("订单详情")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<OrderVO> details(@PathVariable("orderId") Long orderId) {
        OrderVO order = this.orderService.getOrderDetails(orderId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/commodityDetails/{orderId}")
    @ApiOperation("商品订单详情")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<OrderVO> commodityDetails(@PathVariable("orderId") Long orderId) {
        OrderVO order = this.orderService.getCommodityDetails(orderId);
        return ResponseEntity.ok(order);
    }

    @SysLog("订单审核")
    @PostMapping("/audit")
    @ApiOperation("订单审核")
    @PreAuthorize("hasPermission(authenticated,'oms:order:audit')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderIds", value = "订单ID数组", dataType = "Long", paramType = "body", required = true),
    })
    public ResponseEntity audit(@RequestBody Set<Long> orderIds) throws BusinessException {
        log.info("订单审核 orderIds:{} ", orderIds);
        this.orderFeignClient.audit(orderIds);
        return ResponseEntity.ok();
    }

    @SysLog("取消订单")
    @ApiOperation("取消订单")
    @PreAuthorize("hasPermission(authenticated,'oms:order:cancel')")
    @PostMapping("/cancel")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderIds", value = "订单ID数组", dataType = "Long", paramType = "body", required = true),
    })
    public ResponseEntity cancel(@RequestBody Set<Long> orderIds) throws BusinessException {
        log.info("取消订单 orderIds:{} ", orderIds);
        this.orderFeignClient.cancel(orderIds);
        return ResponseEntity.ok();
    }

    @SysLog("退货成功")
            @ApiOperation("退货成功")
            @PreAuthorize("hasPermission(authenticated,'oms:order:cancel')")
            @PostMapping("/returnSuccess")
            @ApiImplicitParams({
            @ApiImplicitParam(name = "orderIds", value = "订单ID数组", dataType = "Long", paramType = "body", required = true),
    })
    public ResponseEntity returnSuccess(@RequestBody Set<Long> orderIds) throws BusinessException {
        log.info("退货成功 orderIds:{} ", orderIds);
        this.orderFeignClient.returnSuccess(orderIds);
        return ResponseEntity.ok();
    }

    @SysLog("修改订单")
    @ApiOperation("修改订单")
    @PreAuthorize("hasPermission(authenticated,'oms:order:cancel')")
    @PostMapping
    public ResponseEntity update(@RequestBody UpdateOrderVO updateOrderVO) throws BusinessException {
        log.info("修改订单 updateOrderVO:{} ", updateOrderVO);
        orderFeignClient.update(updateOrderVO);
        return ResponseEntity.ok();
    }

    /**
     * 商品信息
     */

    @ApiOperation("获取统计数据")
    @GetMapping("/statistical")
    @PreAuthorize("hasPermission(authenticated,'oms:order:statistical')")
    public ResponseEntity<List<StatisticalVO>> statistical(PageParamsVO pageParamsVO, OrderVO order) {
        log.info("获取统计数据 请求参数：order = {}", order);
        List<StatisticalVO> list = this.orderService.getStatisticalVO(pageParamsVO, order);
        return ResponseEntity.ok(list);
    }

    @ApiOperation("导出订单")
    @GetMapping("/exportOrderData")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public void exportOrderData(PageParamsVO pageParamsVO,OrderVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("导出订单 请求参数：order = {}", order);
        orderService.exportOrderData(pageParamsVO,order,request,response);
    }

    @ApiOperation("导出商品订单")
    @GetMapping("/exportCommodityData")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public void exportCommodityData(PageParamsVO pageParamsVO,OrderVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("导出商品订单 请求参数：order = {}", order);
        orderService.exportCommodityData(pageParamsVO,order,request,response);
    }

    @ApiOperation("获取所有的内部药房和三方药店")
    @GetMapping("/getWarehouseAndPharmacy")
    public ResponseEntity<List<WarehouseAndPharmacyVO>> getWarehouseAndPharmacy() {
        return ResponseEntity.ok(orderService.getWarehouseAndPharmacy());
    }

    /**
     * 废弃,统一使用 com.naiterui.ehp.bs.cms.modules.oms.controller.OrderController#newImport(org.springframework.web.multipart.MultipartFile, java.lang.Integer)
     * @author liuqiuyi
     * @date 2023/11/15 11:00
     */
    @Deprecated
    @ApiOperation("导入中药处方订单物流信息")
    @PostMapping("/importChineseMedicineDelivery")
    @PreAuthorize("hasPermission(authenticated,'oms:order:importChineseMedicineDelivery')")
    public ResponseEntity<ChineseMedicineDeliveryResultVO> excel(@NotNull(message = "上传文件不能为null") MultipartFile file,@RequestParam("pharmacy") Integer pharmacy,@RequestParam("pharmacyName") String pharmacyName) throws BusinessException {

        checkImportFile(file);

        List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryList = orderService.importChineseMedicineDelivery(file);

        List<ChineseMedicineDeliveryErrorVO> chineseMedicineDeliveryErrorVOS = null;
        if (CollectionUtils.isNotEmpty(chineseMedicineDeliveryList)) {
            if (chineseMedicineDeliveryList.size() > 1000) {
                throw new BusinessException("最多只能导入1000行数据");
            }
            // 远程调用b2c处理
            log.info("chineseMedicineDeliveryList:{}", chineseMedicineDeliveryList);
            chineseMedicineDeliveryErrorVOS = orderFeignClient.updateChineseOrderDelivery(chineseMedicineDeliveryList,pharmacy,pharmacyName);
            log.info("chineseMedicineDeliveryErrorVOS:{}", chineseMedicineDeliveryErrorVOS);
        }

        ChineseMedicineDeliveryResultVO resultVO = new ChineseMedicineDeliveryResultVO();
        resultVO.setErrorVOList(chineseMedicineDeliveryErrorVOS);
        resultVO.setFailNum(CollectionUtils.isEmpty(chineseMedicineDeliveryErrorVOS) ? 0 : chineseMedicineDeliveryErrorVOS.size());
        resultVO.setSuccessNum(chineseMedicineDeliveryList.size() - resultVO.getFailNum());

        return ResponseEntity.ok(resultVO);
    }

    @ApiOperation("导入新中药处方订单物流信息")
    @PostMapping("/importNewChineseMedicineDelivery")
    @PreAuthorize("hasPermission(authenticated,'oms:order:importNewChineseMedicineDelivery')")
    public ResponseEntity<ChineseMedicineDeliveryResultVO> newImport(@NotNull(message = "上传文件不能为null") MultipartFile file,@RequestParam("supplier") Integer supplier) throws BusinessException {

        checkImportFile(file);

        List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryList = orderService.importChineseMedicineDelivery(file);

        List<ChineseMedicineDeliveryErrorVO> chineseMedicineDeliveryErrorVOS = null;
        if (CollectionUtils.isNotEmpty(chineseMedicineDeliveryList)) {
            if (chineseMedicineDeliveryList.size() > 1000) {
                throw new BusinessException("最多只能导入1000行数据");
            }
            // 远程调用order处理
            ResultVO<List<ChineseMedicineDeliveryErrorVO>> resultVO = orderNewFeignClient.updateNewChineseOrderDelivery(chineseMedicineDeliveryList, supplier);
            if(resultVO.isSuccess()){
                chineseMedicineDeliveryErrorVOS = resultVO.getData();
            }else {
                return ResponseEntity.error(resultVO.getMsg());
            }
            log.info("newChineseMedicineDeliveryErrorVOS:{}", chineseMedicineDeliveryErrorVOS);
        }

        ChineseMedicineDeliveryResultVO resultVO = new ChineseMedicineDeliveryResultVO();
        resultVO.setErrorVOList(chineseMedicineDeliveryErrorVOS);
        resultVO.setFailNum(CollectionUtils.isEmpty(chineseMedicineDeliveryErrorVOS) ? 0 : chineseMedicineDeliveryErrorVOS.size());
        resultVO.setSuccessNum(chineseMedicineDeliveryList.size() - resultVO.getFailNum());

        return ResponseEntity.ok(resultVO);
    }

    @ApiOperation("订单审核控制")
    @PostMapping("/audit/control")
    @PreAuthorize("hasPermission(authenticated,'oms:order:audit:control')")
    public ResponseEntity<Void> auditControl(@RequestBody OrderAuditControlVO orderAuditControlVO) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        orderAuditControlVO.setOperator(userId);
        ResultVO<Void> resultVO = orderAuditControlFeignClient.auditControl(orderAuditControlVO);
        if(resultVO.isSuccess()){
            return ResponseEntity.ok();
        }
        return ResponseEntity.error(resultVO.getMsg());
    }

    private void checkImportFile(MultipartFile file) throws BusinessException {
        String filename = file.getOriginalFilename();
        if (Objects.nonNull(filename) && !filename.endsWith("xls") && !filename.endsWith("xlsx")) {
            throw new BusinessException("文件不是excel文件");
        }
        long fileSize = file.getSize();
        if (fileSize > 20 * 1024 * 1024) {
            throw new BusinessException("文件大小超过20M");
        }
    }

    @GetMapping("/getChineseMedicineDeliveryExcelTemplate")
    @ApiOperation("导入模板下载")
    public void getChineseMedicineDeliveryExcelTemplate(HttpServletResponse response, HttpServletRequest request) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("excel/chinese_medicine_delivery-template.xlsx");
            EasyExcel.write(response.getOutputStream(), RepresentBindDoctorExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
           log.error(e.getMessage());
        }
    }
}
