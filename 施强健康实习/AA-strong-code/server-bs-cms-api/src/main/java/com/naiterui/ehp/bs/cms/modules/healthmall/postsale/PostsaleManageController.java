package com.naiterui.ehp.bs.cms.modules.healthmall.postsale;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.common.base.Page;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.model.dto.PostsaleExcelDTO;
import com.drstrong.health.postsale.model.request.*;
import com.drstrong.health.postsale.model.response.*;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import com.drstrong.health.postsale.validation.group.AddGroups;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CMSPostsaleInfoExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.PostsaleExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author JiaoYuSheng
 * @date 2021-12-23 21:42
 * @program server-bs-cms-api
 */
@Slf4j
@Api(tags = "茴茴商城-售后订单")
@RestController
@RequestMapping("/postsale/manage")
public class PostsaleManageController {

    @Resource
    private PostsaleManageFacade postsaleManage;

    @Resource
    private IUserService userService;

    private static final String ORDER_AUDIT_CONTROL_KEY = "health_mall_order:control";

    /**
     * 售后订单分页查询
     *
     * @param cmsPostsaleRequest
     * @return
     */
    @ApiOperation("售后订单分页查询")
    @PostMapping("/pageQuery")
    @PreAuthorize("hasPermission(authenticated,'postsale:pageQuery')")
    public ResultVO<PageResult<CMSPostsaleInfoVO>> pageQueryPostsale(@RequestBody CMSPostsaleRequest cmsPostsaleRequest) {
        return postsaleManage.pageQueryPostsale(cmsPostsaleRequest);
    }

    @ApiOperation("售后单列表导出")
    @PostMapping("/export")
    @PreAuthorize("hasPermission(authenticated,'postsale:export')")
    public void exportPostsaleList(@RequestBody CMSPostsaleRequest cmsPostsaleRequest, HttpServletResponse response) throws IOException, BusinessException {
        ResultVO<PageResult<CMSExportPostsaleInfoVO>> resultVO = postsaleManage.queryPostsaleList(cmsPostsaleRequest);
        if (Objects.isNull(resultVO)) {
            throw new BusinessException("获取售后单列表信息失败");
        }
        List<CMSExportPostsaleInfoVO> cmsPostsaleInfoVOList = resultVO.getData().getList();
        if (CollectionUtil.isEmpty(cmsPostsaleInfoVOList)) {
            throw new BusinessException("数据为空,不支持导出!");
        }
        List<CMSPostsaleInfoExcel> excels = BeanUtil.copyToList(cmsPostsaleInfoVOList, CMSPostsaleInfoExcel.class);
        String fileName = URLEncoder.encode("售后订单导出明细", "UTF-8");
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), CMSPostsaleInfoExcel.class).sheet("售后订单导出明细").doWrite(excels);
    }

    /**
     * CSM售后单详情接口
     *
     * @param postsaleSn
     * @return
     */
    @ApiOperation("获取售后单详情")
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'postsale:detail')")
    public ResultVO<CmsPostsaleDetailVO> getCmsPostsaleDetail(@RequestParam("postsaleSn") @NotBlank(message = "售后单编号不得为空") String postsaleSn) {
        ResultVO<CmsPostsaleDetailVO> cmsPostsaleDetail = postsaleManage.getCmsPostsaleDetail(postsaleSn);
        if (CollectionUtil.isNotEmpty(cmsPostsaleDetail.getData().getPostsaleLogResponseList())) {
            Set<Long> userIdSet = cmsPostsaleDetail.getData().getPostsaleLogResponseList().stream().map(PostsaleLogResponse::getUserId).collect(Collectors.toSet());
            Collection<User> users = userService.listByIds(userIdSet);
            Map<Long, String> useInfo = users.stream().collect(Collectors.toMap(User::getId, User::getUsername));
            for (PostsaleLogResponse postsaleLogResponse : cmsPostsaleDetail.getData().getPostsaleLogResponseList()) {
                String userName = useInfo.get(postsaleLogResponse.getUserId());
                if (postsaleLogResponse.getUserId() == -1L || postsaleLogResponse.getUserId() == 0L) {
                    postsaleLogResponse.setHandleUser("系统");
                } else {
                    postsaleLogResponse.setHandleUser(CharSequenceUtil.isEmpty(userName) ? CharSequenceUtil.EMPTY : userName);
                }
                postsaleLogResponse.setUserId(null);
            }
        }
        return cmsPostsaleDetail;
    }

    @ApiOperation(value = "发起售后")
    @PostMapping("/initiate")
    @PreAuthorize("hasPermission(authenticated,'postsale:initiate')")
    public ResultVO<String> initiatePostsale(@RequestBody InitiatePostsaleRequest initiatePostsaleRequest) {
        JwtUser user = UserUtils.getUser();
        initiatePostsaleRequest.setUserId(user.getId());
        initiatePostsaleRequest.setHandleUserName(user.getUsername());
        return postsaleManage.initiatePostsale(initiatePostsaleRequest);
    }

    @ApiOperation(value = "修改售后")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'postsale:update')")
    public ResultVO<Boolean> updatePostsale(@RequestBody OnlineReceiptGoodsRequest onlineReceiptGoodsRequest) {
        onlineReceiptGoodsRequest.setUserId(UserUtils.getUser().getId());
        return postsaleManage.updatePostsale(onlineReceiptGoodsRequest);
    }

    /**
     * 售后单列表查询
     */
    @ApiOperation("售后订单列表")
    @PostMapping("/list")
    @Deprecated
    public ResultVO<Page<PostsaleInfoResponse>> list(@RequestBody PostsaleListRequest request) {
        log.info("invoke postsaleManage.list() param:{}", request);
        Page<PostsaleInfoResponse> r = new Page<>(request.getPageNo(), request.getPageSize());
        ResultVO<PageResult<PostsaleInfoResponse>> resultVO = postsaleManage.list(request);
        PageResult<PostsaleInfoResponse> page = resultVO.getData();
        r.setTotalSize(page.getTotalCount());
        r.setPageCount(page.getTotalPage());
        r.setDataList(page.getList());
        return ResultVO.success(r);
    }

    @Deprecated
    @ApiOperation(value = "发起售后单", notes = "发起售后单页面，点击保存后发起")
    @PostMapping("/add")
    @PreAuthorize("hasPermission(authenticated,'postsale:add')")
    public ResultVO<String> add(@RequestBody @Validated(AddGroups.class) PostsaleAddRequest request) {
        JwtUser user = UserUtils.getUser();
        request.setUserId(user.getId());
        request.setHandleUserName(user.getUsername());
        return postsaleManage.add(request);
    }

    @ApiOperation("获取售后单详情")
    @GetMapping("/getDetail")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "postsaleSn", value = "售后单编号", dataType = "String", paramType = "query", required = true)
    })
    @PreAuthorize("hasPermission(authenticated,'postsale:getDetail')")
    public ResultVO<PostsaleDetailResponse> getDetail(@RequestParam("postsaleSn") @NotBlank(message = "售后单编号不得为空") String postsaleSn) {
        log.info("invoke postsaleManage.getDetail() param:{}", postsaleSn);
        ResultVO<PostsaleDetailResponse> resultVO = postsaleManage.getDetail(postsaleSn);
        Assert.isTrue(!Objects.isNull(resultVO) && resultVO.isSuccess(), () -> new com.drstrong.health.common.exception.BusinessException("获取售后详情失败"));
        if (resultVO.getData() != null) {
            PostsaleDetailResponse detailResponse = resultVO.getData();
            if (PostsaleStatusEnum.NO_RECEIVED_NO_REFUND.code.equals(detailResponse.getPostsaleStatus()) || PostsaleStatusEnum.RECEIVED_NO_REFUND.code.equals(detailResponse.getPostsaleStatus()) || PostsaleStatusEnum.CANCELLED.code.equals(detailResponse.getPostsaleStatus())) {
                detailResponse.setReturnPrice(null);
                detailResponse.setFreightReturn(null);
                detailResponse.getPostSaleItems().forEach(i -> i.setReturnPrice(null));
            }
        }
        return resultVO;
    }

    /**
     * 整单取消（15分钟内，拦截订单）
     */
    @ApiOperation("整单取消")
    @PostMapping("/directAdd")
    @PreAuthorize("hasPermission(authenticated,'postsale:directAdd')")
    public ResultVO<String> directAdd(@RequestBody DirectAddRequest request) {
        JwtUser user = UserUtils.getUser();
        request.setUserId(user.getId());
        request.setHandleUserName(user.getUsername());
        ResultVO<String> stringResultVO = postsaleManage.directAdd(request);
        if (stringResultVO.isSuccess()) {
            RedisUtil.hashOps().hdel(ORDER_AUDIT_CONTROL_KEY, request.getOrderSn());
        }
        return stringResultVO;
    }

    @ApiOperation("校验售后订单是否对接中宝系统并且收到退货明细回调")
    @GetMapping("/zb/confirmStatus")
    @PreAuthorize("hasPermission(authenticated,'postsale:zbConfirmStatus')")
    public ResultVO<ZbConfirmStatusResponse> checkZbConfirmStatus(@RequestParam("postsaleSn") @NotBlank(message = "售后单编号不得为空") String postsaleSn) {
        return postsaleManage.checkZbConfirmStatus(postsaleSn);
    }

    @ApiOperation("在线确认收货")
    @PostMapping("/onlineReceiptGoods")
    @PreAuthorize("hasPermission(authenticated,'postsale:onlineReceiptGoods')")
    public ResultVO<Boolean> onlineReceiptGoods(@RequestBody OnlineReceiptGoodsRequest onlineReceiptGoodsRequest) {
        onlineReceiptGoodsRequest.setUserId(UserUtils.getUser().getId());
        return postsaleManage.onlineReceiptGoods(onlineReceiptGoodsRequest);
    }

    @ApiOperation("线下确认收货")
    @PostMapping("/offlineReceipt")
    @PreAuthorize("hasPermission(authenticated,'postsale:offlineReceipt')")
    public ResultVO<Boolean> offlineReceipt(@RequestBody UpdateRequest request) {
        request.setUserId(UserUtils.getUser().getId());
        return postsaleManage.offlineReceipt(request);
    }

    @ApiOperation("线上确认收货")
    @PostMapping("/onlineReceipt")
    @PreAuthorize("hasPermission(authenticated,'postsale:onlineReceipt')")
    public ResultVO<Integer> onlineReceipt(@RequestBody OnlineReceiptRequest request) {
        request.setUserId(UserUtils.getUser().getId());
        return postsaleManage.onlineReceipt(request);
    }

    @ApiOperation("修改金额")
    @PostMapping("/updateItem")
    @PreAuthorize("hasPermission(authenticated,'postsale:updateItem')")
    public ResultVO updateItem(@RequestBody UpdateRequest request) {
        request.setUserId(UserUtils.getUser().getId());
        return postsaleManage.updateItemFreight(request);
    }

    @ApiOperation("线上退款")
    @PostMapping("/onlineRefund")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "postsaleSn", value = "售后单编号", dataType = "String", paramType = "query", required = true)
    })
    @PreAuthorize("hasPermission(authenticated,'postsale:onlineRefund')")
    public ResultVO onlineRefund(@RequestBody RefundRequest request) {
        request.setUserId(UserUtils.getUser().getId());
        return postsaleManage.onlineRefund(request);
    }

    @ApiOperation("线下退款")
    @PostMapping("/offlineRefund")
    @PreAuthorize("hasPermission(authenticated,'postsale:offlineRefund')")
    public ResultVO offlineRefund(@RequestBody RefundRequest request) {
        request.setUserId(UserUtils.getUser().getId());
        return postsaleManage.offlineRefund(request);
    }

    @ApiOperation("取消售后单")
    @PostMapping("/cancel")
    @PreAuthorize("hasPermission(authenticated,'postsale:cancel')")
    public ResultVO cancel(@RequestBody() @Validated CancelPostsaleRequest request) {
        request.setUserId(UserUtils.getUser().getId());
        return postsaleManage.cancel(request);
    }

    @ApiOperation("获取订单状态")
    @GetMapping("/getPostsaleStatus")
    public ResultVO<Integer> getPostsaleStatus(@RequestParam("postsaleSn") String postsaleSn) {
        return postsaleManage.getPostsaleStatus(postsaleSn);
    }

    @ApiOperation("售后单列表导出")
    @PostMapping("/sku/export")
    @PreAuthorize("hasPermission(authenticated,'postsale:exportSku')")
    @Deprecated
    public void exportSku(@RequestBody PostsaleListRequest request, HttpServletResponse response) throws IOException, BusinessException {
        ResultVO<List<PostsaleExcelDTO>> resultVO = postsaleManage.findExcelDtpList(request);
        Assert.isFalse(resultVO == null || !resultVO.isSuccess(), () -> new BusinessException("获取售后单信息失败"));
        List<PostsaleExcel> excels = BeanUtil.copyToList(Optional.ofNullable(resultVO.getData()).orElse(new ArrayList<>()), PostsaleExcel.class);
        Assert.isFalse(CollectionUtil.isEmpty(excels), () -> new BusinessException("数据为空，不支持导出"));
        //可以防止中文乱码
        String fileName = URLEncoder.encode("售后订单导出明细", "UTF-8");
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), PostsaleExcel.class).sheet("售后订单导出明细").doWrite(excels);
    }

    @ApiOperation("获取日志")
    @GetMapping("/getLogs")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "postsaleSn", value = "售后单编号", dataType = "String", paramType = "query", required = true)
    })
    @PreAuthorize("hasPermission(authenticated,'postsale:getLogs')")
    @Deprecated
    public ResultVO<List<PostsaleLogResponse>> getLogs(@RequestParam("postsaleSn") @NotBlank(message = "售后单编号不得为空") String postsaleSn) {
        ResultVO<List<PostsaleLogResponse>> responses = postsaleManage.getLogs(postsaleSn);
        // 通过userId 填充 操作人字段
        if (responses.isSuccess()) {
            List<PostsaleLogResponse> logList = responses.getData();
            if (CollectionUtils.isEmpty(logList)) {
                return ResultVO.success(new ArrayList<>());
            }
            Set<Long> userIdSet = logList.stream().map(PostsaleLogResponse::getUserId).collect(Collectors.toSet());
            Collection<User> users = userService.listByIds(userIdSet);
            Map<Long, String> us = users.stream().collect(Collectors.toMap(User::getId, User::getUsername));
            logList.forEach(i -> {
                String userName = us.get(i.getUserId());
                if (i.getUserId() == -1L || i.getUserId() == 0L) {
                    i.setHandleUser("系统");
                } else {
                    i.setHandleUser(userName != null ? userName : "");
                }
                i.setUserId(null);
            });
            responses.data(logList);
            return responses;
        } else {
            return ResultVO.failed("500");
        }
    }

}
