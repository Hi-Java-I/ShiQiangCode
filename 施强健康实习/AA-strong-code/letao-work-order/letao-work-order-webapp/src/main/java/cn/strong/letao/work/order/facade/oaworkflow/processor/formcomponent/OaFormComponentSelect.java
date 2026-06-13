package cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * 选择器
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午4:14
 */
public class OaFormComponentSelect implements OaFormComponent {

    @Override
    public String getName() {
        return "select";
    }

    @Override
    public void process(JSONArray submitForms, JSONObject formSetting, Object... params) {
        String selected = (String) params[0];
        if (StringUtils.isBlank(selected)) {
            submitForms.add(formSetting);
            return;
        }
        JSONArray options = formSetting.getJSONArray("options");
        if (CollUtil.isEmpty(options)) {
            submitForms.add(formSetting);
            return;
        }
        JSONObject selectedOption = null;
        for (Object option : options) {
            JSONObject tempOption = (JSONObject) option;
            String value = tempOption.getString("value");
            if (selected.equals(value)) {
                selectedOption = tempOption;
                break;
            }
        }
        if (null == selectedOption) {
            submitForms.add(formSetting);
            return;
        }
        formSetting.put("text", selected);
        formSetting.put("key", selectedOption.getString("key"));
        submitForms.add(formSetting);
    }
}
