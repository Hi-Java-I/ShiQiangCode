package cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent;

import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.work.order.facade.oaworkflow.model.DescriptionData;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import java.util.Map;

/**
 * 描述控件
 *
 * @author zsc
 * @since 2025/10/16 下午2:10
 */
public class OaFormComponentDescription implements OaFormComponent {

    @Override
    public String getName() {
        return "description";
    }

    @Override
    public void process(JSONArray submitForms, JSONObject formSetting, Object... params) {
        DescriptionData data = new DescriptionData();
        String code = formSetting.getString("code");
        if (StringUtils.isEquals(code, "CUSTOM_CONFIG")) {
            if (params.length > 0) {
                String param = (String) params[0];
                data.setText(param);
            }
            if (params.length > 1) {
                String param = (String) params[1];
                data.setUrl(param);
            }
        }
        formSetting.put("data", data);
        submitForms.add(formSetting);
    }

    @Override
    public Map<String, Object> parse(JSONObject submitForm) {
        if (null == submitForm) {
            return null;
        }
        return JSON.parseObject(submitForm.getString("data"));
    }
}
