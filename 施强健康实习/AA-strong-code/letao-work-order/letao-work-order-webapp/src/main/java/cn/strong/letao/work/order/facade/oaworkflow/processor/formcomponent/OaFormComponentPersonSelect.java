package cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * 人员选择器
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午4:14
 */
public class OaFormComponentPersonSelect implements OaFormComponent {

    @Override
    public String getName() {
        return "personSelect";
    }

    @Override
    public void process(JSONArray submitForms, JSONObject formSetting, Object... params) {
        formSetting.put("text", params[0]);
        formSetting.put("selectLekeUserId", params[1]);
        submitForms.add(formSetting);
    }
}
