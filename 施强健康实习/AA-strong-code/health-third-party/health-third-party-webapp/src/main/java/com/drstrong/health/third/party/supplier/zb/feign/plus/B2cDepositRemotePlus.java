package com.drstrong.health.third.party.supplier.zb.feign.plus;

import com.drstrong.health.third.party.model.supplier.zb.dto.SaveZbRequestDTO;
import com.drstrong.health.third.party.supplier.zb.feign.B2cDepositRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/25 10:20
 */
@Component
@Slf4j
public class B2cDepositRemotePlus {
    @Resource
    private B2cDepositRemoteApi b2cDepositRemoteApi;

    public void saveDepositReqInfo(SaveZbRequestDTO saveZbRequestDTO) {
        try {
            if (null != saveZbRequestDTO) {
                b2cDepositRemoteApi.saveDepositReqInfo(saveZbRequestDTO);
            }
        } catch (Exception e) {
            log.error("保存中宝请求信息失败, 保存参数：{}", saveZbRequestDTO, e);

        }
    }

}
