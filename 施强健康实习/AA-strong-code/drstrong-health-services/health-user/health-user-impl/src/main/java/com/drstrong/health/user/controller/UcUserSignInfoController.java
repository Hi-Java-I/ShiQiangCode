package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.enums.CardTypeEnum;
import com.drstrong.health.user.dto.request.UcUserSignInfoRequest;
import com.drstrong.health.user.dto.response.UcUserSignInfoResponse;
import com.drstrong.health.user.enums.UserOccupationEnum;
import com.drstrong.health.user.service.signinfo.IUcUserSignInfoService;
import com.drstrong.health.user.vo.StatusVO;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/10/21 19:16
 */
@Slf4j
@RestController
@RequestMapping("/user/sign/info")
public class UcUserSignInfoController {

    @Resource
    private IUcUserSignInfoService ucUserSignInfoService;

    @PostMapping("/save")
    public Result<UcUserSignInfoResponse> save(@RequestBody UcUserSignInfoRequest ucUserSignInfoRequest){
        return Result.success(ucUserSignInfoService.saveSignInfo(ucUserSignInfoRequest));
    }

    @GetMapping("/user/occupation/all")
    @ApiOperation("获取用户职业枚举")
    public Result<List<StatusVO>> getUserOccupationEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(UserOccupationEnum.values().length);
        for (UserOccupationEnum userOccupationEnum : UserOccupationEnum.values()) {
            statusVOList.add(new StatusVO(userOccupationEnum.getCode(), userOccupationEnum.getValue()));
        }
        return Result.success(statusVOList);
    }


}
