package com.naiterui.ehp.bs.recommend.util;

import com.alibaba.fastjson.JSONObject;
import com.ancun.netsign.client.NetSignClient;
import com.ancun.netsign.model.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author guoyongxiang
 * @date 2019-07-17 14:32
 * @since 1.0.0
 */
public class RecomSignAcsignUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecomSignAcsignUtil.class);

    private static final String APP_KEY = ConfigUtil.getString("esign.appkey.acsign");
    private static final String PRIVATE_KEY = ConfigUtil.getString("esign.privatekey.acsign");
    private static final String ADDR = ConfigUtil.getString("esign.apiurl.acsign");

    /**
     * 处方文件编号用户类型-机构
     */
    public static final String USER_TYPE_ORG = "10";

    /**
     * 处方文件编号用户类型-医生
     */
    public static final String USER_TYPE_DR = "0";
    /**
     * 处方文件编号用户类型-药师
     */
    public static final String USER_TYPE_PH = "1";

    /**
     * 用户类型-个人用户
     */
    private static final int USER_TYPE_PERSONAL = 2;
    /**
     * 身份认证类型-身份证
     */
    private static final int USER_IDENTIFY_TYPE = 1;


    /**
     * 大陆身份证
     */
    public static final int USER_IDENTIFY_TYPE_MAINLAND = 1;

    /**
     *台湾居民来往内地通行证
     */
    public static final int USER_IDENTIFY_TYPE_TAIWAN = 2;

    /**
     * 港澳居民往来内地通行证
     */
    public static final int USER_IDENTIFY_TYPE_HONG_KONG = 3;


    /**
     * 香港身份证前缀
     */
    public static final String HONG_KONG_PREFIX= "81";

    /**
     *澳门身份证前缀
     */
    public static final String MACAO_PREFIX= "82";

    /**
     * 台湾身份证前缀
     */
    public static final String TAIWAN_PREFIX = "83";

    /**
     * 签章类型-无感知签章
     */
    private static final int YES_AUTHORIZE_SIGN = 2;

    /**
     * 签章类型-有感知(可视)
     */
    private static final int SIGN_TYPE_VISUAL = 3;
    /**
     * 签章定位方式-坐标定位
     */
    private static final int SIGN_LOCATION_MODE = 2;
    /**
     * 签约验证方式-密码
     */
    private static final int SIGN_VALIDATE_TYPE = 2;

    private static final int SUCCESS_CODE = 100000;

    private static final int ERR_CODE_USER_EXIST = 100021;
    private static final int ERR_CODE_USERID_EXIST = 100024;
    /**
     * 签署人重复
     */
    private static final int ERR_CODE_SIGNER_REPEAT = 100074;
    /**
     * 签约文件编号重复
     */
    private static final int ERR_CODE_CONTRACT_REPEAT = 100055;
    /**
     * 文件已签署
     */
    private static final int ERR_CODE_CONTRACT_SIGNED = 100070;
    /**
     * 签署密码错误
     */
    private static final int ERR_CODE_SIGN_PWD_ERROR = 100601;


    private static NetSignClient netSignClient = new NetSignClient(ADDR, APP_KEY, PRIVATE_KEY);

    /**
     * 签约模式-WEB
     */
    public static final int SIGN_MODE_WEB = 0;
    /**
     * 签约模式-移动端
     */
    public static final int SIGN_MODE_MOBILE = 1;
    /**
     * 签约结果-已签约（0：等待签约 1：签约中 2：已签约 3：过期 4：拒签 -1：删除 -2：状态异常）
     */
    public static final int SIGN_RESULT_SUCCESS = 2;


    /**
     * 用户同步
     *
     * @param name
     * @param idNo
     * @param phone
     * @param sealImagePath 指定签章图片，本地存储绝对路径(非必填)
     *
     * @throws BusinessException
     */

    public static String addUser(String name, String idNo, String phone, String sealImagePath, Integer idType) throws BusinessException {

        // 设置用户信息
        UserInput userInput = new UserInput();
        userInput.setAccount(idNo);


        userInput.setName(name);
        userInput.setIdCard(idNo);
        userInput.setMobile(phone);
        userInput.setIdentifyType(USER_IDENTIFY_TYPE);
        userInput.setIsSignPwdNotice(1);
        //addUserRequest.setIdentifyMobile(phone);
        if (Objects.nonNull(idType)){
            userInput.setIdCardType(idType);
        }

        String acPhone = phone;
        // 发起用户注册
        long start = System.currentTimeMillis();
        ApiRespBody apiRespBody = netSignClient.addPersonalUser(userInput);
        LOGGER.info("==调用爱签创建用户，接口请求结束 cost:{}, phone:{}, name:{}, resp:{}", System.currentTimeMillis() - start, phone, name, apiRespBody);
        if (!isSuccess(apiRespBody)) {
            if (apiRespBody.getCode() != ERR_CODE_USER_EXIST && apiRespBody.getCode() != ERR_CODE_USERID_EXIST) {
                LOGGER.warn("调用爱签创建用户-失败 phone:{}, name:{}, idNo:{}, acErrCode:{}, msg:{}", phone, name, idNo, apiRespBody.getCode(),
                        apiRespBody.getMsg());
                throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED, apiRespBody.getMsg());
            }
            LOGGER.warn("调用爱签创建用户-爱签用户已存在,本次创建未执行,正在发起用户信息校验 phone:{}, name:{}", phone, name);
            acPhone = getUser(name, idNo);
            if (acPhone == null) {
                LOGGER.warn("调用爱签创建用户-爱签用户已存在, 信息核对未通过，实名信息错误 phone:{}, name:{}, idNo:{}", phone, name, idNo);
                throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED, "爱签用户创建失败，用户实名信息错误");
            }
            LOGGER.info("调用爱签创建用户-爱签用户已存在, 信息校验通过，用户身份信息入库 phone:{}, acPhone:{}, name:{}", phone, acPhone, name);
        } else {
            LOGGER.info("调用爱签创建用户成功 phone:{}, name:{}", phone, name);
        }

        // 设置签章图片
        if (sealImagePath != null) {
            long sealStart = System.currentTimeMillis();
            addUserSeal(System.currentTimeMillis() + "", idNo, sealImagePath);
            LOGGER.info("调用爱签创建用户图章，接口请求结束 cost:{}, phone:{}, name:{}", System.currentTimeMillis() - sealStart, phone, name);

        }

        return acPhone;
    }

    /**
     * 查询用户是否存在(或信息是否正确)
     *
     * @param name
     * @param idNo
     *
     * @return 手机号
     */

    private static String getUser(String name, String idNo) {
        ApiRespBody<SignUserOutput> apiRespBody = netSignClient.getUser(idNo);
        if (!isSuccess(apiRespBody)) {
            LOGGER.info("查询爱签用户信息 name:{}, idNo:{}, acErrCode:{}, msg:{}", name, idNo, apiRespBody.getCode(), apiRespBody.getMsg());
            return null;
        }
        return apiRespBody.getData().getMobile();
    }

    /**
     * 上传签署单
     *
     * @param contractNo      签署单号
     * @param validityDays    待签文件有效期(天)
     * @param filePath        原始文件路径(首次签署的文件，二次签署时不传)
     * @param firstContractNo 首次签署时的签署单号(对已签文件进行二次签署时使用)
     * @param callback        签署结果通知url
     */
    public static ApiRespBody createContract(String contractNo, Integer validityDays,
                                      String filePath, String firstContractNo, String callback) throws BusinessException {
        ContractInput contractInput = new ContractInput();
        contractInput.setNotifyUrl(callback);
        contractInput.setContractNo(contractNo);
        contractInput.setContractName(contractNo);
        contractInput.setSignOrder(2);
        contractInput.setValidityTime(validityDays);

        LOGGER.info("调用爱签盖公司章 createContract filePath={}, contractNo={}, ", filePath, contractNo);
        if (!StringUtils.isBlank(filePath)) {
            String fileName = filePath.substring(filePath.lastIndexOf("/") + 1);
            FileDto fileDto = new FileDto();
            fileDto.setFileName(fileName);
            fileDto.setFilePath(filePath);
            List<FileDto> fileDtos = new ArrayList<>();
            fileDtos.add(fileDto);
            contractInput.setContractFiles(fileDtos);
        } else {
            List<ContractInput.Template> templates = new ArrayList<>();
            ContractInput.Template template = new ContractInput.Template();
            template.setContractNo(firstContractNo);
            templates.add(template);
            contractInput.setTemplates(templates);
        }
        ApiRespBody apiRespBody = netSignClient.createContract(contractInput);
        if (!isSuccess(apiRespBody)) {
            if (apiRespBody.getCode() == ERR_CODE_CONTRACT_REPEAT) {
                LOGGER.warn("调用爱签-发起预签署失败-签署单号重复 contractNo:{}, firstContractNo:{}, acErrCode:{}, msg:{}", contractNo, firstContractNo, apiRespBody.getCode(),
                        apiRespBody.getMsg());
                throw new BusinessException(ExceptionCodes.ESIGN_FILE_SN_REPEAT);
            }
            LOGGER.warn("调用爱签-发起预签失败 contractNo:{}, firstContractNo:{}, acErrCode:{}, msg:{}", contractNo, firstContractNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_PRE_SIGN_FAILED, "电子签名预签署失败:" + apiRespBody.getMsg());
        }
        return apiRespBody;
    }

    public static String addSignerNew(String account, int signMode, String contractNo, int signType, String userType) {
        // 签署开始
        LOGGER.info("调用爱签addSignerNew 签署 contractNo:{}, signType={}, userType={}",contractNo, signType, userType);
        List<ContractUserInput> userInputList = new ArrayList<>();
        ContractUserInput contractUserInput = new ContractUserInput();
        contractUserInput.setContractNo(contractNo);
        contractUserInput.setAccount(account);
        contractUserInput.setSignOrder(1);
        contractUserInput.setNeedPwdSignH5(signMode);
        //  2-无感知签章 3-有感知签章
        contractUserInput.setSignType(signType);

        // 1:短信验证码签约 2：签约密码签约
        contractUserInput.setValidateType(SIGN_VALIDATE_TYPE);
        contractUserInput.setIsNoticeComplete(0);
        contractUserInput.setWaterMark(1);

        // 签章定位
        List<UserSignStrategyInput> userSignStrategyInputList = new ArrayList<>();
        UserSignStrategyInput userSignStrategyInput = new UserSignStrategyInput();
        userSignStrategyInput.setAttachNo(1);

        // 2 坐标定位 3 关键字签章 4 模板坐标签章（该方式仅支持模板文件）
        userSignStrategyInput.setLocationMode(SIGN_LOCATION_MODE);
        // 签章页码（定位方式为坐标签章时必传）
        userSignStrategyInput.setSignPage(1);
        if (RecomSignAcsignUtil.USER_TYPE_DR.equals(userType)) {
            // 595,842
            // 移动端-医师章 425,105
            userSignStrategyInput.setSignX(0.69d);
            userSignStrategyInput.setSignY(0.88d);
        } else if (RecomSignAcsignUtil.USER_TYPE_ORG.equals(userType)) {
            // 公司机构盖章 不加水印
            userSignStrategyInput.setSignX(0.6d);
            userSignStrategyInput.setSignY(0.3d);
            contractUserInput.setWaterMark(null);
        } else if (RecomSignAcsignUtil.USER_TYPE_PH.equals(userType)) {
            // PC-药师章
            userSignStrategyInput.setSignX(0.23d);
            userSignStrategyInput.setSignY(0.96d);
        }

        userSignStrategyInputList.add(userSignStrategyInput);
        contractUserInput.setSignStrategyList(userSignStrategyInputList);
        userInputList.add(contractUserInput);
        ApiRespBody<ContractOutput> apiRespBody = netSignClient.addSigner(userInputList);
        LOGGER.info("调用爱签addSignerNew 调用爱签发起预签署返回body:{}",apiRespBody);
        if (apiRespBody == null || apiRespBody.getCode() != SUCCESS_CODE) {
            if (apiRespBody.getCode() == ERR_CODE_SIGNER_REPEAT) {
                LOGGER.warn("调用爱签addSignerNew -发起预签署失败-签署人重复 idNo:{}, acErrCode:{}, msg:{}", account, apiRespBody.getCode(), apiRespBody.getMsg());
                throw new BusinessException(ExceptionCodes.ESIGN_FILE_SN_REPEAT);
            }
            LOGGER.warn("调用爱签addSignerNew -发起预签失败 account:{}, acErrCode:{}, msg:{}", account, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_PRE_SIGN_FAILED, "电子签名预签署失败:" + apiRespBody.getMsg());
        }

        ContractOutput res = apiRespBody.getData();
        LOGGER.info("调用爱签addSignerNew 电子签名预签署成功 contractNo:{}, result:{}", contractNo, JSONObject.toJSON(res));
        String eSginLink = "";
        if(signType == 3){
            LOGGER.info("调用爱签addSignerNew 未开通免签返回签名链接,contractNo:{}", contractNo);
            eSginLink = apiRespBody.getData().getSignUser().get(0).getPwdSignUrl();
        }
        return eSginLink;
    }

    /**
     * 发起预签署
     *
     * @param name         用户姓名
     * @param idNo         用户身份证号value
     * @param signMode     签署模式({@link com.naiterui.ehp.bs.recommend.util.RecomSignAcsignUtil#SIGN_MODE_WEB} 或
     *                     {@link com.naiterui.ehp.bs.recommend.util.RecomSignAcsignUtil#SIGN_MODE_MOBILE})
     * @param contractNo   签署单号（需全局唯一）
     * @param validityDays 待签文件有效期(天)
     * @param filePath     原始文件路径
     * @param callback     签署结果通知url
     *
     * @return 签署页链接地址
     *
     * @throws BusinessException
     */
    public static String addSigner(String name, String idNo, Integer signMode, String contractNo, Integer authorizeSign) throws BusinessException {

        LOGGER.info("调用爱签发起预签署,name:{},idNo:{},signMode:{},contractNo:{},authorizeSign:{}",name,idNo,signMode,contractNo,authorizeSign);
        List<ContractUserInput> userInputList = new ArrayList<>();
        ContractUserInput contractUserInput = new ContractUserInput();
        contractUserInput.setContractNo(contractNo);
        contractUserInput.setAccount(idNo);
        contractUserInput.setSignOrder(1);
        contractUserInput.setNeedPwdSignH5(signMode);
        //  2-无感知签章 3-有感知签章
        contractUserInput.setSignType(SIGN_TYPE_VISUAL);
        if(Objects.equals(PropertyValueConstants.YES_AUTHORIZATION_SIGN, authorizeSign)){
            contractUserInput.setSignType(YES_AUTHORIZE_SIGN);
        }
        // 1:短信验证码签约 2：签约密码签约
        contractUserInput.setValidateType(SIGN_VALIDATE_TYPE);
        contractUserInput.setIsNoticeComplete(0);
        contractUserInput.setWaterMark(1);

        List<UserSignStrategyInput> userSignStrategyInputList = new ArrayList<>();
        // 签章定位
        UserSignStrategyInput userSignStrategyInput = new UserSignStrategyInput();
        userSignStrategyInput.setAttachNo(1);
        userSignStrategyInput.setLocationMode(SIGN_LOCATION_MODE);
        userSignStrategyInput.setSignPage(1);
        if (RecomSignAcsignUtil.SIGN_MODE_MOBILE == signMode) {
            // 595,842
            // 移动端-医师章 425,105
            userSignStrategyInput.setSignX(0.69d);
            userSignStrategyInput.setSignY(0.88d);
        } else {
            // PC-药师章
            userSignStrategyInput.setSignX(0.23d);
            userSignStrategyInput.setSignY(0.96d);
        }
        userSignStrategyInputList.add(userSignStrategyInput);
        contractUserInput.setSignStrategyList(userSignStrategyInputList);
        userInputList.add(contractUserInput);
        ApiRespBody<ContractOutput> apiRespBody = netSignClient.addSigner(userInputList);
        LOGGER.info("调用爱签发起预签署返回body:{}",apiRespBody);
        if (!isSuccess(apiRespBody)) {
            if (apiRespBody.getCode() == ERR_CODE_SIGNER_REPEAT) {
                LOGGER.warn("调用爱签-发起预签署失败-签署人重复 idNo:{}, name:{}, acErrCode:{}, msg:{}", idNo, name, apiRespBody.getCode(),
                        apiRespBody.getMsg());
                throw new BusinessException(ExceptionCodes.ESIGN_FILE_SN_REPEAT);
            }
            LOGGER.warn("调用爱签-发起预签失败 idNo:{}, name:{}, acErrCode:{}, msg:{}", idNo, name, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_PRE_SIGN_FAILED, "电子签名预签署失败:" + apiRespBody.getMsg());
        }

        ContractOutput res = apiRespBody.getData();
        LOGGER.info("电子签名预签署成功 contractNo:{}, result:{}", contractNo, JSONObject.toJSON(res));
        String eSginLink = "";
        if(Objects.equals(PropertyValueConstants.NO_AUTHORIZATION_SIGN, authorizeSign)){
            LOGGER.info("未开通免签返回签名链接,contractNo:{}", contractNo);
            eSginLink = apiRespBody.getData().getSignUser().get(0).getPwdSignUrl();
        }
        return eSginLink;
    }

    /**
     * 获取修改密码页链接
     *
     * @param idNo
     *
     * @return
     *
     * @throws BusinessException
     */
    public static String getPasswordModifyLink(String idNo) throws BusinessException {

        UserInput userInput = new UserInput();
        userInput.setAccount(idNo);
        ApiRespBody<JSONObject> apiRespBody = netSignClient.startModSignPasswd(userInput);

        if (!isSuccess(apiRespBody)) {
            LOGGER.warn("调用爱签-获取改密链接失败 idNo:{}, acErrCode:{}, msg:{}", idNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_GET_MODIFY_LINK_FIALED);
        }

        return apiRespBody.getData().getString("signUrl");
    }

    /**
     * 下载签署文档
     *
     * @param contractNo 文档ID（需要全域唯一，能区分出原始处方、医师签名、药师签名处方）
     * @param dirPath    下载存储目录
     *
     * @return
     */

    public static void downloadContract(String contractNo, String dirPath) throws BusinessException {
        File file = new File(dirPath);
        if (!file.exists()) {
            try {
                FileUtils.forceMkdirParent(file);
            } catch (IOException e) {
                LOGGER.error("目录创建失败 contractNo,{}, path:{}", contractNo, dirPath);
            }
        }
        ApiRespBody<DownloadContractOutput> apiRespBody = netSignClient.downloadContract(contractNo, dirPath);
        if (!isSuccess(apiRespBody)) {
            LOGGER.warn("调用爱签-下载文件失败 contractNo:{}, acErrCode:{}, msg:{}", contractNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_DOWNLOAD_FILE_FAILED);
        }
        LOGGER.info("调用爱签-文件下载完成 contractNo:{}, path:{}, md5:{}, size:{}", contractNo, dirPath, apiRespBody.getData().getMd5(),
                apiRespBody.getData().getSize());
    }

    /**
     * 下载签署文档，并返回文件字节数组。
     *
     * @param contractNo 文档ID（需要全域唯一，能区分出原始处方、医师签名、药师签名处方）
     * @param dirPath    下载存储目录
     *
     * @return 文件的字节数组
     */

    public static byte[] downloadContractV2(String contractNo, String dirPath) throws BusinessException {
        File file = new File(dirPath);
        if (!file.exists()) {
            try {
                FileUtils.forceMkdirParent(file);
            } catch (IOException e) {
                LOGGER.error("目录创建失败 contractNo,{}, path:{}", contractNo, dirPath);
            }
        }
        ApiRespBody<DownloadContractOutput> apiRespBody = netSignClient.downloadContract(contractNo, dirPath);
        if (!isSuccess(apiRespBody)) {
            LOGGER.warn("调用爱签-下载文件失败 contractNo:{}, acErrCode:{}, msg:{}", contractNo, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_DOWNLOAD_FILE_FAILED);
        }
        LOGGER.info("调用爱签-文件下载完成 contractNo:{}, path:{}, md5:{}, size:{}", contractNo, dirPath, apiRespBody.getData().getMd5(),
                apiRespBody.getData().getSize());
        return apiRespBody.getData().getData();
    }

    /**
     * 获取签署结果
     *
     * @param contractNo
     *
     * @return
     *
     * @throws BusinessException
     */
    public static Integer getContractStatus(String contractNo) throws BusinessException {

        ApiRespBody<ContractOutput> contractStatus = netSignClient.getContractStatus(contractNo);

        if (!isSuccess(contractStatus)) {
            LOGGER.warn("调用爱签-获取签名结果失败 contractNo:{}, acErrCode:{}, msg:{}", contractNo, contractStatus.getCode(), contractStatus.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_GET_SIGN_RESULT_FIALED, contractStatus.getMsg());
        }

        return contractStatus.getData().getStatus();
    }

    /**
     * 药师签署
     *
     * @param contractNo
     * @param idNo
     * @param name
     * @param signPwd
     *
     * @throws BusinessException
     */
    public static void signContract(String contractNo, String idNo, String name, String signPwd) throws BusinessException {
        LOGGER.info("处方签署参数contractNo:{}, idNo:{}, name:{}",contractNo, idNo, name);
        ContractUserInput contractUserInput = new ContractUserInput();
        contractUserInput.setContractNo(contractNo);
        contractUserInput.setAccount(idNo);
        contractUserInput.setSignPwd(signPwd);
        ApiRespBody<ContractOutput> apiRespBody = netSignClient.pwdSign(contractUserInput);
        LOGGER.info("调用爱签返回apiRespBody:{}",apiRespBody);
        if (!isSuccess(apiRespBody)) {
            if (apiRespBody.getCode() == ERR_CODE_CONTRACT_SIGNED) {
                LOGGER.info("调用爱签-文件已签署 contractNo:{}");
                return;
            } else if (apiRespBody.getCode() == ERR_CODE_SIGN_PWD_ERROR) {
                LOGGER.warn("调用爱签-签署失败-签署密码错误 contractNo:{}, idNo:{}, name:{}, acErrCode:{}, msg:{}", contractNo, idNo, name,
                        apiRespBody.getCode(),
                        apiRespBody.getMsg());
                throw new BusinessException(ExceptionCodes.ESIGN_SIGN_PWD_ERR);
            }
            LOGGER.warn("调用爱签-签署失败 contractNo:{}, idNo:{}, name:{}, acErrCode:{}, msg:{}", contractNo, idNo, name, apiRespBody.getCode(),
                    apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_SIGN_FIALED, apiRespBody.getMsg());
        }
        LOGGER.info("药师电子签名完成 contractNo:{}", contractNo);
    }

    /**
     * 修改通知手机号码
     *
     * @param idNo
     * @param name
     * @param phone
     *
     * @throws BusinessException
     */
    public static void updateNotifyMobile(String idNo, String name, String phone) throws BusinessException {
        UserInput userInput = new UserInput();
        userInput.setAccount(idNo);
        userInput.setMobile(phone);
        userInput.setIdCard(idNo);

        ApiRespBody apiRespBody = netSignClient.updateMobile(userInput);
        if (!isSuccess(apiRespBody)) {
            LOGGER.warn("调用爱签-修改通知手机号码失败 idNo:{}, name:{}, acErrCode:{}, msg:{}", idNo, name, apiRespBody.getCode(), apiRespBody.getMsg());
            throw new BusinessException(ExceptionCodes.ESIGN_MODIFY_NOTIFY_PHONE_FIALED, apiRespBody.getMsg());
        }
    }

    /**
     * 创建图片签章
     *
     * @param sealCode
     * @param name
     * @param idCard
     * @param imagePath
     */
    public static void addUserSeal(String sealCode, String idCard, String imagePath) {
        UserSealInput userSealInput = new UserSealInput();
        userSealInput.setAccount(idCard);
        userSealInput.setSealName("个人签章");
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

        ApiRespBody apiRespBody = netSignClient.createSeal(userSealInput);
        LOGGER.info("创建签名用户图章 imagePath:{}, apiRespBody:{}", imagePath, JSONObject.toJSON(apiRespBody));
    }

    /**
     * 校验是否成功
     *
     * @param response
     *
     * @return
     */
    public static boolean isSuccess(ApiRespBody apiRespBody) {
        return apiRespBody != null && apiRespBody.getCode() == SUCCESS_CODE;
    }

}
