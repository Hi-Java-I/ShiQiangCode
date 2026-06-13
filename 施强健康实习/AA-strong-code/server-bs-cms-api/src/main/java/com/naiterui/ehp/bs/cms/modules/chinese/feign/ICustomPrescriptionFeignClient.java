package com.naiterui.ehp.bs.cms.modules.chinese.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 常用方远程接口
 */
//@FeignClient(name = "customPrescription", url = "${ehp.domain.tuijian}", configuration = BusinessFeignClientsConfiguration.class)
//@FeignClient(name = "health-recommend", url = "${ehp.domain.tuijian}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.RECOMMEND, configuration = BusinessFeignClientsConfiguration.class)
public interface ICustomPrescriptionFeignClient {

    /**
     * 分页获取中药常用方模板
     * @param
     * @return
     */
    @GetMapping("chinese/custom/prescription/page/list")
    List<PageVO<ChineseCustomPrescriptionVO>> pageList(@RequestBody CommonPrescriptonQueryVO commonPrescriptonQueryVO);

    /**
     * 分页获取西药常用方模板
     * @param commonPrescriptonQueryVO
     * @return
     */
    @GetMapping("hotRecom/page/list")
    List<PageVO<CommonPrescriptionVO>> getWesternPageList(@RequestBody CommonPrescriptonQueryVO commonPrescriptonQueryVO);

    @GetMapping("chinese/custom/enum/list")
    List<String> enumList(@RequestParam("code") Integer code);
}
