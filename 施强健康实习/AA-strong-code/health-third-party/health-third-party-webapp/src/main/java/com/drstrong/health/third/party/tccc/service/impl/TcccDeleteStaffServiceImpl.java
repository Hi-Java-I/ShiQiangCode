package com.drstrong.health.third.party.tccc.service.impl;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import cn.strong.common.utils.CollectionUtils;
import com.drstrong.health.third.party.config.TencentCloudPropertiesConfig;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.tccc.constant.StringConstant;
import com.drstrong.health.third.party.tccc.service.TcccDeleteStaffService;
import com.drstrong.health.third.party.model.tccc.request.TcccDeleteUserSeatRequest;
import com.tencentcloudapi.ccc.v20200210.CccClient;
import com.tencentcloudapi.ccc.v20200210.models.DeleteStaffRequest;
import com.tencentcloudapi.ccc.v20200210.models.DeleteStaffResponse;
import com.tencentcloudapi.common.Credential;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author chengliangliang
 */
@Service
@Slf4j
public class TcccDeleteStaffServiceImpl implements TcccDeleteStaffService {

    @Resource
    private TencentCloudPropertiesConfig tencentCloudPropertiesConfig;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;


    private CccClient cccClient;

    /**
     * 设置CccClient变量赋值
     */
    private void setCccClientInitValue(){
        Credential cred = new Credential(tencentCloudPropertiesConfig.getSecretId(), tencentCloudPropertiesConfig.getSecretKey());
        cccClient = new CccClient(cred, "ap-shanghai");
    }

    /**
     * 检查传递的参数是否正常
     * @param tccDeleteStaffRequest 删除员工对应的客服邮箱列表参数
     */
    private boolean checkRequestParams(TcccDeleteUserSeatRequest tccDeleteStaffRequest){
        //1、坐席类型是否正确
        //2、集合参数是否为空
        boolean isEmpty = CollectionUtils.isEmpty(tccDeleteStaffRequest.getStaffSnList());
        return !isEmpty && (AccountTypeEnum.ASSISTANT.getValue().equals(tccDeleteStaffRequest.getSeatType()) || AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(tccDeleteStaffRequest.getSeatType()));
    }

    /**
     * 获取指定的邮箱格式列表
     * @param tccDeleteStaffRequest 删除邮箱参数列表
     * @return List<String> 获取对应的邮箱格式列表
     */
    private List<String> getStaffEmailList(TcccDeleteUserSeatRequest tccDeleteStaffRequest){
        List<String> staffEmailList = new ArrayList<>();
        String strExt;
        if(AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(tccDeleteStaffRequest.getSeatType())){
            strExt = StringConstant.STR_DOCTOR_ASSISTANT_EMAIL;
        } else {
            strExt = StringConstant.STR_BD_USER_SEAT_EMAIL;
        }

        tccDeleteStaffRequest.getStaffSnList().forEach(staffSn-> staffEmailList.add(String.format(strExt, staffSn)));
        return staffEmailList;
    }

    @Override
    public Result<Boolean> batchDeleteStaffSeat(TcccDeleteUserSeatRequest tccDeleteStaffRequest) {
        //如果参数异常，直接返回false
        if(Boolean.FALSE.equals(checkRequestParams(tccDeleteStaffRequest))){
            return Result.success(Boolean.FALSE);
        }

        String strRequestParams= "";
        try
        {
            //1、封装请求参数
            this.setCccClientInitValue();

            DeleteStaffRequest deleteStaffRequest = new DeleteStaffRequest();
            deleteStaffRequest.setSdkAppId(tencentCloudPropertiesConfig.getSdkAppId());
            deleteStaffRequest.setStaffList(getStaffEmailList(tccDeleteStaffRequest).toArray(new String[0]));
            strRequestParams = JSONUtil.toJsonStr(deleteStaffRequest);

            //2、调用腾讯云提供的接口，并记录日志
            StopWatch stopWatch = new StopWatch();
            stopWatch.start("删除注册坐席tccc");
            log.info("批量删除tccc坐席调用接口，请求参数param={}", strRequestParams);
            DeleteStaffResponse deleteStaffResponse = cccClient.DeleteStaff(deleteStaffRequest);
            stopWatch.stop();
            log.info("批量删除注册tccc坐席调用接口成功，cost={}ms, 返回结果:{}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(deleteStaffResponse));

            if (Objects.nonNull(deleteStaffResponse) && CollectionUtils.isEmpty(deleteStaffResponse.getOnlineStaffList())){
                return Result.success(Boolean.TRUE);
            }
            return Result.success(Boolean.FALSE);
        }catch (Exception ex){
            log.error("批量删除tccc坐席出现异常，param={},异常信息:{}", strRequestParams, ex.getMessage());
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "删除虚拟坐席【cccClient.DeleteStaff()】", strRequestParams, ex.getMessage(), 1);
            return Result.success(Boolean.FALSE);
        }
    }
}
