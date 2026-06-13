package com.drstrong.health.im.manager.impl;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.manager.ImPushManager;
import com.drstrong.health.im.util.EmUtils;
import com.easemob.im.server.EMService;
import com.easemob.im.server.model.EMConversationType;
import com.easemob.im.server.model.EMNotificationType;
import com.easemob.im.shaded.reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

@Slf4j
@Component
public class ImPushManagerImpl implements ImPushManager {

    @Autowired
    EMService emService;

    @Autowired
    EmUtils emUtils;

    @Override
    public CommonResponse<String> getNotificationDetail(String emUserId) {
        String url = "users/{userId}/notification/{chattype}/{key}";
        url = url.replace("{userId}", emUserId);
        url = url.replace("{chattype}", "user");
        url = url.replace("{key}", emUserId);
        CommonResponse<String> response = emUtils.synSendGet(url);
        return response;
    }

    @Override
    public CommonResponse<Void> setNotification(String username, boolean pushSwitch, boolean noDisturbingSwitch, String ignoreInterval) {
        EMNotificationType emNotificationType = pushSwitch ? EMNotificationType.ALL : EMNotificationType.NONE;
        // 接收离线推送关闭 或者 免打扰关闭时 传空
        if (!pushSwitch || !noDisturbingSwitch) {
            ignoreInterval = "";
        }
        CommonResponse<Void> responseVO = CommonResponse.success();
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        String finalIgnoreInterval = ignoreInterval;
        emService.push().offlineSetting(username, EMConversationType.USER, username, emNotificationType, ignoreInterval, 0)
                .doOnSuccess(v -> {
                    stopWatch.stop();
                    log.info("推送及免打扰设置成功 setNotification success emUserId：{} takes：{}秒, pushSwitch={},noDisturbingSwitch={},ignoreInterval={}",
                            username, stopWatch.getTotalTimeSeconds(), pushSwitch, noDisturbingSwitch, finalIgnoreInterval);
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    stopWatch.stop();
                    log.error("推送及免打扰设置成功失败 setNotification fail,emUserId：{} takes：{}秒, pushSwitch={},noDisturbingSwitch={},ignoreInterval={}",
                            username, stopWatch.getTotalTimeSeconds(), pushSwitch, noDisturbingSwitch, finalIgnoreInterval, e);
                })
                .onErrorResume(Exception.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    /**
     * 设置推送免打扰
     *
     *
     * @param noDisturbingSwitch
     * @param emUserId
     * @param ignoreInterval
     * @return
     */
//    @Override
//    public CommonResponse<Void> noDisturbingSetting(boolean noDisturbingSwitch, String emUserId, String ignoreInterval) {
//        if (!noDisturbingSwitch) {
//            ignoreInterval = "";
//        }
//        CommonResponse<Void> responseVO = CommonResponse.success();
//        StopWatch stopWatch = new StopWatch();
//        stopWatch.start();
//        emService.push().offlineSetting(emUserId, EMConversationType.USER, emUserId, EMNotificationType.ALL, ignoreInterval, 0)
//                .doOnSuccess(v -> {
//                    stopWatch.stop();
//                    if (noDisturbingSwitch) {
//                        log.info("精确设置推送免打扰成功 noDisturbingSetting success emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
//                    } else {
//                        log.info("关闭推送免打扰成功 noDisturbingSetting success emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
//                    }
//                })
//                .doOnError(e -> {
//                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
//                    stopWatch.stop();
//                    if (noDisturbingSwitch) {
//                        log.error("精确设置推送免打扰失败 noDisturbingSetting fail,emUserId {} caused by:", emUserId, e);
//                    } else {
//                        log.error("关闭推送免打扰成功失败 noDisturbingSetting fail,emUserId {} caused by:", emUserId, e);
//                    }
//
//                })
//                .onErrorResume(Exception.class, ignore -> Mono.empty())
//                .block();
//        return responseVO;
//    }
//
//    /**
//     * 设置接收新消息通知
//     *
//     * @param emUserId
//     * @param pushSwitch
//     * @return
//     */
//    @Override
//    public CommonResponse<Void> setPushSwitch(String emUserId, Integer pushSwitch) {
//        EMNotificationType emNotificationType = pushSwitch > 0 ? EMNotificationType.ALL : EMNotificationType.NONE;
//        CommonResponse<Void> responseVO = CommonResponse.success();
//        StopWatch stopWatch = new StopWatch();
//        stopWatch.start();
//        emService.push().offlineSetting(emUserId, EMConversationType.USER, emUserId, emNotificationType, "", 0)
//                .doOnSuccess(v -> {
//                    stopWatch.stop();
//                    log.info("设置接收新消息通知成功 setPushSwitch success emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
//                })
//                .doOnError(e -> {
//                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
//                    log.error("设置接收新消息通知失败 setPushSwitch fail,emUserId {} caused by:", emUserId, e);
//                })
//                .onErrorResume(Exception.class, ignore -> Mono.empty())
//                .block();
//        return responseVO;
//    }


    /**
     * 取消推送免打扰
     *
     * @param emUserId
     * @return
     */
//    @Override
//    public CommonResponse<Void> closeNotificationNoDisturbing(String emUserId) {
//        CommonResponse<Void> responseVO = CommonResponse.success();
//        StopWatch stopWatch = new StopWatch();
//        stopWatch.start();
//        emService.push().closeNotificationNoDisturbing(emUserId)
//                .doOnSuccess(v -> {
//                    stopWatch.stop();
//                    log.info("取消推送免打扰成功 closeNotificationNoDisturbing success emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
//                })
//                .doOnError(e -> {
//                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
//                    log.error("取消推送免打扰失败 closeNotificationNoDisturbing fail,emUserId {} caused by:", emUserId, e);
//                })
//                .onErrorResume(Exception.class, ignore -> Mono.empty())
//                .block();
//        return responseVO;
//    }

    /**
     * 设置推送免打扰 小时设置
     *
     * @param emUserId
     * @param startTime
     * @param endTime
     * @return
     */
//    @Override
//    public CommonResponse<Void> openNotificationNoDisturbing(String emUserId, int startTime, int endTime) {
//        CommonResponse<Void> responseVO = CommonResponse.success();
//        StopWatch stopWatch = new StopWatch();
//        stopWatch.start();
//        emService.push().openNotificationNoDisturbing(emUserId, startTime, endTime)
//                .doOnSuccess(v -> {
//                    stopWatch.stop();
//                    log.info("按小时维度设置推送免打扰成功 openNotificationNoDisturbing success emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
//                })
//                .doOnError(e -> {
//                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
//                    log.error("按小时维度设置推送免打扰失败 openNotificationNoDisturbing fail,emUserId {} caused by:", emUserId, e);
//                })
//                .onErrorResume(Exception.class, ignore -> Mono.empty())
//                .block();
//        return responseVO;
//    }

}
