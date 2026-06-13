package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.enums.cardTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.request.BankCardRequest;
import com.naiterui.ehp.bs.doctor.service.IBankCardService;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoH5VO;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoVO;
import com.naiterui.ehp.bs.doctor.vo.BankCardVO;
import com.naiterui.ehp.bs.doctor.vo.BankVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 银行卡
 *
 * @author gaoliangliang
 * @date 2020/6/9 2:02 下午
 * @since 1.0.0
 */
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("bankcard")
@Validated
public class BankCardController {

    private final IBankCardService bankCardService;

    @ApiOperation(tags = "V2.0 银行卡相关", value = "银行列表", notes = "银行列表")
    @GetMapping("bank")
    public ResponseVO<List<BankVO>> bankList() {
        List<BankVO> bankList = bankCardService.bankList();
        return PublicService.returnResponseVO(bankList);
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "医生银行卡列表", notes = "银行卡列表(目前只会存在一个)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "query") })
    @GetMapping
    public ResponseVO<List<BankCardVO>> bankcardList(@NotNull(message = "医生id不能为null") Long doctorId) throws BusinessException {
        log.info("bankcardList info ; doctorId={}", doctorId);

        List<BankCardVO> bankCardVOList = bankCardService.bankcardList(doctorId);
        return PublicService.returnResponseVO(bankCardVOList);
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "医生银行卡列表", notes = "银行卡列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "query") })
    @GetMapping("/detail")
    public Result<BankCardVO> bankcardDoctorDetail(@NotNull(message = "医生id不能为null") Long doctorId) throws BusinessException {
        log.info("bankcardDoctorList info ; doctorId={}", doctorId);

        BankCardVO bankCardVO = bankCardService.bankcardDoctorDetail(doctorId);
        return Result.success(bankCardVO);
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "新增银行卡", notes = "新增银行卡")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "bankId", value = "银行Id", required = true, dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "branch", value = "开户行信息", required = true, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "bankNum", value = "银行卡号", required = true, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "name", value = "账户名", required = false, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "idcard", value = "账户身份证号", required = false, dataType = "string", paramType = "form")
    })
    @PostMapping
    public ResponseVO<Void> addBankcard(@NotNull(message = "医生id不能为null") Long doctorId,
                                        @NotNull(message = "银行id不能为空") Long bankId,
                                        @NotNull(message = "医生id不能为空") String branch,
                                        @NotNull(message = "银行卡号不能为空") String bankNum,
                                        String name, String idcard) throws BusinessException {
        bankNum = bankNum.trim().replaceAll("\\s*", "");
        log.info("addBankcard info ; doctorId={},bankId={},branch={},bankNum={},name={},idcard={}", doctorId, bankId, branch, bankNum, name, idcard);
        bankCardService.addBankcard(doctorId, bankId, branch, bankNum, name, idcard, cardTypeEnum.MY_CARD.getCode());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "移除银行卡", notes = "移除银行卡")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "bankCardId", value = "银行卡Id", required = true, dataType = "long", paramType = "form")
    })
    @DeleteMapping
    public ResponseVO<Void> removeBankcard(@NotNull(message = "医生id不能为null") Long doctorId,
                                           @NotNull(message = "银行卡id不能为null") Long bankCardId) {
        log.info("removeBankcard info ; doctorId={},bankId={}", doctorId, bankCardId);
        bankCardService.removeBankcard(doctorId, bankCardId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "银行卡前置校验", notes = "银行卡前置校验")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "form"),
    })
    @GetMapping("/pre/check")
    public Result bankcardPreCheck(@NotNull(message = "医生id不能为null") Long doctorId) {
        log.info("bankcardPreCheck info ; doctorId={}", doctorId);
        return Result.success(bankCardService.bankcardPreCheck(doctorId));
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "获取银行卡信息", notes = "获取银行卡信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "bankCardId", value = "银行卡Id", required = true, dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "form"),
    })
    @GetMapping("/info")
    public Result<BankCardInfoVO> bankcardInfo(Long bankCardId, Long doctorId) {
        log.info("bankcardInfo info ; bankCardId={}，doctorId={}", bankCardId, doctorId);
        return Result.success(bankCardService.bankcardInfo(bankCardId, doctorId));
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "保存银行卡", notes = "保存银行卡")
    @PostMapping("/save")
    public Result<Void> saveBankCard(@RequestBody BankCardRequest bankCardRequest) {
        log.info("saveBankCard info ; doctorId={}", bankCardRequest);
        bankCardService.saveBankCard(bankCardRequest);
        return Result.success();
    }

    @ApiOperation(tags = "V2.0 银行卡相关", value = "获取银行卡信息H5页面", notes = "获取银行卡信息H5页面")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucDoctorId", value = "医生用户Id", required = true, dataType = "long", paramType = "form"),
    })
    @GetMapping("/info/H5")
    public ResponseVO<BankCardInfoH5VO> bankcardInfoH5(@NotNull(message = "医生用户Id不能为null") Long ucDoctorId) {
        log.info("bankcardInfoH5 info ; ucDoctorId={}", ucDoctorId);
        return PublicService.returnResponseVO(bankCardService.bankcardInfoH5(ucDoctorId));
    }


    @ApiOperation(tags = "V2.0 银行卡相关", value = "初始化亲属卡待办")
    @GetMapping("/init/relativityCard")
    public ResponseVO<Void> initRelativityCard(@RequestParam(value = "batchSize", defaultValue = "100") Integer batchSize) {
        bankCardService.initRelativityCard(batchSize);
        return PublicService.returnResponseVO();
    }
}
