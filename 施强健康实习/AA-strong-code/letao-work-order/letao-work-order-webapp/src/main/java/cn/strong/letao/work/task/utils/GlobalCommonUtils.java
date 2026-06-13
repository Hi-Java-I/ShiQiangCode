package cn.strong.letao.work.task.utils;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Api("全局公用事件处理器")
@Component
@Slf4j
public class GlobalCommonUtils {

    public static String getSubStateJson(Integer secondState) {
        SubStateBo subStateBo=new SubStateBo();
        subStateBo.setSecondState(secondState);
        return JsonUtils.toJSONString(subStateBo);
    }
}
