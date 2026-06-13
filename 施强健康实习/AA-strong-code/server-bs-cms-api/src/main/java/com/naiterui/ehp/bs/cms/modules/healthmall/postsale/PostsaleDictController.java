package com.naiterui.ehp.bs.cms.modules.healthmall.postsale;


import com.drstrong.health.postsale.model.response.DictResponse;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.PostsaleDictManageFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;


/**
 * @author Jiaoyusheng
 */
@RestController
@RequestMapping("/postsale/dict")
@Slf4j
@Api(tags = {"茴茴商城-售后字典"}, description = "售后字典")
public class PostsaleDictController {

    @Resource
    private PostsaleDictManageFacade dictManageFacade;

    @ApiOperation("通过字段类型获取清单")
    @GetMapping("/getList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dictType", value = "1发起售后单原因 ，2取消售后单原因", dataType = "int", paramType = "query", required = true)
    })
    public ResultVO<List<DictResponse>> getList(@RequestParam("dictType") @NotNull(message = "类型不能为空") Integer dictType) {
        ResultVO vo = dictManageFacade.getList(dictType);
        return vo;
    }
}

