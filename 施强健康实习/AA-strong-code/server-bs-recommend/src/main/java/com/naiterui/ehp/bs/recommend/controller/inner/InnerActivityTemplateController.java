package com.naiterui.ehp.bs.recommend.controller.inner;

import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IActivityTemplateService;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityReleationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/inner/activityTemplate")
@Slf4j
public class InnerActivityTemplateController {

    @Autowired
    private IActivityTemplateService activityTemplateService;

    @GetMapping("/activity/getActivityLabel")
    public ResponseVO<Map<Long, Integer>> getActivityLabel(@RequestParam("ids") Set<Long> ids) {
        log.info("获取推荐方活动标签 ids:{}",ids);
        return PublicService.returnResponseVO(activityTemplateService.getActivityLabel(ids));
    }

    @GetMapping("/getValidActivityList")
    public ResponseVO<List<ActivityTemplateBO>> getValidActivityList(@RequestParam("activityType") Integer activityType) {
        log.info("查询当前有效的活动列表 activityType:{}",activityType);
        List<ActivityTemplateBO> list = activityTemplateService.getValidActivityList(activityType);
        return PublicService.returnResponseVO(list);
    }

    @GetMapping("/templateInfo")
    public ResponseVO<ActivityTemplateBO> getActivityTemplateInfoById(@RequestParam("activityTemplateId") Long activityTemplateId) {
        log.info("根据id查询模板基本信息 activityTemplateId:{}",activityTemplateId);
        return PublicService.returnResponseVO(activityTemplateService.getActivityTemplateInfoById(activityTemplateId));
    }

    @Deprecated
    @GetMapping("/getActivityTemplateId")
    public ResponseVO<Long> getActivityTemplateId(@RequestParam("prescriptionId") Long prescriptionId) {
        log.info("根据推荐方id查询所在活动id prescriptionId:{}",prescriptionId);
        return PublicService.returnResponseVO(activityTemplateService.getActivityTemplateId(prescriptionId, null, null));
    }

    @GetMapping("/ifExistValidActivity")
    public ResponseVO<Boolean> getCurrentIfExistValidActivity(Integer type){
        log.info("当前是否存在有效活动 type:{}",type);
        return PublicService.returnResponseVO(activityTemplateService.getCurrentIfExistValidActivity(type));
    }

    @GetMapping("/medication/list")
    public ResponseVO<List<ActivityReleationVO>> activityMedicationList(Long activityTemplateId){
        log.info("关联药品列表 activityTemplateId:{}",activityTemplateId);
        return PublicService.returnResponseVO(activityTemplateService.activityMedicationList(activityTemplateId));
    }
}