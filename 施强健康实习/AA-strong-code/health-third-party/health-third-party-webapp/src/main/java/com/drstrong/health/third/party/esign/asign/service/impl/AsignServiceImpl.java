package com.drstrong.health.third.party.esign.asign.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.third.party.esign.asign.remote.plus.UserRemotePlusService;
import com.drstrong.health.third.party.esign.asign.service.IAsignService;
import com.drstrong.health.third.party.esign.asign.utils.ASignUtils;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.AsignNotifyResultRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.third.party.model.storage.qniu.constant.QniuConstant;
import com.drstrong.health.user.api.UcUserContractFacade;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
@Slf4j
@Service
public class AsignServiceImpl implements IAsignService {

    @Autowired
    private ASignUtils aSignUtils;

    @Autowired
    private UserRemotePlusService userRemotePlusService;

    @Autowired
    private StorageClient storageClient;

    @Value("${img.url}")
    private String imgUrl;

    @Override
    public void createContract(CreateContractRequest createContractRequest) {
        aSignUtils.createContract(createContractRequest.getContractNo(),
                createContractRequest.getContractName(),
                createContractRequest.getContractCode(),
                createContractRequest.getValidityDays(),
                new HashMap<>(createContractRequest.getParam()),
                createContractRequest.getCallback());
    }

    @Override
    public String addSigner(AddSignerRequest addSignerRequest) {
        return aSignUtils.addSigner(addSignerRequest.getContractNo(),
                addSignerRequest.getAccount(),
                addSignerRequest.getSealNo(),
                addSignerRequest.getSignKey(),
                addSignerRequest.getIncludeCompany(),
                addSignerRequest.getSignType());
    }

    @Override
    public void createEsign(CeateEsignRequest ceateEsignRequest) {
        aSignUtils.createSeal(ceateEsignRequest.getSealCode(),
                ceateEsignRequest.getIdCard(),
                ceateEsignRequest.getImagePath());
    }

    @Override
    public String signResult(AsignNotifyResultRequest paramVO) {
        log.info("[爱签]-签署结果通知 body:{}", paramVO);
        if (paramVO == null) {
            return "sign err";
        }
        //下载签署合同，并上传七牛云，获取URL地址
        String contractNo = paramVO.getContractNo();
        String[] arr = paramVO.getContractNo().split("_");
        // 路径：/electronic/contract/D/6033060/SQ/
        String downloadPath = QniuConstant.CONTRACT_BASE_PATH + "/" + arr[0] + "/" + arr[1] + "/" + arr[2] + "/";
        String fileName = contractNo + ".pdf";
        byte[] fileBytes = aSignUtils.downloadContract(contractNo, QniuConstant.BATH_PATH + downloadPath + fileName);
        // 将文件上传到七牛云
        String uploadPath = downloadPath + fileName;
        // 去掉首字符/, 七牛云上传路径首字符不能是/
        String finalUploadPath = uploadPath.substring(1);
        try {
            log.info("上传七牛云 finalUploadPath:{}", finalUploadPath);
            String result = storageClient.upload(finalUploadPath, fileBytes);
            log.info("上传七牛云 result:{}", result);
            //回调入库
            AsignContractReceiveRequest asignContractReceiveRequest = BeanUtil.toBean(paramVO, AsignContractReceiveRequest.class);
            asignContractReceiveRequest.setContractUrl(imgUrl + uploadPath);
            return userRemotePlusService.asignContractReceive(asignContractReceiveRequest).getMsg();
        } catch (Exception e) {
            log.error("上传七牛云异常 finalUploadPath:{}", finalUploadPath, e);
        }
        return "sign err";
    }

    @Override
    public String getContractPwdSignUrl(String contractNo) {
        return aSignUtils.getContractPwdSignUrl(contractNo);
    }
}
