package com.naiterui.ehp.bs.doctor.controller.recommend;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.IProductService;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.product.CueWordVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductInfoVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Validated
@RestController
@Api(tags = "药品推荐")
@RequestMapping("doctor/medicine/recommend")
public class MedicineRecommendController {

    @Autowired
    private IProductService productService;

    @ApiOperation(value = "获取药品提示词（有内部药品提示内部药品，没有则提示关联药品）", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID（聊天页搜索时必传）", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字", required = true, dataType = "String", paramType = "query")})
    @GetMapping("cueWord")
    public ResponseVO<List<CueWordVO>> getCueWord(@NotNull(message = "医生ID不能为空") Long doctorId, Long patientId, @NotBlank(message = "关键字不能为空") String key) throws BusinessException {
        return getCueWordNew2(doctorId, patientId, key);
    }

    @ApiOperation(value = "获取药品提示词（有内部药品提示内部药品，没有则提示关联药品）", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID（聊天页搜索时必传）", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字", required = true, dataType = "String", paramType = "query")})
    @GetMapping("cueWordNew")
    public ResponseVO<List<CueWordVO>> getCueWordNew(@NotNull(message = "医生ID不能为空") Long doctorId, Long patientId, 
    		@NotBlank(message = "关键字不能为空") String key) throws BusinessException {
    	return getCueWordNew2(doctorId, patientId, key);
    }

    @ApiOperation(value = "获取药品提示词（有内部药品提示内部药品，没有则提示关联药品）", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID（聊天页搜索时必传）", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字", required = true, dataType = "String", paramType = "query")})
    @GetMapping("cueWordNew2")
    public ResponseVO<List<CueWordVO>> getCueWordNew2(@NotNull(message = "医生ID不能为空") Long doctorId, Long patientId, @NotBlank(message = "关键字不能为空") String key) throws BusinessException {
    	List<CueWordVO> cueWord = productService.getCueWord(doctorId, patientId, key, null);
        return PublicService.returnResponseVO(cueWord);
    }

    @ApiOperation(value = "药品搜索", notes = "根据关键字搜索药品", httpMethod = "POST")
    @PostMapping("search")
    public ResponseVO<PageVO<ProductInfoVO>> search(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        return searchNew2(productSearch);
    }

    @ApiOperation(value = "药品搜索", notes = "根据关键字搜索药品", httpMethod = "POST")
    @PostMapping("searchNew")
    public ResponseVO<PageVO<ProductInfoVO>> searchNew(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        return searchNew2(productSearch);
    }

    @ApiOperation(value = "药品搜索", notes = "根据关键字搜索药品", httpMethod = "POST")
    @PostMapping("searchNew2")
    public ResponseVO<PageVO<ProductInfoVO>> searchNew2(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        log.info("西药药品搜索参数：{}", productSearch);
        PageVO<ProductInfoVO> productPage = productService.searchProduct(productSearch);
        return PublicService.returnResponseVO(productPage);
    }
    
}
