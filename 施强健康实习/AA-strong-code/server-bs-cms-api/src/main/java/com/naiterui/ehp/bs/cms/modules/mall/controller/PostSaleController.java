package com.naiterui.ehp.bs.cms.modules.mall.controller;

import com.naiterui.ehp.bp.bo.payment.NotifyBusinessRefundBO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.exception.StockServiceException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.mall.feign.IPostSaleOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.mall.service.IPostSaleOrderService;
import com.naiterui.ehp.bs.cms.modules.mall.vo.*;
import com.naiterui.ehp.bs.cms.modules.oms.dto.SalesReasonDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;

@Slf4j
@Validated
@Api(tags = "售后订单")
@RestController
@RequestMapping("postsale/order")
public class PostSaleController {

    @Autowired
    private IPostSaleOrderService postSaleService;
    @Autowired
    private IPostSaleOrderFeignClient postSaleOrderFeignClient;
    @Deprecated
    @GetMapping("/prescriplist")
    @ApiOperation("处方对应订单列表")
    public ResponseEntity<List<OrderInfoVO>> prescriptList(Long recomId,Integer recomType) {
        log.info("处方对应订单列表 prescriptList:{}{} ", recomId,recomType);
        List<OrderInfoVO> page =  this.postSaleService.prescriptList(recomId,recomType);
        return ResponseEntity.ok(page);
    }
    @Deprecated
    @GetMapping("/prescripsales")
    @ApiOperation("处方对应售后列表")
    public ResponseEntity<List<PostSaleRelatedVO>> prescripSalesList(Long recomId, Integer recomType) {
        log.info("处方对应售后列表 prescripSalesList:{}{} ", recomId,recomType);
        List<PostSaleRelatedVO> page =  this.postSaleService.prescripSalesList(recomId,recomType);
        return ResponseEntity.ok(page);
    }
    /**
     * 列表
     */
    @GetMapping("/list")
    @ApiOperation("售后订单列表")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:list')")
    public ResponseEntity<com.naiterui.ehp.bs.cms.common.utils.PageVO<PostSaleVO>> list(PageParamsVO pageParamsVO, PostSaleVO order) {
        PageVO<PostSaleVO> page =  this.postSaleService.queryPage(pageParamsVO, order);
        return ResponseEntity.ok(page);
    }

    /**
     * 根据原订单编号查询对应售后信息
     * @param orderSn
     * @return
     */
    @GetMapping("/details/{orderSn}")
    @ApiOperation("商品/药品订单里展示售后信息")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:list')")
    public ResponseEntity<PostSaleVO> details(@PathVariable("orderSn") String orderSn) throws BusinessException {
        PostSaleVO order = this.postSaleService.getOrderDetails(orderSn);
        return ResponseEntity.ok(order);
    }
    /**
     * 是否确认收货，判断是否是海南桐庐仓库，是的话，查询库里是否已更新货物数量，如果已更新 且
     * 退货数量与到货合格产品数量一致，直接到待退款环节，否则展示明细
     * 不是的话显示退货明细confirmReceipt(Long salesId , String operator)
     * @return
     */
    @SysLog("中宝系统是否确认收货")
    @GetMapping("/confirmReceipt/{saleId}")
    @ApiOperation("中宝系统是否确认收货：确认收货失败-13080322")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:confirmReceipt')")
    public ResponseEntity<ZBConfirm> confirmReceipt(@PathVariable("saleId") Long salesId, @RequestParam("operator")String operator) {
        ZBConfirm isConfirm =this.postSaleOrderFeignClient.confirmReceipt( salesId ,  operator);
       return ResponseEntity.ok(isConfirm);
    }
    @Deprecated
    @GetMapping("/getcorrespond")
    @ApiOperation("根据订单号获取对应处方编号")
    public ResponseEntity<List<RecomTransformVO>> getcorrespond(@RequestParam("orderSn") String orderSn, @RequestParam("recomType")Integer recomType) {
        List<RecomTransformVO> recomList =this.postSaleService.getcorrespond( orderSn ,  recomType);
        return ResponseEntity.ok(recomList);
    }
    /**
     * 根据销售id查询对应售后详情
     */
    @GetMapping("/postSaleDetails/{saleId}")
    @ApiOperation("商品/药品订单里展示售后信息")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:list')")
    public ResponseEntity<PostSaleVO> postSaleDetails(@PathVariable("saleId") Long saleId) throws BusinessException {
        PostSaleVO order =   this.postSaleService.getPostSaleDetails(saleId);
        return ResponseEntity.ok(order);
    }

    /**
     * 确认退款，修改价格后
     * 处理售后订单最后打款流程， 更新数据库,并调用支付接口
     * @param updateOrder
     * @return
     * @throws BusinessException
     */
    @SysLog("售后订单退款")
    @PostMapping("/refundOrder")
    @ApiOperation("售后订单退款")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:refundOrder')")
    public ResponseEntity<NotifyBusinessRefundBO> refundOrder(@RequestBody PostSaleVO updateOrder,@RequestParam("operator")String operator) throws Exception {
        log.info("售后订单退款 updateOrder:{} ", updateOrder);
        this.postSaleOrderFeignClient.refundOrder(updateOrder,operator);
        NotifyBusinessRefundBO refundBO =  this.postSaleService.tiggerReFund(updateOrder);
        return ResponseEntity.ok(refundBO);
    }
    /**
     * @param updateOrder
     * @return
     * @throws BusinessException
     */
    @SysLog("售后订单轮询退款状态")
    @PostMapping("/tiggerReFund")
    @ApiOperation("轮询退款状态,退款状态(1：待退款，2：已退款，3：退款失败，4：退款处理中)")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:refundOrder')")
    public ResponseEntity<NotifyBusinessRefundBO> tiggerReFund(@RequestBody PostSaleVO updateOrder,@RequestParam("operator")String operator) throws Exception {
        log.info("售后订单轮询退款状态 updateOrder:{} ", updateOrder);
        NotifyBusinessRefundBO refundBO =  this.postSaleService.tiggerReFund(updateOrder);
        return ResponseEntity.ok(refundBO);
    }
    /**
     * 确认退款，修改价格后
     * 处理售后订单最后打款流程， 更新数据库,并调用支付接口
     * @param orderId
     * @return
     * @throws BusinessException
     */
    @SysLog("审核前退款请求接口")
    @PostMapping("/cancelRefund/{orderId}")
    @ApiOperation("审核前退款请求接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "orderId", value = "订单id", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "operator", value = "操作人", dataType = "String")
    })
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:cancelRefund')")
    public ResponseEntity cancelRefund(@PathVariable("orderId") Long orderId,
                                       @RequestParam("operator") String operator,
                                       @Validated @RequestBody SalesReasonDTO dto) throws Exception {
        log.info("售后订单退款 orderIds:{} ", orderId);
        this.postSaleOrderFeignClient.cancelRefund(orderId, operator, dto);
        return ResponseEntity.ok();
    }
    /**
     * 处理新增售后订单数据的一系列操作，针对编辑添加修改售后数据更新数据库,并同步修改订单数据
     * @return
     * @throws BusinessException
     */
    @SysLog("售后订单修改")
    @PostMapping("/update")
    @ApiOperation("售后订单修改")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:update')")
    public ResponseEntity<String> update(@RequestBody PostSaleVO postSaleVO ,@RequestParam("operator") String operator) throws BusinessException, StockServiceException {
        log.info("售后订单修改 postSaleVO:{} ", postSaleVO);
        PostSaleVO saleVO=this.postSaleService.processImages(postSaleVO);
        operator="修改金额"+operator;
        String msg =  this.postSaleOrderFeignClient.updateOrder(saleVO,operator);
        return ResponseEntity.ok(msg);
    }
    /**
     * 处理确认收货修改明细
     * @return
     * @throws BusinessException
     */
    @SysLog("确认收货修改明细")
    @PostMapping("/ReceivUpdate")
    @ApiOperation("确认收货修改明细")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:ReceivUpdate')")
    public ResponseEntity<String> receivUpdate(@RequestBody PostSaleVO postSaleVO ,@RequestParam("operator") String operator) throws BusinessException, StockServiceException {
        log.info("确认收货修改明细 postSaleVO:{} ", postSaleVO);
        PostSaleVO saleVO=this.postSaleService.processImages(postSaleVO);
        operator="确认收货"+operator;
        String msg =  this.postSaleOrderFeignClient.updateOrder(saleVO,operator);
        return ResponseEntity.ok(msg);
    }
    /**
     * 根据订单编号查询对应购买药品信息展示到界面
     * @param orderIds
     * @return
     */
    @GetMapping("/add/{orderId}")
    @ApiOperation("售后订单添加")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:add')")
    public ResponseEntity<PostSaleVO> add(@PathVariable("orderId")  Long orderIds)  {
        log.info("售后订单添加 orderIds:{} ", orderIds);
        PostSaleVO postSaleVO= this.postSaleService.add(orderIds);
        return ResponseEntity.ok(postSaleVO);
    }
    @Deprecated
    @GetMapping("/getMedicineDetails/{orderId}")
    public ResponseVO<PostSaleVO> getMedicineDetails( @PathVariable("orderId")  Long orderId){
        log.info("售后订单中药明细添加 orderIds:{} ", orderId);
        PostSaleVO postSaleVO= this.postSaleService.add(orderId);
        return  PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, postSaleVO);
    }
    @Deprecated
    @GetMapping("/getInfo/{orderSn}")
    public ResponseVO<PostSaleVO> getInfo( @PathVariable("orderSn")  String orderSn) throws BusinessException {
        log.info("查看售后单详情orderSn:{} ", orderSn);
        PostSaleVO postSaleVO= this.postSaleService.getInfo(orderSn);
        return  PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, postSaleVO);
    }
    
    @ApiOperation("附件上传图片")
    @PostMapping("/upload")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:sku:update')")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException, BusinessException {
        String url = this.postSaleService.upload(file);
        return ResponseEntity.ok(url);
    }
    @ApiOperation("导出订单")
    @GetMapping("/exportData")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:exportData')")
    public void exportOrderData(PageParamsVO pageParamsVO, PostSaleVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        postSaleService.exportData(pageParamsVO,order,request,response);

    }
    @ApiOperation("取消售后单")
    @GetMapping("/canceldeal")
    @PreAuthorize("hasPermission(authenticated,'oms:postsale-order:canceldeal')")
    public ResponseEntity<Object> cancelDeal(String orderSn,Integer recomType) {
        postSaleService.cancelDeal(orderSn,recomType);
        return ResponseEntity.ok();
    }
}
