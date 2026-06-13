package com.drstrong.health.third.party.esign.asign.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.ancun.netsign.client.NetSignClient;
import com.ancun.netsign.model.*;
import com.ancun.netsign.utils.RSAUtils;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.finance.model.constant.EsignConstant;
import com.drstrong.health.third.party.esign.asign.properties.AsignProperties;
import com.drstrong.health.third.party.model.esign.asign.constant.AsignConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * 爱签调用工具类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/16
 */
@Slf4j
@Component
public class ASignUtils {

    @Autowired
    private AsignProperties asignProperties;

    /**
     * 创建合同
     */
    public void createContract(String contractNo, String contractName, String contractCode, Integer validityDays, Map<String, String> param, String callback) {
        String templateNo = asignProperties.getTemplateNoMap().get(contractCode);
        log.info("调用爱签-创建合同,contractNo:{},contractName:{},validityDays:{},templateNo:{},param:{},callback:{}", contractNo, contractName, validityDays, templateNo, param, callback);
        ContractInput contractInput = new ContractInput();
        //合同ID
        contractInput.setContractNo(contractNo);
        //合同名称
        contractInput.setContractName(contractName);
        //合同有效期天数
        contractInput.setValidityTime(Optional.ofNullable(validityDays).orElse(AsignConstant.DEFAULT_VALIDITY_DAYS));
        //签约方式，1：无序签约 2：顺序签约（默认普通签约）
        contractInput.setSignOrder(1);
        //合同签署完成后回调通知地址
        contractInput.setNotifyUrl(callback);
        //合同模板列表
        ContractInput.Template template = new ContractInput.Template();
        List<ContractInput.Template> templates = new ArrayList<>();
        //合同模板编号
        template.setTemplateNo(templateNo);
        //合同模板填充数据
        template.setFillData(param);
        templates.add(template);
        contractInput.setTemplates(templates);
        NetSignClient netSignClient = new NetSignClient(asignProperties.getAddr(), asignProperties.getAppKey(), asignProperties.getPrivateKey());
        ApiRespBody apiRespBody = netSignClient.createContract(contractInput);
        if (!isSuccess(apiRespBody)) {
            log.warn("调用爱签-创建合同失败 contractNo:{}, templateNo:{}, acErrCode:{}, msg:{}", contractNo, templateNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException("调用爱签-创建合同失败:" + apiRespBody.getMsg());
        }
        log.info("调用爱签--创建合同成功 contractNo:{}, result:{}", contractNo, JSONObject.toJSON(apiRespBody.getData()));
    }

    /**
     * 合同签章
     */
    public String addSigner(String contractNo, String account, String sealNo, String signKey, Integer includeCompany, Integer signType) {
        log.info("调用爱签-发起预签署,contractNo:{},account:{},signType:{}", contractNo, account, signType);
        List<ContractUserInput> userInputList = new ArrayList<>();
        ContractUserInput contractUserInput = new ContractUserInput();
        //合同唯一编码
        contractUserInput.setContractNo(contractNo);
        //
        contractUserInput.setSealNo(sealNo);
        //唯一识别码（对应签章唯一标识码，idNo）
        contractUserInput.setAccount(account);
        //签约方式，1：无序签约 2：顺序签约（默认普通签约）
        contractUserInput.setSignOrder(1);
        //2-无感知签章 3-有感知签章
        contractUserInput.setSignType(signType);
        //1:短信验证码签约 2：签约密码签约
        contractUserInput.setValidateType(2);
        //合同全部签署完成后是否通知用户，0：否 1：是
        contractUserInput.setIsNoticeComplete(1);
        //0：否（默认） 1：是，是否添加日期水印（距离底部10px）的正中央位置
        contractUserInput.setWaterMark(1);
        //0：否(默认) 1：是 是否需要密码签署页;
        contractUserInput.setNeedPwdSignH5(1);
        //在合同签章签约策略
        List<UserSignStrategyInput> strategyInputs = new ArrayList<>(5);
        UserSignStrategyInput userSignStrategyInput = new UserSignStrategyInput();
        //附件编号 页码
        userSignStrategyInput.setAttachNo(1);
        // 定位方式：2 坐标签章，3 关键字签章，4 模板坐标签章
        userSignStrategyInput.setLocationMode(4);
        //模板设定关键字
        userSignStrategyInput.setSignKey(Optional.ofNullable(signKey).orElse(EsignConstant.USER_TYPE_TAX_NAME));
        strategyInputs.add(userSignStrategyInput);
        contractUserInput.setSignStrategyList(strategyInputs);
        if (YesNoEnum.isYes(includeCompany)) {
            //包含公司签章
            insertCompanySignature(userInputList, contractNo);
        }
        userInputList.add(contractUserInput);
        NetSignClient netSignClient = new NetSignClient(asignProperties.getAddr(), asignProperties.getAppKey(), asignProperties.getPrivateKey());
        ApiRespBody<ContractOutput> apiRespBody = netSignClient.addSigner(userInputList);
        log.info("调用爱签-发起预签署返回body:{}", apiRespBody);
        if (!isSuccess(apiRespBody)) {
            log.warn("调用爱签-发起预签失败 account:{},acErrCode:{}, msg:{}", account, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException("调用爱签-电子签名预签署失败:" + apiRespBody.getMsg());
        }
        ContractOutput res = apiRespBody.getData();
        log.info("调用爱签--电子签名预签署成功 contractNo:{}, result:{}", contractNo, JSONObject.toJSON(res));
        if (AsignConstant.SIGNATURE_WITHOUT_PERCEPTION.equals(signType)) {
            return null;
        }
        return apiRespBody.getData().getSignUser().get(0).getPwdSignUrl();
    }

    /**
     * 查询合同信息
     */
    public String getContractPwdSignUrl(String contractNo) {
        log.info("调用爱签-查询合同信息,contractNo:{}", contractNo);
        NetSignClient netSignClient = new NetSignClient(asignProperties.getAddr(), asignProperties.getAppKey(), asignProperties.getPrivateKey());
        ApiRespBody<ContractOutput> apiRespBody = netSignClient.getContractInfo(contractNo);
        System.out.println(JSONObject.toJSONString(apiRespBody));
        log.info("调用爱签-查询合同信息body:{}", apiRespBody);
        if (!isSuccess(apiRespBody)) {
            log.warn("调用爱签-查询合同信息失败 contractNo:{},acErrCode:{}, msg:{}", contractNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException("调用爱签-查询合同信息失败:" + apiRespBody.getMsg());
        }
        ContractOutput res = apiRespBody.getData();
        log.info("调用爱签-查询合同信息成功 contractNo:{}, result:{}", contractNo, JSONObject.toJSON(res));
        List<SignUserOutput> signUser = apiRespBody.getData().getSignUser();
        return StrUtil.isEmpty(signUser.get(0).getPwdSignUrl()) ? signUser.get(1).getPwdSignUrl() : signUser.get(0).getPwdSignUrl();
    }

    /**
     * 创建图片签章
     *
     * @param sealCode
     * @param idCard
     * @param imagePath
     */
    public void createSeal(String sealCode, String idCard, String imagePath) {
        UserSealInput userSealInput = new UserSealInput();
        userSealInput.setAccount(idCard);
        userSealInput.setSealName(EsignConstant.USER_TYPE_TAX_NAME);
        userSealInput.setSealNo(sealCode);
        userSealInput.setIsDefault(1);

        FileDto sealImage = new FileDto();
        String fileName = imagePath.substring(imagePath.lastIndexOf("/") + 1);
        sealImage.setFileName(fileName);
        sealImage.setFilePath(imagePath);

        List<FileDto> files = new ArrayList<>();
        files.add(sealImage);
        MuiltFile muiltFile = new MuiltFile();
        muiltFile.setFileDtoList(files);
        muiltFile.setParamFileName("image");
        userSealInput.setImage(muiltFile);

        NetSignClient netSignClient = new NetSignClient(asignProperties.getAddr(), asignProperties.getAppKey(), asignProperties.getPrivateKey());
        log.info("调用爱签-创建签名用户图章 imagePath:{}, apiReqBody:{}", imagePath, JSONObject.toJSON(userSealInput));
        ApiRespBody apiRespBody = netSignClient.createSeal(userSealInput);
        log.info("调用爱签-创建签名用户图章 imagePath:{}, apiRespBody:{}", imagePath, JSONObject.toJSON(apiRespBody));
        if (!isSuccess(apiRespBody)) {
            log.warn("调用爱签-创建签名用户图章 request:{},acErrCode:{}, msg:{}", JSONObject.toJSON(userSealInput), apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException("调用爱签-创建签名用户图章失败:" + apiRespBody.getMsg());
        }
    }

    /**
     * 下载签署文档，并返回文件字节数组。
     */
    public byte[] downloadContract(String contractNo, String dirPath) throws BusinessException {
        File file = new File(dirPath);
        if (!file.exists()) {
            try {
                FileUtils.forceMkdirParent(file);
            } catch (IOException e) {
                log.error("目录创建失败 contractNo,{}, path:{}", contractNo, dirPath);
            }
        }
        NetSignClient netSignClient = new NetSignClient(asignProperties.getAddr(), asignProperties.getAppKey(), asignProperties.getPrivateKey());
        ApiRespBody<DownloadContractOutput> apiRespBody = netSignClient.downloadContract(contractNo, dirPath);
        if (!isSuccess(apiRespBody)) {
            log.warn("调用爱签-下载文件失败 contractNo:{}, acErrCode:{}, msg:{}", contractNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException("调用爱签-下载文件失败:" + apiRespBody.getMsg());
        }
        log.info("调用爱签-文件下载完成 contractNo:{}, path:{}, md5:{}, size:{}", contractNo, dirPath, apiRespBody.getData().getMd5(),
                apiRespBody.getData().getSize());
        return apiRespBody.getData().getData();
    }

    /**
     * 签名检查
     */
    public boolean rsaSignCheck(String sign, String body) {
        boolean check = RSAUtils.rsaSignCheck(sign, body, asignProperties.getPublicKey());
        log.info("签名检查结果：{}", check);
        return check;
    }

    /**
     * 爱签调用校验是否成功
     */
    private boolean isSuccess(ApiRespBody apiRespBody) {
        return apiRespBody != null && apiRespBody.getCode() == AsignConstant.SUCCESS_CODE;
    }

    /**
     * 添加公司签章
     */
    private void insertCompanySignature(List<ContractUserInput> userInputList, String contractNo) {
        ContractUserInput contractUserInput2 = new ContractUserInput();
        //合同唯一编码
        contractUserInput2.setContractNo(contractNo);
        //唯一识别码（对应签章唯一标识码，idNo）
        contractUserInput2.setAccount(asignProperties.getSqAccount());
        //2-无感知签章 3-有感知签章
        contractUserInput2.setSignType(2);
        //合同签章签约策略
        List<UserSignStrategyInput> strategyInputs2 = new ArrayList<>(5);
        UserSignStrategyInput userSignStrategyInput2 = new UserSignStrategyInput();
        //附件编号 页码
        userSignStrategyInput2.setAttachNo(1);
        // 定位方式：2 坐标签章，3 关键字签章，4 模板坐标签章
        userSignStrategyInput2.setLocationMode(4);
        //模板设定关键字
        userSignStrategyInput2.setSignKey(AsignConstant.DEFAULT_COMPANY_SEAL_NAME);
        strategyInputs2.add(userSignStrategyInput2);
        contractUserInput2.setSignStrategyList(strategyInputs2);
        userInputList.add(contractUserInput2);
    }

    public static void main1(String[] args) {

        NetSignClient netSignClient = new NetSignClient("https://prev.asign.cn/", "183815408", "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAmt2jO6Z5uwRFM+bdRBXoHcjpdWpUDvwI05py3kZvfcg7ahUJkz4cQvCUaLVMFvH4LyefiA5ER2q7S87653yYMQIDAQABAkBzD4Eb7JA89utDqJ902qHen0t1RU6242LbdMErjEGBvXjzOvLpigUaB8gSR+o1r+damPQJdZWbR4+8EBvK1FORAiEA9EgQVjzmhFXEjsCLo/gWlbnjQhyByV7ZEotosBlm/bsCIQCiS32HTC4AwvBT1gzyr11zWmjxizYtYwV6NryvUE1tAwIgQjh+5UHhI6K0hBZCRJLuXGxl5PghXtttcQ+Fs6dPOh0CIGAq/10WpQPKf4IOCmobw/JAloLajOXkETDUEoaHvPllAiAsYPUVC4fmNW53YeDJiCcQ9yl/WbH6mktfzVl011KBcA==");

        String contractNo = "D_6025817_SQ_1977";

        ContractInput contractInput = new ContractInput();
        //合同ID
        contractInput.setContractNo(contractNo);
        //合同名称
        contractInput.setContractName("委托授权协议-小李");
        //合同有效期天数
        contractInput.setValidityTime(30);
        //签约方式，1：无序签约 2：顺序签约（默认普通签约）
        contractInput.setSignOrder(1);
        contractInput.setNotifyUrl("http://apitest.drstrong.cn/health-third-party/callback/asign/contract/receive");
        //合同模板列表
        ContractInput.Template template = new ContractInput.Template();
        List<ContractInput.Template> templates = new ArrayList<>();
        //合同模板编号
        template.setTemplateNo("TN9B2BEB781C8F4178BD425C748580282B");
        //合同模板填充数据
        Map<String, String> map = new HashMap<>(5);
        map.put("身份证号", "42900419980105554X");
        map.put("姓名", "丸纸");
        template.setFillData(map);
        templates.add(template);
        contractInput.setTemplates(templates);

        System.out.println(JSONObject.toJSONString(netSignClient.createContract(contractInput)));


        List<ContractUserInput> userInputList = new ArrayList<>();
        ContractUserInput contractUserInput = new ContractUserInput();
        //合同唯一编码
        contractUserInput.setContractNo(contractNo);
        //唯一识别码（对应签章唯一标识码，idNo）
        contractUserInput.setAccount("372522196510190018");
        //签约方式，1：无序签约 2：顺序签约（默认普通签约）
        contractUserInput.setSignOrder(1);
        //0：否（默认） 1：是，是否添加日期水印（距离底部10px）的正中央位置
        contractUserInput.setWaterMark(1);
        //2-无感知签章 3-有感知签章
        contractUserInput.setSignType(3);
        //1:短信验证码签约 2：签约密码签约
        contractUserInput.setValidateType(2);
        //合同全部签署完成后是否通知用户，0：否 1：是
        contractUserInput.setIsNoticeComplete(0);
        //0：否(默认) 1：是 是否需要密码签署页;
        contractUserInput.setNeedPwdSignH5(1);
        //合同签章签约策略
        List<UserSignStrategyInput> strategyInputs = new ArrayList<>(5);
        UserSignStrategyInput userSignStrategyInput3 = new UserSignStrategyInput();
        //附件编号 页码
        userSignStrategyInput3.setAttachNo(1);
        // 定位方式：2 坐标签章，3 关键字签章，4 模板坐标签章
        userSignStrategyInput3.setLocationMode(4);
        //模板设定关键字
        userSignStrategyInput3.setSignKey("电子合同签署专用章");
        strategyInputs.add(userSignStrategyInput3);

        contractUserInput.setSignStrategyList(strategyInputs);

        ContractUserInput contractUserInput2 = new ContractUserInput();
        //合同唯一编码
        contractUserInput2.setContractNo(contractNo);
        //唯一识别码（对应签章唯一标识码，idNo）
        contractUserInput2.setAccount("sq1234");
        //2-无感知签章 3-有感知签章
        contractUserInput2.setSignType(2);
        //合同签章签约策略
        List<UserSignStrategyInput> strategyInputs2 = new ArrayList<>(5);
        UserSignStrategyInput userSignStrategyInput2 = new UserSignStrategyInput();
        //附件编号 页码
        userSignStrategyInput2.setAttachNo(1);
        // 定位方式：2 坐标签章，3 关键字签章，4 模板坐标签章
        userSignStrategyInput2.setLocationMode(4);
        //模板设定关键字
        userSignStrategyInput2.setSignKey("电子专用章");
        strategyInputs2.add(userSignStrategyInput2);
        contractUserInput2.setSignStrategyList(strategyInputs2);
        userInputList.add(contractUserInput2);

        userInputList.add(contractUserInput);
        System.out.println(JSONObject.toJSONString(netSignClient.addSigner(userInputList)));


        ApiRespBody<DownloadContractOutput> list = netSignClient.downloadContract(contractNo, "D:\\contract2.pdf");
//        System.out.println(JSONObject.toJSONString(list));

        ApiRespBody<ContractOutput> contractStatus = netSignClient.getContractInfo(contractNo);
        System.out.println(JSONObject.toJSONString(contractStatus));
    }

}
