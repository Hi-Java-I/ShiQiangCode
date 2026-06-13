package com.naiterui.ehp.bs.doctor.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bs.doctor.dto.UpdateVersionDetailDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import com.naiterui.ehp.bs.doctor.utils.VersionUtil;
import com.naiterui.ehp.bs.doctor.vo.VersionResultVo;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
public class VersionController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(VersionController.class);

    private Map<String, VersionResultVo> versionResult = new HashMap<>();
    private Map<String, Integer> forceVersionList = new HashMap<>();

    @RequestMapping("checkVersion")
    @ResponseBody
    public String versionCheck(String version, String paltform, String newVer, HttpServletRequest request) {

        // 优先使用header中的值
        String hVersion = request.getHeader(HeaderConstant.HEADER_VERSION);
        String hPpaltform = request.getHeader(HeaderConstant.HEADER_PLATFORM);
        LOGGER.info("客户端header版本号为:version=" + hVersion + ",paltform=" + hPpaltform + ", newVer=" + newVer);
        // 返回vo
        VersionResultVo vo = new VersionResultVo();
        if (StringUtils.isNotEmpty(hVersion) && StringUtils.isNotEmpty(hPpaltform) && VersionUtil.gteqVersion26(hVersion)) {
            if (hPpaltform.equals(HeaderConstant.HEADER_PLATFORM_ANDROID_PHONE + "")) {
                vo = this.getVersionVo("0", hVersion);
            } else if (hPpaltform.equals(HeaderConstant.HEADER_PLATFORM_IOS_PHONE + "")) {
                vo = this.getVersionVo("1", hVersion);
            }
            return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
        }
        LOGGER.info("客户端请求版本号为:version=" + version + ",paltform=" + paltform + ", newVer=" + newVer);
        if (StringUtils.isBlank(paltform)) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        if ("iphone".equals(paltform.toLowerCase()) || "2".equals(paltform.toLowerCase())) {
            vo = this.getVersionVo("1", version);
        } else if ("android".equals(paltform.toLowerCase()) || "1".equals(paltform.toLowerCase())) {
            vo = this.getVersionVo("0", version);
        } else {
            vo.setResult(0);
            vo.setPrompt("你已经是最新版本了");
            vo.setUrl("http://www.baidu.com");
            vo.setLastVerNum("1.3.0");
            vo.setLastVerSize("6M");
            vo.setUpdateVersionDetailList(Lists.newArrayList());
        }

        return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
    }

    @RequestMapping("saveVersion")
    @ResponseBody
    public String save(String appPlat,
                       String lastVerNum,
                       String lastVerSize,
                       String result,
                       String forceVersion,
                       String content,
                       String url,
                       @RequestParam(value = "updateDetail", required = false) String updateDetail) {

        LOGGER.info("输入平台:{},最新版本号:{},最新版本大小:{},被更新版本号:{},更新提示语:{},更新跳转地址:{},详细更新信息为：{}",
           appPlat, lastVerNum, lastVerSize, forceVersion, content, url, updateDetail);
        // 输入配置参数为空时，直接提示参数错误
        if (StringUtils.isBlank(appPlat) || StringUtils.isBlank(lastVerNum) || StringUtils.isBlank(lastVerSize) || StringUtils.isBlank(result)
                || StringUtils.isBlank(content) || StringUtils.isBlank(url)) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        if (lastVerNum.split("\\.").length != 3 || (StringUtils.isNotBlank(forceVersion) && forceVersion.split("\\.").length != 3)) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        VersionResultVo vo = new VersionResultVo();
        vo.setLastVerNum(lastVerNum);
        if (lastVerSize != null && !"".equals(lastVerSize)) {
            lastVerSize = lastVerSize.trim().toLowerCase().endsWith("M") ? lastVerSize : lastVerSize + "M";
        }
        vo.setLastVerSize(lastVerSize);
        vo.setResult(Integer.parseInt(result));
        vo.setPrompt(content);
        vo.setUrl(url);
        if (StrUtil.isNotBlank(updateDetail)) {
            vo.setUpdateVersionDetailList(JSONUtil.toList(updateDetail, UpdateVersionDetailDTO.class));
        }
        String versionkey = this.getRedisVersionCheckKey(appPlat);
        // 数据存放在redis中永久有效
        RedisUtils.set(versionkey, vo);
        // 数据存放在redis中永久有效
        String forcekey = this.getRedisForceVersionKey(appPlat);
        if ("2".equals(result)) {
            RedisUtils.set(forcekey, lastVerNum);
        } else if ("1".equals(result) && forceVersion != null && !"".equals(forceVersion)) {
            RedisUtils.set(forcekey, forceVersion);
        }
        this.versionResult.clear();
        this.forceVersionList.clear();
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    @RequestMapping("saveH5Version")
    @ResponseBody
    public String saveH5(String lastVerNum) {
        LOGGER.info("输入h5平台最新版本号:" + lastVerNum);
        String forcekey = this.getRedisForceVersionKey(String.valueOf(PropertyValueConstants.PLATFORM_APP_H5));
        RedisUtils.set(forcekey, lastVerNum);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    public String getRedisVersionCheckKey(String appPlat) {
        return CommonConstant.REDIS_PRE_DR + "version_check_" + appPlat;
    }

    public String getRedisForceVersionKey(String appPlat) {
        return CommonConstant.REDIS_PRE_DR + "ver_force_" + appPlat;
    }

    private VersionResultVo getVersionVo(String appPlat, String version) {
        // 传递的版本
        String versionkey = this.getRedisVersionCheckKey(appPlat);
        VersionResultVo vo = (VersionResultVo) RedisUtils.get(versionkey);

        // 升级最新版本
        String checkVersion = VersionUtil.VERSION_2_0_0;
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
        String forcekey = this.getRedisForceVersionKey(appPlat);
        String forceVersionStr = RedisUtils.getString(forcekey);
        if (forceVersionStr == null) {
            forceVersionStr = VersionUtil.VERSION_2_0_0;
        }

        // 如果当前升级为建议升级，且登记提升版本(forceVersion)大于客户版本(versionInt)，则返回强制升级
        if (checkResult == 1 && VersionUtil.compareVersion(forceVersionStr, version) > 0) {
            // 调整升级升级至强制升级
            VersionResultVo temp = new VersionResultVo();
            temp.setResult(2);
            temp.setPrompt(vo.getPrompt());
            temp.setUrl(vo.getUrl());
            temp.setLastVerNum(vo.getLastVerNum());
            temp.setLastVerSize(vo.getLastVerSize());
            temp.setUpdateVersionDetailList(vo.getUpdateVersionDetailList());
            return temp;
        }
        // 如果传递的版本小于升级版本，则强制升级。
        if (VersionUtil.compareVersion(checkVersion, version) <= 0) {
            // 不需要升级
            vo = new VersionResultVo();
            vo.setResult(0);
            vo.setPrompt("你已经是最新版本了");
            vo.setUrl("http://www.baidu.com");
            vo.setLastVerNum("1.3.0");
            vo.setLastVerSize("6M");
            vo.setUpdateVersionDetailList(Lists.newArrayList());
        }
        return vo;
    }
}
