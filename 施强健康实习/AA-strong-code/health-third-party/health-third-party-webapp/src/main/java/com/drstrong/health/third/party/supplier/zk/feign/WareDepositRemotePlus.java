package com.drstrong.health.third.party.supplier.zk.feign;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.ware.model.dto.supplier.DepositRequestInfoDTO;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * ware 服务远程接口
 *
 * @author liuqiuyi
 * @date 2023/7/12 16:37
 */
@Component
@Slf4j
public class WareDepositRemotePlus {

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    public void saveDepositReqInfo(DepositRequestInfoDTO depositRequestInfoDTO) {
        if (ObjectUtil.isNull(depositRequestInfoDTO)) {
            log.info("保存三方库存接口的请求信息，参数为空，不处理");
            return;
        }
        try {
            ResultVO<Void> resultVO = stockManageRemoteApi.saveDepositReqInfo(depositRequestInfoDTO);
            if (ObjectUtil.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("保存三方库存接口的请求信息,远程接口返回失败,请求入参为：{}，响应值为：{}", JSONUtil.toJsonStr(depositRequestInfoDTO), JSONUtil.toJsonStr(resultVO));
            }
        } catch (Exception e) {
            log.error("保存三方库存接口的请求信息失败, 保存参数：{}", depositRequestInfoDTO, e);
        }
    }
}
