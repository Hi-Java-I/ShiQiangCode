package com.naiterui.ehp.bs.recommend.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.service.prescription.IChinesePrescriptionInfoService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 中药处方扩展信息远程接口 - 提供给桐庐中宝新增接口（药效、适用人群）
 * </p>
 * 
 * @Author zhangziyan
 * @Create 2024/8/22 14:18
 */
@RequestMapping("/inner/chinese/prescription")
@RestController
public class InnerChinesePrescriptionController {

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    /**
     * 通过处方编号批量查询
     *
     * @param prescriptionSnList
     * @return
     */
    @PostMapping("/getMapByPrescriptionSnList")
    @ApiOperation(value = "获取中药处方扩展信息List", httpMethod = "POST")
    public Map<String, ChinesePrescriptionInfoVO> getMapByPrescriptionSnList(@RequestBody List<String> prescriptionSnList) {
        List<ChinesePrescriptionInfoEntity> entityList = chinesePrescriptionInfoService.queryByPrescriptionSnList(prescriptionSnList);
        List<ChinesePrescriptionInfoVO> infoVOS = BeanUtil.copyToList(entityList, ChinesePrescriptionInfoVO.class);
        return infoVOS.stream().collect(Collectors.toMap(ChinesePrescriptionInfoVO::getPrescriptionSn, v -> v, (v1, v2) -> v1));

    }
}
