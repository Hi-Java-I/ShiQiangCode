package com.naiterui.ehp.bs.cms.modules.healthmall.store;

import com.drstrong.health.product.model.request.store.SaveDeliveryRequest;
import com.drstrong.health.product.model.response.area.AreaInfoResponse;
import com.drstrong.health.product.model.response.area.ProvinceAreaInfo;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.store.delievy.DeliveryPriorityVO;
import com.drstrong.health.product.remote.api.store.DeliveryRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author xieYueFeng
 * @Date 2022/08/06/18:07
 */
@RestController
@RequestMapping("/product/chinese/store/delivery")
@Slf4j
@Api(tags = {"店铺配送管理"}, description = "店铺配送管理")
public class DeliveryController {
    @Resource
    DeliveryRemoteApi deliveryRemoteApi;

    @ApiOperation("根据店铺id查询配送优先级信息")
    @GetMapping("/query")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:delivery:query')")
    public ResultVO<DeliveryPriorityVO> getDeliveryInfo(@NotNull(message = "店铺id不能为空") Long storeId) {
        return deliveryRemoteApi.getDeliveryInfo(storeId);
    }

    @ApiOperation("查询店铺某地区的配送优先级")
    @GetMapping("/queryByAreaId")
    public List<Long> getDeliveryInfoByArea(@NotNull(message = "店铺id不能为空") Long storeId, @NotNull(message = "区域id不能为空") Long areaId) {
        return deliveryRemoteApi.getDeliveryInfoByArea(storeId,areaId);
    }

    /**
     * 这个接口后续将废弃,为了暂时兼容老逻辑,等供应链三期正式上线后可以去除
     *
     * @author liuqiuyi
     * @date 2023/6/9 15:34
     */
    @PostMapping("/save")
    @ApiOperation("保存店铺配送优先级")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:delivery:save')")
    @Deprecated
    public ResultVO<String> saveDeliveryInfo(@RequestBody SaveDeliveryRequest saveDeliveryRequest) {
        JwtUser user = UserUtils.getUser();
        Long id = user.getId();
        return deliveryRemoteApi.saveDeliveryInfo(saveDeliveryRequest,id);
    }

    @PostMapping("/v3/save")
    @ApiOperation("保存店铺配送优先级")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:delivery:save')")
    public ResultVO<String> saveDeliveryInfoV3(@RequestBody SaveDeliveryRequest saveDeliveryRequest) {
        JwtUser user = UserUtils.getUser();
        Long id = user.getId();
        return deliveryRemoteApi.saveDeliveryInfoV3(saveDeliveryRequest, id);
    }

    @GetMapping({"/queryAll"})
    @ApiOperation("查询所有省份信息")
    public ResultVO<List<ProvinceAreaInfo>> queryAll(){
        return deliveryRemoteApi.queryAll();
    }

    @GetMapping("/queryProvince")
    @ApiOperation("根据区域id查询省份信息")
    public AreaInfoResponse queryProvince(@RequestParam("areaId") Long areaId) {
     return deliveryRemoteApi.queryProvince(areaId);
    }
}
