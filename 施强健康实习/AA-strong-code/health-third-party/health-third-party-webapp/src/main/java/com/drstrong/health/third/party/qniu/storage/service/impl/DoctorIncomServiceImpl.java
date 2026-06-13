package com.drstrong.health.third.party.qniu.storage.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.esign.asign.remote.plus.UserRemotePlusService;
import com.drstrong.health.third.party.esign.asign.utils.ASignUtils;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.AsignNotifyResultRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.third.party.model.storage.qniu.constant.QniuConstant;
import com.drstrong.health.third.party.qniu.storage.service.IDoctorIncomeService;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;

/**
 * @author lishixuan@cnstrong.cn
 * @since 2022/9/18
 */
@Slf4j
@Service
public class DoctorIncomServiceImpl implements IDoctorIncomeService {


    @Resource
    private StorageClient storageClient;

    private static Integer DOCTOR_SUNSHINE_INCOME_TYPE = 2;


    @Override
    public Result<String> uploadDoctorIncome(MultipartFile file, Integer year, Integer month, Integer modelType) {
        //文件加时间戳不覆盖
        long l = System.currentTimeMillis();
        String format = String.format("%s年%s月", year, month);
        log.info("本次医生收入明细文件上传日期为：{}", format);
        String fileSuffix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        String fileName = String.format("%s-%s医生收入%s",format,l,fileSuffix);
        String uploadPath = QniuConstant.DOCTOR_INCOME_PATH + "/" + fileName;
        if(ObjectUtil.isNotNull(modelType) && ObjectUtil.equals(DOCTOR_SUNSHINE_INCOME_TYPE, modelType)){
            uploadPath = QniuConstant.DOCTOR_SUNSHINE_INCOME_PATH + "/" + fileName;
        }
        String finalUploadPath = uploadPath.substring(1);
        try {
            log.info("医生收入明细上传七牛云 finalUploadPath:{}", finalUploadPath);
            String result = storageClient.upload(finalUploadPath, file.getInputStream());
            log.info("医生收入明细上传七牛云 result:{}", result);
            Result<String> success = Result.success();
            success.data(result);
            return success;
        } catch (Exception e) {
            log.error("上传七牛云异常 finalUploadPath:{}", finalUploadPath, e);
            return Result.failed("医生收入明细上传七牛云失败");
        }
    }

}
