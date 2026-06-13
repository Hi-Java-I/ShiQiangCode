package com.naiterui.ehp.bs.cms.modules.healthmall.medicine;

import com.drstrong.health.product.model.response.medicine.FixedClassificationVO;
import com.drstrong.health.product.model.response.medicine.MedicineClassificationVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.ClassificationRemoteApi;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * 药品基础分类
 *
 * @author zzw
 */
@Slf4j
@RestController
@Api(tags = "药品基础分类")
@RequestMapping("/product/medicine/classification")
public class MedicineClassificationController {

    @Autowired
    private ClassificationRemoteApi classificationRemoteApi;


    @ApiOperation("按分类类型获取药品分类")
    @GetMapping("/query-by-type")
    @PreAuthorize("hasPermission(authenticated,'product:medicine:classification:queryByType')")
    public ResultVO<List<MedicineClassificationVO>> getClassificationByType(@RequestParam("classificationType") @NotBlank(message = "分类类型不能为空") Integer classificationType) {
        return classificationRemoteApi.getClassificationByType(classificationType);
    }

    @ApiOperation("获取所有药品分类")
    @GetMapping("/searchAll")
    public ResultVO<Map<Integer, List<MedicineClassificationVO>>> getAllClassification() {
        return classificationRemoteApi.getAllClassification();
    }
}
