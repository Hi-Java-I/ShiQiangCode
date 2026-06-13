package cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * 多行输入
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午4:14
 */
public class OaFormComponentTextArea implements OaFormComponent {

    @Override
    public String getName() {
        return "textarea";
    }

    @Override
    public void process(JSONArray submitForms, JSONObject formSetting, Object... params) {
        formSetting.put("text", params[0]);
        submitForms.add(formSetting);
    }
}
