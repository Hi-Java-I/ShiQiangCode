package com.drstrong.health.third.party.qniu.storage.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.qniu.storage.service.IDoctorIncomeService;
import com.drstrong.health.third.party.remote.api.qniu.storage.QniuStorageRemoteApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * @author lishixuan@cnstrong.cn
 * @since 2022/9/18
 */
@RestController
@RequestMapping("/qniu/storage")
public class DoctorIncomeController implements QniuStorageRemoteApi {


    @Resource
    private IDoctorIncomeService doctorIncomeService;

    @Override
    public Result<String> uploadDoctorIncome(MultipartFile file, Integer year, Integer month, Integer modelType) {
        return doctorIncomeService.uploadDoctorIncome(file, year, month, modelType);
    }
}
