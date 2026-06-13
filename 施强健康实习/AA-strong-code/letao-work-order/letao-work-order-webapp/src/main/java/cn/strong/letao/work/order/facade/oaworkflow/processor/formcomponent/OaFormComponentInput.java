package cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * 单行输入
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午4:14
 */
public class OaFormComponentInput implements OaFormComponent {

    @Override
    public String getName() {
        return "input";
    }

    @Override
    public void process(JSONArray submitForms, JSONObject formSetting, Object... params) {
        formSetting.put("text", params[0]);
        submitForms.add(formSetting);
    }

    @Override
    public Map<String, Object> parse(JSONObject submitForm) {
        if (null == submitForm) {
            return null;
        }
        return JSON.parseObject(submitForm.getString("text"));
    }
}
