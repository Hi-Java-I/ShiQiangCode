package com.drstrong.health.user.service.letao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.user.constants.StrongPath;
import com.drstrong.health.user.properties.strong.LeTaoProperties;
import com.drstrong.health.user.service.letao.ILeTaoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


/**
 * @author zhangzhenwu
 */
@Service
@Slf4j
public class LeTaoServiceImpl implements ILeTaoService {

    @Override
    public Map<String, Long> mapUserIdsByStaffList(List<String> erpIdList) {
        log.info("请求乐桃获取乐桃用户id参数:{}", erpIdList);
        if (CollUtil.isEmpty(erpIdList)) {
            return MapUtil.empty();
        }
        try {
            HttpResponse execute = HttpUtil.createPost(LeTaoProperties.getUrl(StrongPath.MAP_USERIDS_BY_STAFFLIST_URL)).body(JSONUtil.toJsonStr(erpIdList)).execute();
            if (execute.getStatus() != HttpStatus.OK.value()) {
                int status = execute.getStatus();
                log.error("[HttpErr]查询乐桃用户id异常status: {}", status);
                return MapUtil.empty();
            }
            String json = execute.body();
            Result<Map<String, Long>> result = JSON.parseObject(json, Result.class);
            if (StringUtils.isEmpty(json)) {
                log.warn("查询乐桃用户id返回结果为空,erpIdList:{} ", erpIdList);
                return MapUtil.empty();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询乐桃用户id异常参数:{},e:{}", erpIdList, e);
        }
        return MapUtil.empty();
    }
}
