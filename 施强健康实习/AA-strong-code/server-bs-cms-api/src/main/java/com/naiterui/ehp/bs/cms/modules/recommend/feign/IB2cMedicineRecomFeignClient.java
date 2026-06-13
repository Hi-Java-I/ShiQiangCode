package com.naiterui.ehp.bs.cms.modules.recommend.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.b2c.ChineseMedicineConflictBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomAddBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomEditBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomQueryBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 药品推荐远程
 */
//@FeignClient(name = "b2cMedicineRecom", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = BusinessFeignClientsConfiguration.class)
public interface IB2cMedicineRecomFeignClient {

    @PostMapping("inner/cms/medicine/recom/add")
    String add(@RequestBody MedicineRecomAddBO addBO);

    @PostMapping("inner/cms/medicine/recom/update")
    String update(@RequestBody MedicineRecomEditBO editBO);

    @PostMapping("inner/cms/medicine/recom/list")
    List<PageVO<MedicineRecomBO>> list (@RequestBody MedicineRecomQueryBO queryBO) throws BusinessException;

    @GetMapping("inner/cms/medicine/recom/del")
    String del(@RequestParam("id") Long id, @RequestParam("userName") String userName);

    @GetMapping("b2c/chinese/medicine/doctorConflictList")
    List<ChineseMedicineConflictBO> doctorConflictList();

}
