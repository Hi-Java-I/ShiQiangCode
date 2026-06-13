package com.naiterui.ehp.bs.recommend.controller.chinese;

import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomEnumService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

@Slf4j
@Validated
@RestController
@Api(tags = Tags.CHINESE_CUSTOM_ENUM)
@RequestMapping("chinese/custom/enum")
public class ChineseCustomEnumController {

    @Autowired
    private IChineseCustomEnumService chineseCustomEnumService;

    @ApiOperation(value = "中医常用枚举列表")
    @GetMapping("/list")
    @ApiImplicitParams({ @ApiImplicitParam(name = "code", value = "枚举类型： 1 服用方式 2 服用时间 3 服用禁忌",
            required = true, dataType = "int", paramType = "query") })
    public ResponseVO<List<String>> list(@NotNull(message = "枚举类型不能为空") Integer code) {
        return chineseCustomEnumService.list(code);
    }
}
