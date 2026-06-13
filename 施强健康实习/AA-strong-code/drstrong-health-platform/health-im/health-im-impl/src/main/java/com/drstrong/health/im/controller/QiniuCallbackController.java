package com.drstrong.health.im.controller;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.im.constants.QiniuConstants;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;

/**
 * 七牛云回源鉴权，每次访问文件的前置回调
 * http状态码 200：校验通过
 * http状态码 401：校验不通过
 *
 * @see <a href="https://developer.qiniu.com/fusion/3930/back-to-the-source-authentication">
 */
@RestController
@Slf4j
@RefreshScope
public class QiniuCallbackController {

    @Autowired
    IGroupService iGroupService;

    @Autowired
    ImGroupMongoService imGroupMongoService;

    @Autowired
    private ConfigurableApplicationContext configurableApplicationContext;

    /**
     * 七牛云前置回调
     *
     * @param request
     * @return
     */
    @PostMapping("/im/before-access-url")
    public ResponseEntity beforeAccessUrl(HttpServletRequest request) {

        Enumeration<String> headerNames = request.getHeaderNames();
        while(headerNames.hasMoreElements()){
            String name = headerNames.nextElement();
            String header = request.getHeader(name);
            log.info(name + "-----" + header);
        }

        //旧版本客户端请求头用户id
        String oldClientUcUserIdStr = request.getHeader(QiniuConstants.QINIU_HEAD_UC_USER_ID);
        String ucUserIdStr = request.getHeader(QiniuConstants.STRONG_HEAD_UC_USER_ID);

        String userTypeStr = request.getHeader(QiniuConstants.STRONG_HEAD_USER_TYPE);
        String platform = request.getHeader(QiniuConstants.STRONG_HEAD_PLATFORM);
        String version = request.getHeader(QiniuConstants.STRONG_HEAD_VERSION);
        String originRealUrl = request.getHeader(QiniuConstants.REQUEST_HEADER_OF_ORIGIN_REAL_URL);
        // 动态获取配置中心配置
        String qiniuAuthEnable = configurableApplicationContext.getEnvironment().getProperty("qiniu.auth.enable");
        log.info("beforeAccessUrl:ucUserId:[{}],userType:[{}],platform:[{}],version:[{}],originRealUrl:[{}],oldClientUcUserIdStr:[{}],qiniuAuthEnable:[{}]",
                ucUserIdStr, userTypeStr, platform, version, originRealUrl, oldClientUcUserIdStr, qiniuAuthEnable);
        Boolean on = false;
        if (!StringUtils.isEmpty(qiniuAuthEnable)) {
            on = Boolean.valueOf(qiniuAuthEnable);
        }
        if (StringUtils.isEmpty(originRealUrl)) {
            return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
        }
        try {
            if (originRealUrl.contains(QiniuConstants.CHAT_URL_REMARK)) {
                /**
                 * 聊天文件
                 */
                if (!StringUtils.isEmpty(oldClientUcUserIdStr) && !on){
                    // 旧版本客户端有_u请求头，2021.12.16之前 ,且没有开启鉴权
                    return ResponseEntity.ok().build();
                }

                if (StringUtils.isEmpty(ucUserIdStr) || StringUtils.isEmpty(userTypeStr)){
                    return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
                }
                Long ucUserId = Long.valueOf(ucUserIdStr);
                Integer userType = Integer.valueOf(userTypeStr);
                // 获取路径中的群组id
                String groupId = getGroupIdFromOriginRealUrl(originRealUrl);

                // 判断该用户是否在该群中，如果在可以访问，不在则不可访问
                CommonResponse commonResponse = iGroupService.getJoinGroupTime(ucUserId, groupId, userType);
                log.info("判断用户是否在群中，返回结果:[{}]", commonResponse);
                if (commonResponse.isSuccess()) {
                    return ResponseEntity.ok().build();
                }
                return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
            } else if (originRealUrl.contains(QiniuConstants.EMR_URL_REMARK)) {
                /**
                 * 病历图片
                 */
                if (!StringUtils.isEmpty(oldClientUcUserIdStr) && !on){
                    // 旧版本客户端有_u请求头，2021.12.16之前 ,且没有开启鉴权
                    return ResponseEntity.ok().build();
                }
                if (StringUtils.isEmpty(ucUserIdStr) || StringUtils.isEmpty(userTypeStr)){
                    return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
                }
                Long ucUserId = Long.valueOf(ucUserIdStr);
                Integer userType = Integer.valueOf(userTypeStr);
                // 获取路径中的患者用户中心id
                Long ucPatientId = getUcPatientIdFromOriginRealUrl(originRealUrl);

                if (UserTypeEnum.PATIENT.getValue().equals(userType)){
                    if (ucUserId.equals(ucPatientId)){
                        return ResponseEntity.ok().build();
                    }
                    return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
                }
                // 判断访问图片的人是否和患者在一个群组中
                boolean haveSameGroup = imGroupMongoService.isJoinSameDoctorPatientGroup(ucPatientId, ucUserId, userType);
                if (haveSameGroup) {
                    return ResponseEntity.ok().build();
                }
                return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
            }
            // 其他文件不鉴权
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("beforeAccessUrl,处理七牛云回源鉴权时异常", e);
            return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取groupId
     *
     * @param originRealUrl 格式：http://ip:port/chat/160774976765954/1113210915083491/demo/chatfiles/f2d16660-28f9-11ec-9060-a9547750cdad
     *                      其中url路径中chat后面的第一个为groupId
     * @return
     */
    private static String getGroupIdFromOriginRealUrl(String originRealUrl) {
        if (StringUtils.isEmpty(originRealUrl)) {
            throw new NullPointerException("originRealUrl cant be null");
        }
        String[] ipPortArray = originRealUrl.split(QiniuConstants.CHAT_URL_REMARK);
        //获取url路径中chat后面的部分
        String secondPart = ipPortArray[1];
        String[] groupIdArray = secondPart.split("/", 2);
        return groupIdArray[0];
    }
    /**
     * 获取患者用户中心id
     *
     * @param originRealUrl 格式：http://ip:port/user/1234567/emr/1113210915083491/demo/chatfiles/f2d16660-28f9-11ec-9060-a9547750cdad
     * @return
     */
    private static Long getUcPatientIdFromOriginRealUrl(String originRealUrl) {
        if (StringUtils.isEmpty(originRealUrl)) {
            throw new NullPointerException("originRealUrl cant be null");
        }
        String[] ipPortArray = originRealUrl.split("/user/");
        String secondPart = ipPortArray[1];
        String[] ucPatientIdArray = secondPart.split("/", 2);
        return Long.valueOf(ucPatientIdArray[0]);
    }

    public static void main(String[] args) {
        String groupId = getGroupIdFromOriginRealUrl("http://ip:port/chat/160774976765954/1113210915083491/demo/chatfiles/f2d16660-28f9-11ec-9060-a9547750cda");
        System.out.println(groupId);
    }
}
