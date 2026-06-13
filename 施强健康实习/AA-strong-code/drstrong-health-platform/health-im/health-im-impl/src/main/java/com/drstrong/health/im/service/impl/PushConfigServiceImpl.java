package com.drstrong.health.im.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.CommonSupport;
import com.drstrong.health.im.domain.dto.PushConfigDTO;
import com.drstrong.health.im.domain.vo.PushConfigVO;
import com.drstrong.health.im.entity.PushConfig;
import com.drstrong.health.im.manager.ImPushManager;
import com.drstrong.health.im.mapper.PushConfigMapper;
import com.drstrong.health.im.service.IPushConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

@Service
public class PushConfigServiceImpl extends ServiceImpl<PushConfigMapper, PushConfig> implements IPushConfigService {

    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]?[0-9]|2[0-3]):([0-5]?[0-9])$");
    private static final SimpleDateFormat TIME_FORMATTER = new SimpleDateFormat("HH:mm");

    @Autowired
    private ImPushManager pushManager;

    @Override
    public PushConfigVO pushConfigDetail() {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        return this.getDetailByUserIdAccountType(userId, role);
    }

    @Override
    public Boolean getPushSwitch(Long doctorUcId, Integer role) {
        PushConfigVO pushConfigVO = this.getDetailByUserIdAccountType(doctorUcId, role);
        return pushConfigVO.getPushSwitch() == 1;
    }

    @Override
    @Transactional
    public Boolean setPushSwitch(PushConfigDTO pushConfigDTO) {
        checkSetPushSwitchParam(pushConfigDTO);
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();

        PushConfig pushConfig = this.getByUserIdAccountType(userId, role);
        if (pushConfig == null) {
            // 如果没有记录则插入一条记录
            pushConfig = new PushConfig().setCreatedBy(userId)
                    .setAccountType(role).setUcUserId(userId)
                    .setPushSwitch(pushConfigDTO.getPushSwitch())
                    .setNoDisturbingSwitch(CommonConstant.NO_DISTURBING_SWITCH_DEFAULT)
                    .setNoDisturbingDetail(CommonConstant.NO_DISTURBING_DETAIL_DEFAULT);
            this.save(pushConfig);
        } else {
            pushConfig.setChangedBy(userId).setPushSwitch(pushConfigDTO.getPushSwitch()).setChangedAt(new Date());
            // 如果关闭接收通知  则同时关闭免打扰
            if (pushConfigDTO.getPushSwitch() == CommonConstant.PUSH_SWITCH_OFF) {
                pushConfig.setNoDisturbingSwitch(CommonConstant.NO_DISTURBING_SWITCH_OFF);
            }
            this.updateById(pushConfig);
        }
        CommonResponse<Void> response = pushManager.setNotification(CommonSupport.getEmUserName(userId, role),
                pushConfig.getPushSwitch() > 0, pushConfig.getNoDisturbingSwitch() > 0, pushConfig.getNoDisturbingDetail());
        AssertUtils.notTrue(!response.isSuccess(), "设置接收新消息通知失败");
        return true;
    }

    @Override
    public Boolean setNoDisturbing(PushConfigDTO pushConfigDTO) {
        checkSetNoDisturbingParam(pushConfigDTO);

        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();

        PushConfig pushConfig = this.getByUserIdAccountType(userId, role);
        if (pushConfig == null) {
            // 如果没有记录则插入一条记录
            pushConfig = new PushConfig().setCreatedBy(userId)
                    .setAccountType(role).setUcUserId(userId)
                    .setPushSwitch(CommonConstant.PUSH_SWITCH_DEFAULT)
                    .setNoDisturbingSwitch(pushConfigDTO.getNoDisturbingSwitch())
                    .setNoDisturbingDetail(CommonConstant.NO_DISTURBING_DETAIL_DEFAULT);
            this.save(pushConfig);
        } else {
            // 未打开接收新消息通知时  不让设置免打扰
            AssertUtils.notTrue(pushConfig.getPushSwitch() == CommonConstant.PUSH_SWITCH_OFF
                    && pushConfigDTO.getNoDisturbingSwitch() == CommonConstant.NO_DISTURBING_SWITCH_ON, "请先打开接收新消息通知");
            pushConfig.setChangedBy(userId).setNoDisturbingSwitch(pushConfigDTO.getNoDisturbingSwitch())
                    .setNoDisturbingDetail(pushConfigDTO.getNoDisturbingDetail()).setChangedAt(new Date());
            this.updateById(pushConfig);
        }

        // 处理环信同步
        CommonResponse<Void> response = pushManager.setNotification(CommonSupport.getEmUserName(userId, role),
                pushConfig.getPushSwitch() > 0, pushConfig.getNoDisturbingSwitch() > 0, pushConfig.getNoDisturbingDetail());
        AssertUtils.notTrue(!response.isSuccess(), "修改免打扰信息失败");
        return true;
    }

    private void checkSetNoDisturbingParam(PushConfigDTO pushConfigDTO) {
        AssertUtils.notTrue(pushConfigDTO.getNoDisturbingSwitch() == null
                || pushConfigDTO.getNoDisturbingSwitch() < 0 || pushConfigDTO.getNoDisturbingSwitch() > 1, "参数异常");

        // 当免打扰为打开时 参数不能为空
        if (pushConfigDTO.getNoDisturbingSwitch() == CommonConstant.NO_DISTURBING_SWITCH_ON) {
            AssertUtils.notTrue(StrUtil.isEmpty(pushConfigDTO.getNoDisturbingDetailBegin()), "免打扰开始时间不能为空");
            AssertUtils.notTrue(StrUtil.isEmpty(pushConfigDTO.getNoDisturbingDetailEnd()), "免打扰结束时间不能为空");
            String begin = validateAndFormatTime(pushConfigDTO.getNoDisturbingDetailBegin());
            String end = validateAndFormatTime(pushConfigDTO.getNoDisturbingDetailEnd());
            pushConfigDTO.setNoDisturbingDetail(begin + "-" + end);
        }
    }

    private static String validateAndFormatTime(String timeStr) {

        // 验证时间格式是否符合 "HH:mm" 的模式
        AssertUtils.notTrue(!TIME_PATTERN.matcher(timeStr).matches(), "时间格式错误，应为 HH:mm 格式");
        try {
            // 格式化时间
            return TIME_FORMATTER.format(TIME_FORMATTER.parse(timeStr));
        } catch (ParseException e) {
            throw new BusinessException("时间值不合法");
        }
    }

    private void checkSetPushSwitchParam(PushConfigDTO pushConfigDTO) {
        AssertUtils.notTrue(pushConfigDTO.getPushSwitch() == null
                || pushConfigDTO.getPushSwitch() < 0 || pushConfigDTO.getPushSwitch() > 1, "参数异常");
    }

    public static void main(String[] args) {
        // 测试数据点
        //System.out.println(validateAndFormatTime("24:00")); // 应输出 "07:00"
        System.out.println(validateAndFormatTime("00:60")); // 应输出 null
        System.out.println("---------------");
    }

    @Override
    public PushConfigVO getDetailByUserIdAccountType(Long userId, Integer role) {

        PushConfig pushConfig = getByUserIdAccountType(userId, role);
        return transPushConfigToVO(pushConfig, userId, role);
    }

    private PushConfigVO transPushConfigToVO(PushConfig pushConfig, Long userId, Integer role) {
        if (pushConfig == null) {
            return getDefaultPushConfig(userId, role);
        }
        return BeanMapper.map(pushConfig, PushConfigVO.class);
    }

    private PushConfigVO getDefaultPushConfig(Long userId, Integer role) {
        String[] split = CommonConstant.NO_DISTURBING_DETAIL_DEFAULT.split("-");
        return new PushConfigVO().setAccountType(role).setUcUserId(userId)
                .setPushSwitch(CommonConstant.PUSH_SWITCH_DEFAULT)
                .setNoDisturbingSwitch(CommonConstant.NO_DISTURBING_SWITCH_DEFAULT)
                .setNoDisturbingDetail(CommonConstant.NO_DISTURBING_DETAIL_DEFAULT)
                .setNoDisturbingDetailBegin(split[0])
                .setNoDisturbingDetailEnd(split[1]);
    }

    @Override
    public PushConfig getByUserIdAccountType(Long userId, Integer role) {
        if (userId == null || role == null) {
            return null;
        }
        return this.getOne(Wrappers.<PushConfig>lambdaQuery().eq(PushConfig::getAccountType, role)
                .eq(PushConfig::getUcUserId, userId).orderByDesc(PushConfig::getId).last("limit 1"));
    }

    @Override
    public String pushConfigDetailEm() {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        CommonResponse<String> detail = pushManager.getNotificationDetail(CommonSupport.getEmUserName(userId, role));
        return detail.getData();
    }

}
