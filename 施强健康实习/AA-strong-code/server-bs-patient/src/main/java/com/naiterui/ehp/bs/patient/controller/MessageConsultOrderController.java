package com.naiterui.ehp.bs.patient.controller;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.utils.JwtHelper;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultOrderDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IMessageConsultOrderService;
import com.naiterui.ehp.bs.patient.vo.inquiry.MessageConsultOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

/**
 * @Auther: zkp
 * @Date: 2021/6/23
 */

@RestController
@RequestMapping("/consultOrder")
@Api(tags = " 问诊订单相关接口")
public class MessageConsultOrderController {


    private static final Logger LOGGER = LoggerFactory.getLogger(MessageConsultOrderController.class);

    @Autowired
    private IMessageConsultOrderService messageConsultOrderService;



    @ApiOperation(value = "获取患者问诊订单列表", notes = "获取患者问诊订单列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query") })
    @GetMapping("list")
    public ResponseVO<PageVO<MessageConsultOrderVO>> list(@RequestHeader String token, PageParamVO pageVO){
        Long patientId = JwtHelper.verifyToken(token).getUserId();
        LOGGER.info("获取患者问诊订单列表 请求参数：patientId = {},  pageVO = {}", patientId, pageVO);
        PageVO serviceList = messageConsultOrderService.getList(patientId, pageVO.getPage(), pageVO.getNum());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, serviceList);
    }




    @ApiOperation(value = "删除问诊订单", notes = "删除问诊订单")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "id", value = "订单 id", required = true, dataType = "long", paramType = "query") })
    @GetMapping("delete")
    public ResponseVO delete(@NotNull(message = "id不能为null")Long id) throws BusinessException {
        LOGGER.info("删除患者问诊记录 请求参数：id = {}", id);
        // 删除问诊记录, 问诊中，待支付不可删除
        messageConsultOrderService.delete(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "未支付问诊订单 30 min 自动取消", notes = "未支付问诊订单 30 min 自动取消")
    @PostMapping("cancel")
    public ResponseVO cancel() {
        LOGGER.info("系统自动取消问诊订单");
        messageConsultOrderService.cancel();
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
