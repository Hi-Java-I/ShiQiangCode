package com.naiterui.ehp.bs.cms.modules.bankCard;

import cn.strong.common.base.Page;
import com.drstrong.health.common.model.Result;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.bankCard.enmus.CardTypeEnum;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardUpdateRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardDetailResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardInfoResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.service.IBankCardService;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.taxation.vo.StatusVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/26
 */
@Slf4j
@Api(tags = "银行卡管理")
@RestController
@RequestMapping("/bankcard")
public class BankCardController {

    @Autowired
    private IBankCardService bankCardService;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @PostMapping("/list")
    @ApiOperation("银行卡管理列表")
    @PreAuthorize("hasPermission(authenticated,'bank:card:list')")
    public Result<Page<BankCardResponse>> bankcardList(@RequestBody BankCardRequest bankCardRequest) {
        return Result.success(bankCardService.bankcardList(bankCardRequest));
    }

    @PostMapping("/export")
    @ApiOperation("银行卡管理列表导出")
    @PreAuthorize("hasPermission(authenticated,'bank:card:export')")
    public Result<Void> bankcardExport(@RequestBody BankCardRequest bankCardRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        bankCardService.bankcardExport(bankCardRequest, request, response);
        return Result.success();
    }

    @GetMapping("/detail")
    @ApiOperation("银行卡详情")
    @PreAuthorize("hasPermission(authenticated,'bank:card:detail')")
    public Result<BankCardDetailResponse> bankcardDetail(@RequestParam("bankCardId") Long bankCardId) {
        return Result.success(bankCardService.bankcardDetail(bankCardId));
    }

    @GetMapping("/type/all")
    @ApiOperation("获取银行卡类型枚举")
    public Result<List<StatusVO>> getTaxStatusEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(CardTypeEnum.values().length);
        for (CardTypeEnum cardTypeEnum : CardTypeEnum.values()) {
            statusVOList.add(new StatusVO(cardTypeEnum.getCode(), cardTypeEnum.getValue()));
        }
        return Result.success(statusVOList);
    }

    @PostMapping("/update")
    @ApiOperation("修改银行卡")
    @PreAuthorize("hasPermission(authenticated,'bank:card:update')")
    public Result<Void> updateBankcard(@RequestBody BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException {
        JwtUser user = UserUtils.getUser();
        bankCardUpdateRequest.setOperateId(user.getId());
        bankCardUpdateRequest.setOperateName(user.getName());
        bankCardService.updateBankcard(bankCardUpdateRequest);
        return Result.success();
    }


    @PostMapping("/add")
    @ApiOperation("添加银行卡")
    @PreAuthorize("hasPermission(authenticated,'bank:card:add')")
    public Result<Void> addBankcard(@RequestBody BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException {
        JwtUser user = UserUtils.getUser();
        bankCardUpdateRequest.setOperateId(user.getId());
        bankCardUpdateRequest.setOperateName(user.getName());
        bankCardService.addBankcard(bankCardUpdateRequest);
        return Result.success();
    }

    @GetMapping("/bank")
    @ApiOperation("获取银行列表")
    public Result<List<BankResponse>> bankList() {
        return Result.success(doctorFeignClient.bankList());
    }

    @GetMapping("/info")
    @ApiOperation("获取银行卡信息")
    public Result<BankCardInfoResponse> bankcardInfo(@Param("bankCardId") Long bankCardId, @Param("doctorId") Long doctorId) throws BusinessException {
        log.info("bankcardInfo info ; doctorId={}", doctorId);
        BankCardInfoResponse bankCardInfoResponse = bankCardService.bankcardInfo(bankCardId, doctorId);
        return Result.success(bankCardInfoResponse);
    }

}
