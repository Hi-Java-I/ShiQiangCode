package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.uaa.api.SessionFacade;
import com.naiterui.ehp.bs.recommend.util.DataAuthorityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class SessionFacadePlus {

    @Resource
    private SessionFacade sessionFacade;

    /**
     * 查询数据权限
     * @return
     */
    public List<Long> getDataAuthority(Integer accountType,String sessionKey) {
        com.drstrong.health.common.model.Result<String> dataAuthResult = null;
        try {
            dataAuthResult = sessionFacade.getSessionValue(accountType,sessionKey);
            log.info("查询数据权限->getDataAuthority:{}", JSONUtil.toJsonStr(dataAuthResult));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return DataAuthorityUtil.resultChangeToList(dataAuthResult);
    }

    /**
     * 查询数据权限
     * @return
     */
    public List<Long> getDataAuthority(Integer accountType, String sessionKey,String token) {
        com.drstrong.health.common.model.Result<String> dataAuthResult = null;
        try {
            dataAuthResult = sessionFacade.getSessionValue(accountType,sessionKey,token);
            log.info("查询数据权限->getDataAuthority:{}, token:{}", JSONUtil.toJsonStr(dataAuthResult), token);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return DataAuthorityUtil.resultChangeToList(dataAuthResult);
    }


}
