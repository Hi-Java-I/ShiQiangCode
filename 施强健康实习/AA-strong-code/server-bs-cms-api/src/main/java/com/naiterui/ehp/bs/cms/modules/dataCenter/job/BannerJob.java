package com.naiterui.ehp.bs.cms.modules.dataCenter.job;


import com.naiterui.ehp.bs.cms.modules.app.service.BannerService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * @Author: 焦宇盛
 * @Date: 2021/6/28 15:42
 */
@Slf4j
public class BannerJob {

    @Resource
    private BannerService bannerService;

    /**
     * 更新轮播图上下架状态
     */
    @XxlJob("pollingBannerStatus")
    public ReturnT<String> changeAllActivityTimeStatus(String param){
        log.info("task running pollingBannerStatus");
        try {
            bannerService.pollingStatus();
        } catch (Exception e) {
            log.info("changeAllActivityTimeStatus fail", e);
            return ReturnT.FAIL;
        }
        log.info("定时任务，更新轮播图/弹窗上下架状态----------");
        return ReturnT.SUCCESS;
    }

}
