package com.naiterui.ehp.bs.doctor.fegin;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.ProductBoxBO;
import com.naiterui.ehp.bp.bo.b2c.ProductInventoryBO;
import com.naiterui.ehp.bp.bo.doctor.product.CheckSkuProhibitAreaRequest;
import com.naiterui.ehp.bp.bo.doctor.product.ProductDetailBO;
import com.naiterui.ehp.bp.bo.doctor.product.ProductSearchParamBO;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.doctor.bo.SkuBO;
import com.naiterui.ehp.bs.doctor.vo.product.CategoryVO;
import com.naiterui.ehp.bs.doctor.vo.product.CueWordVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

//@FeignClient(name = "health-b2c", url = "${ehp.domain.b2c}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = FeignConfiguration.class)
public interface IB2cFeignClient {

	@GetMapping(value = "inner/product/category")
    List<CategoryVO> getCategoryList(@RequestParam("parentId") Long parentId);

    @GetMapping("inner/product/cueWordNew/getByAgencyId")
    List<CueWordVO> getCueWordNewByAgencyId(@RequestParam("key") String key, 
    		@RequestParam("agencyId") Integer agencyId, @RequestParam("productType") Integer productType);

    @GetMapping(value = "inner/cms/medicine/recom/getCueWord")
    List<CueWordVO> getRelatedCueWord(@RequestParam("key") String key, @RequestParam("agencyId") Integer agencyId);
    
    @PostMapping("inner/product/searchNew")
    PageVO<ProductInfoVO> searchProductNew(@RequestBody ProductSearchParamBO productSearch);
    
    /**
     * 根据指定商品ID获取商品信息
     */
    @PostMapping(value = "inner/product/list")
    List<ProductBoxBO> getProductList(@RequestParam("skuIds") List<Long> skuIds);

    @GetMapping(value = "inner/product/detail")
	ProductDetailBO getProductDetail(@RequestParam("skuId") Long skuId);

    @PostMapping("inner/product/inventory")
	List<ProductInventoryBO> getInventoryInfo(@RequestParam("goods") String goods);

    @GetMapping(value = "/inner/cms/sku/inventory")
    Boolean queryGspIsEnable(@RequestParam("agencyId") Integer agencyId);

    @PostMapping(value = "/inner/cms/sku/query-agreement-sku")
    Set<Long> querySkuIsAgreementBySkuIds(@RequestBody Set<Long> skuIds);

    /*@PostMapping("inner/product/skuStatus")
    List<SkuStatusBO> getSkuStatus(@RequestBody SkuStatusBOS params);*/

    @Deprecated
    @PostMapping("inner/medicine/usage/find")
	Map<Long, MedicationDefaultUsageBO> getDefaultUsage(@RequestParam("skuIds") List<Long> skuIds);

    /**
     * 根据医生id和时间查询用药到期患者
     */
    @GetMapping("inner/order/getPatientIdChineseDrugByDoctorIdAndDate")
    List<RecomMaxEndTimeVO> getPatientIdChineseDrugByDoctorIdAndDate(@RequestParam("doctorId") Long doctorId);

    /**
     * 根据医生id和时间查询用药到期患者
     */
    @Deprecated
    @GetMapping("inner/cms/sku/getSkuByIds")
    Map<Long, SkuBO> getSkuByIds(@RequestParam("skuIds") Set<Long> skuIds);

    /**
     * 根据区域id和skuId，校验是否存在禁售的sku
     *
     * @author liuqiuyi
     * @date 2023/4/25 11:30
     */
    @PostMapping("/inner/product/checkSkuProhibitArea")
    Set<Long> checkSkuProhibitArea(@RequestBody CheckSkuProhibitAreaRequest checkSkuProhibitAreaRequest);
}
