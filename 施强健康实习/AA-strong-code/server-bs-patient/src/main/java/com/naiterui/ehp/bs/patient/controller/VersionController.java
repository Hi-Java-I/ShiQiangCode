package com.naiterui.ehp.bs.patient.controller;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.PublicService;
import org.slf4j.LoggerFactory;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.utils.VersionUtil;
import com.naiterui.ehp.bs.patient.vo.VersionResultVO;

import io.swagger.annotations.ApiOperation;

@Controller
public class VersionController {

    private static final Logger LOGGER = LoggerFactory.getLogger(VersionController.class);

    @RequestMapping("checkVersion")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String versionCheck(String version, String paltform, String newVer, HttpServletRequest request) {

        // 优先使用header中的值
        String hVersion = request.getHeader(HeaderConstant.HEADER_VERSION);
        String hPpaltform = request.getHeader(HeaderConstant.HEADER_PLATFORM);
        LOGGER.info("客户端header版本号为:version=" + hVersion + ",paltform=" + hPpaltform + ", newVer=" + newVer);
        // 返回vo
        VersionResultVO vo = new VersionResultVO();
        if (StringUtils.isNotEmpty(hVersion) && StringUtils.isNotEmpty(hPpaltform)) {
            if (hPpaltform.equals(HeaderConstant.HEADER_PLATFORM_ANDROID_PHONE + "")) {
                vo = getVersionVo("0", hVersion);
            } else if (hPpaltform.equals(HeaderConstant.HEADER_PLATFORM_IOS_PHONE + "")) {
                vo = getVersionVo("1", hVersion);
            }
            return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
        }
        LOGGER.info("客户端请求版本号为:version=" + version + ",paltform=" + paltform + ", newVer=" + newVer);
        if ("iphone".equals(paltform.toLowerCase()) || "1".equals(paltform.toLowerCase())) {
            vo = getVersionVo("1", version);
        } else if ("android".equals(paltform.toLowerCase()) || "0".equals(paltform.toLowerCase())) {
            vo = getVersionVo("0", version);
        } else {
            vo.setResult(0);
            vo.setPrompt("恭喜您，当前已经是最新版本");
            vo.setUrl("http://www.baidu.com");
            vo.setLastVerNum("1.0.0");
            vo.setLastVerSize("6M");
        }

        return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
    }

    @RequestMapping("saveVersion")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String save(String appPlat, String lastVerNum, String lastVerSize, String result, String forceVersion, String content, String url) {

        LOGGER.info("输入平台:" + appPlat + ",最新版本号:" + lastVerNum + ",最新版本大小:" + lastVerSize + ",被更新版本号:" + forceVersion + ",更新提示语:" + content
                + ",更新跳转地址:" + url);
        // 输入配置参数为空时，直接提示参数错误
        if (StringUtils.isBlank(appPlat) || StringUtils.isBlank(lastVerNum) || StringUtils.isBlank(lastVerSize) || StringUtils.isBlank(result)
                || StringUtils.isBlank(content) || StringUtils.isBlank(url)) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        if (lastVerNum.split("\\.").length != 3 || (StringUtils.isNotBlank(forceVersion) && forceVersion.split("\\.").length != 3)) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        VersionResultVO vo = new VersionResultVO();
        vo.setLastVerNum(lastVerNum);
        if (lastVerSize != null && !"".equals(lastVerSize)) {
            lastVerSize = lastVerSize.trim().toLowerCase().endsWith("M") ? lastVerSize : lastVerSize + "M";
        }
        vo.setLastVerSize(lastVerSize);
        vo.setResult(Integer.parseInt(result));
        vo.setPrompt(content);
        vo.setUrl(url);
        String versionkey = VersionUtil.getRedisVersionCheckKey(appPlat);
        // 数据存放在redis中永久有效
        RedisUtil.valueOps().set(versionkey, vo);
        // 数据存放在redis中永久有效
        String forcekey = VersionUtil.getRedisForceVersionKey(appPlat);
        if ("2".equals(result)) {
            RedisUtil.valueOps().set(forcekey, lastVerNum);
        } else if ("1".equals(result) && forceVersion != null && !"".equals(forceVersion)) {
            RedisUtil.valueOps().set(forcekey, forceVersion);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @RequestMapping("saveH5Version")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String saveH5(String lastVerNum) {
        LOGGER.info("输入h5平台最新版本号:" + lastVerNum);
        String forcekey = VersionUtil.getRedisForceVersionH5Key();
        RedisUtil.valueOps().set(forcekey, lastVerNum);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    private VersionResultVO getVersionVo(String appPlat, String version) {
        // 传递的版本
        String versionkey = VersionUtil.getRedisVersionCheckKey(appPlat);
        VersionResultVO vo = (VersionResultVO)  RedisUtil.valueOps().getObject(versionkey);

        // 升级最新版本
        String checkVersion = VersionUtil.VERSION_APP;
        // 升级等级 0-最新版本，1-建议升级，2-强制升级
        Integer checkResult = 0;
        if (vo != null) {
            checkVersion = vo.getLastVerNum();
            checkResult = vo.getResult();
        }

        // 如果当前升级等级为强制升级，则所有系统设置版本(checkVersion)大于客户版本(versionInt)则提示需要强制升级
        if (checkResult == 2 && VersionUtil.compareVersion(checkVersion, version) > 0) {
            return vo;
        }

        // 如果当前升级等级为建议升级，则需要判断是否有特底版本需要将升级等级提升至强制升级
        String forcekey = VersionUtil.getRedisForceVersionKey(appPlat);
        String forceVersionStr =  RedisUtil.valueOps().getString(forcekey);
        if (forceVersionStr == null) {
            forceVersionStr = VersionUtil.VERSION_APP;
        }

        // 如果当前升级为建议升级，且登记提升版本(forceVersion)大于客户版本(versionInt)，则返回强制升级
        if (checkResult == 1 && VersionUtil.compareVersion(forceVersionStr, version) > 0) {
            // 调整升级升级至强制升级
            VersionResultVO temp = new VersionResultVO();
            temp.setResult(2);
            temp.setPrompt(vo.getPrompt());
            temp.setUrl(vo.getUrl());
            temp.setLastVerNum(vo.getLastVerNum());
            temp.setLastVerSize(vo.getLastVerSize());
            return temp;
        }
        // 如果传递的版本小于升级版本，则强制升级。
        if (VersionUtil.compareVersion(checkVersion, version) <= 0) {
            // 不需要升级
            vo = new VersionResultVO();
            vo.setResult(0);
            vo.setPrompt("恭喜您，当前已经是最新版本");
            vo.setUrl("http://www.baidu.com");
            vo.setLastVerNum("1.3.0");
            vo.setLastVerSize("6M");
        }
        return vo;
    }

}
