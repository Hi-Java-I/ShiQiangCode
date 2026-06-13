package com.naiterui.ehp.bs.cms.modules.mall.controller;

import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.modules.mall.feign.IProductDictFeignClinet;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * huangpeng
 * 2023/6/12 16:20
 */
@Api(tags = "售后订单")
@RestController
@RequestMapping("/product/dict")
public class ProductDictController {
    @Autowired
    private IProductDictFeignClinet iProductDictFeignClinet;

    @ApiOperation("根据字典类型获取字典数据")
    @GetMapping("/getDictByType")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dictType", value = "字典类型", dataType = "string", required = true)
    })
    public ResultVO<List<DictDTO>> getDictByType(String dictType) {
        List<DictDTO> dictVO = this.iProductDictFeignClinet.getDictByType(dictType);
        return ResultVO.success(dictVO);
    }
}
