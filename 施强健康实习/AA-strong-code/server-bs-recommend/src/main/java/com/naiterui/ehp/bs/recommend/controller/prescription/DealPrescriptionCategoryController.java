package com.naiterui.ehp.bs.recommend.controller.prescription;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.dto.DealCategoryDTO;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/prescription")
public class DealPrescriptionCategoryController {

    @Resource
    private IPrescriptionService prescriptionService;

    /**
     * 推荐处方和协定方关联对应分类信息
     * 高效诊疗需求上线后可删除此方法
     *
     * @param dto
     * @return
     * @throws BusinessException
     */
    @PostMapping("/deal/category")
    public ResponseVO<Map<Long, List<Long>>> dealCategory(@RequestBody DealCategoryDTO dto) {
        return PublicService.returnResponseVO(prescriptionService.dealCategory(dto));
    }
}
