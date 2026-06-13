package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.his.request.QueryItemMatchRequest;
import com.drstrong.health.third.party.model.his.vo.QueryItemMatchVO;
import com.drstrong.health.third.party.remote.api.his.HisRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * his医保远程接口封装
 *
 * @author liuqiuyi
 * @date 2023/4/14 10:25
 */
@Slf4j
@Service
public class HisRemoteApiPlusService {
    private static final String WESTERN_SKU_LIST_TYPE = "101";

    private static final String MATCH_FLAG = "1";

    @Resource
    HisRemoteApi hisRemoteApi;

    /**
     * 判断西药是否允许使用医保支付
     * <p>
     * 传入的所有药品，都和医保目录存在关系就可以走医保
     * </>
     *
     * @author liuqiuyi
     * @date 2023/4/14 10:35
     */
    public Boolean checkWesternAllowHisPay(Set<String> skuCodeList) {
        if (CollectionUtil.isEmpty(skuCodeList)) {
            return Boolean.FALSE;
        }
        // 组装参数
        List<QueryItemMatchRequest.ItemVO> itemList = Lists.newArrayListWithCapacity(skuCodeList.size());
        skuCodeList.forEach(code -> itemList.add(new QueryItemMatchRequest.ItemVO(code, WESTERN_SKU_LIST_TYPE)));
        // 调用远程接口，获取对照结果
        QueryItemMatchVO queryItemMatchVO = queryItemMatch(itemList);
        if (ObjectUtil.isNull(queryItemMatchVO) || CollectionUtil.isEmpty(queryItemMatchVO.getItemmatchlist())) {
            log.info("当前药品列表未找到医保对应关系，不满足使用医保的条件，sku列表为：{}，响应值为：{}", JSONUtil.toJsonStr(skuCodeList), JSONUtil.toJsonStr(queryItemMatchVO));
            return Boolean.FALSE;
        }
        // 判断逻辑：返回值中必须包含所有的 skuCode ，并且对照标志都是 1 ，才能满足医保条件
        Map<String, String> skuCodeMatchFlagMap = queryItemMatchVO.getItemmatchlist().stream().collect(Collectors.toMap(QueryItemMatchVO.ItemMatchVO::getOrg_item_id, QueryItemMatchVO.ItemMatchVO::getMatch_flag, (v1, v2) -> v1));
        return skuCodeList.stream().allMatch(code -> skuCodeMatchFlagMap.containsKey(code) && ObjectUtil.equal(MATCH_FLAG, skuCodeMatchFlagMap.get(code)));
    }

    /**
     * 查询药品是否有对照关系
     *
     * @author liuqiuyi
     * @date 2023/4/14 10:34
     */
    public QueryItemMatchVO queryItemMatch(List<QueryItemMatchRequest.ItemVO> itemlist) {
        try {
            Result<QueryItemMatchVO> queryItemMatchVoResult = hisRemoteApi.queryItemMatch(new QueryItemMatchRequest(itemlist));
            if (ObjectUtil.isNull(queryItemMatchVoResult) || !queryItemMatchVoResult.isSuccess()) {
                log.error("调用his接口获取西药医保对照关系，接口返回失败，请求参数为：{}，返回值为：{}", JSONUtil.toJsonStr(itemlist), JSONUtil.toJsonStr(queryItemMatchVoResult));
                return null;
            }
            return queryItemMatchVoResult.getData();
        } catch (Exception e) {
            log.error("调用his接口获取西药医保对照关系出现异常，请求参数为：{}", JSONUtil.toJsonStr(itemlist), e);
            return null;
        }
    }
}
