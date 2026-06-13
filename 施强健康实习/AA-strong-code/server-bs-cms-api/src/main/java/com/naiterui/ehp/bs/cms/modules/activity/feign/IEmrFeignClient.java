package com.naiterui.ehp.bs.cms.modules.activity.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ChecklistVO;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureChecklistSendDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@FeignClient(name = "emr", url = "${ehp.domain.emr}")
@FeignClient(name = ServiceNameConstants.EMR)
public interface IEmrFeignClient {

    /**
     * 获取活动分页列表
     * @param checklistId
     * @return
     */
    @GetMapping("/inner/checklist/checklistDetail")
    ChecklistVO checklistDetail(@RequestParam("checklistId") Long checklistId);

    /**
     * 根据处方笺获取表单
     * @param serialNumber
     * @return
     */
    @GetMapping("/checklist/checklistByRecommendId")
    List<ChecklistVO> checklistByRecommendId(@RequestParam("recommendNo") String serialNumber);

    /**
     * 获取检查单列表
     * @param recomIds
     * @param recommendType
     * @return
     */
    @GetMapping("/inner/checklist/getCheckListCount")
    List<ChecklistVO> getCheckListCount(@RequestParam("recomIds") List<Long> recomIds, @RequestParam("recommendType") Integer recommendType);


    /**
     * 新增/编辑随访检查单图片
     */
    @PostMapping("/inner/checklist/cms/save/picture")
    void savePictureChecklist(@RequestBody PictureChecklistSendDTO pictureChecklistSendDTO, @RequestHeader Long ucUserId);

}
