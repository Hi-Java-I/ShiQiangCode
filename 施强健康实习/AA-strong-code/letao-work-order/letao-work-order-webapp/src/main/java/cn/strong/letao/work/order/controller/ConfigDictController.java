package cn.strong.letao.work.order.controller;

import cn.strong.common.base.Result;
import cn.strong.common.time.DateHelper;
import cn.strong.letao.work.order.utils.ConfigUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 配置字典查询控制器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 11:03.
 */
@RestController
@RequestMapping("/config")
@Api(tags = "配置字典接口")
public class ConfigDictController {

    @GetMapping("/dictionaries")
    @ApiOperation("获取所有配置字典")
    public Result<Map<String, Map<String, String>>> getAllConfig() {
        return Result.ok(ConfigUtils.getAllConfig());
    }


    @GetMapping("/dictionary")
    @ApiOperation("获取指定配置字典")
    public Result<Map<String, String>> getConfig(String item) {
        return Result.ok(ConfigUtils.getAllConfig().get(item));
    }


    public Result<String> now() {
        return Result.ok(DateHelper.format(LocalDateTime.now()));
    }
}
