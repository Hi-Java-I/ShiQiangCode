package cn.strong.letao.work.order.facade.oaworkflow.model;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.model.request.create.OaWorkflowCreateEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/13 上午10:20
 */
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
public class OaWorkflowCreateProcessContext extends OaWorkflowProcessContext {

    private OaWorkflowCreateEventReq createEventReq;

    private Map<String, JSONObject> titleFormItemMap;

    private Long dptId;
    /**
     * 表单内容
     */
    private JSONArray submitForms;

    public OaWorkflowProcessContext setTitleFormItemMap(String formValue) {
        if (StringUtils.isBlank(formValue)) {
            this.titleFormItemMap = Collections.emptyMap();
            return this;
        }
        JSONArray formItems = JSON.parseArray(formValue);
        if (CollUtil.isEmpty(formItems)) {
            this.titleFormItemMap = Collections.emptyMap();
        } else {
            Map<String, JSONObject> titleItemMap = new HashMap<>(formItems.size());
            for (Object formItem : formItems) {
                JSONObject tempFormItem = (JSONObject) formItem;
                // 描述控件put content的值
                String widget = tempFormItem.getString("widget");
                if (StringUtils.equals(widget, "description")) {
                    titleItemMap.put(tempFormItem.getString("content"), tempFormItem);
                } else {
                    titleItemMap.put(tempFormItem.getString("title"), tempFormItem);
                }
            }
            this.titleFormItemMap = titleItemMap;
        }
        return this;
    }
}
