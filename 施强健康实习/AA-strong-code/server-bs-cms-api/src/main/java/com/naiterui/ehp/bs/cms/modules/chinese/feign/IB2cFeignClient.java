package com.naiterui.ehp.bs.cms.modules.chinese.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyInventoryInfoBO;
import com.naiterui.ehp.bp.bo.cms.ChineseMedicineAddBO;
import com.naiterui.ehp.bp.bo.cms.ChineseMedicineEditBO;
import com.naiterui.ehp.bp.bo.cms.ConflictBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineBOVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 中药远程
 */
//@FeignClient(name = "b2c", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C,configuration = BusinessFeignClientsConfiguration.class)
public interface IB2cFeignClient {

    @GetMapping("/b2c/chinese/medicine/page/list")
    List<PageVO<ChineseMedicineVO>> pageList(@RequestParam("page") int page, @RequestParam("num") int num);

    @GetMapping("/b2c/chinese/medicine/page/search/list")
    List<PageVO<ChineseMedicineBOVO>> searchPageList(@RequestParam("code") String code, @RequestParam("name")  String name,
                                                     @RequestParam("page") int page, @RequestParam("num") int num);

    @PostMapping("/b2c/chinese/medicine/add")
    String add(@RequestBody ChineseMedicineAddBO chineseMedicineAddBO) throws BusinessException;

    @PostMapping("/b2c/chinese/medicine/edit")
    String edit(@RequestBody ChineseMedicineEditBO chineseMedicineEditBO) throws BusinessException;

    @GetMapping("/b2c/chinese/medicine/updateStatus")
    String updateStatus(@RequestParam("id") Long id,@RequestParam("status")  Integer status) throws BusinessException;

    @GetMapping("/b2c/chinese/medicine/conflictList")
    List<ConflictBO> conflictList(@RequestParam("id") Long id);

    @ApiOperation("三方药店库存查询")
    @GetMapping("/b2c/chinese/medicine/getPharmacyInventory")
    List<PharmacyInventoryInfoBO> getPharmacyInventory(@RequestParam("pharmacyId") Long pharmacyId, @RequestParam("goodsIds") List<String> goodsIds) throws BusinessException;

    @GetMapping(value = "/inner/cms/sku/check/gsp/enable")
    Boolean queryGspIsEnable(@RequestParam("agencyId") Integer agencyId);
}
