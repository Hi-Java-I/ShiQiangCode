package com.drstrong.health.third.party.letao.controller;

import cn.strong.common.base.Page;
import com.drstrong.health.third.party.letao.remote.plus.LetaoRemotePlusService;
import com.drstrong.health.third.party.model.letao.response.DoctorServiceResponse;
import com.drstrong.health.third.party.remote.api.letao.DoctorServiceDataRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/10/23
 */
@RestController
@RequestMapping("/inner/letao")
@Slf4j
public class LetaoController implements DoctorServiceDataRemoteApi {
    @Resource
    private LetaoRemotePlusService plusService;

    @Override
    public Page<DoctorServiceResponse> doctorLevelAndServiceCnt(String month, Integer curPage, Integer pageSize) {
        return plusService.doctorLevelAndServiceCnt(month, curPage, pageSize);
    }




}
