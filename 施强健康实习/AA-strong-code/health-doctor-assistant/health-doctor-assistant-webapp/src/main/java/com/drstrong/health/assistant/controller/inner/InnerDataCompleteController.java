package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.model.dto.DataCompleteDTO;
import com.drstrong.health.assistant.remote.api.work.DataCompleteRemoteApi;
import com.drstrong.health.assistant.service.IDataCompleteService;
import com.drstrong.health.assistant.service.impl.InitDataService;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Slf4j
@RequestMapping("/inner/doctor-assistant/dataComplete")
public class InnerDataCompleteController implements DataCompleteRemoteApi {

    @Resource
    private IDataCompleteService dataCompleteService;

    @Override
    public Result<Void> saveOrUpdate(DataCompleteDTO dataCompleteDTO) {
        dataCompleteService.updateOrSaveDataComplete(dataCompleteDTO);
        return Result.success();
    }

    @Resource
    private InitDataService initDataService;

    /**
     * 同步中台数据
     */
    @PostMapping("/syncWorkOrder")
    public Result<Void> syncWorkOrder()  {
        log.info("同步中台数据");
        initDataService.syncWorkOrder();
        return Result.success();
    }

}
