package cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午4:14
 */
public interface OaFormComponent {

    List<OaFormComponent> OA_FORM_COMPONENT_LIST = Arrays.asList(
            new OaFormComponentPersonSelect()
            , new OaFormComponentSelect()
            , new OaFormComponentTextArea()
            , new OaFormComponentInput()
            , new OaFormComponentDescription()
    );

    Map<String, OaFormComponent> OA_FORM_COMPONENT_MAP = new HashMap<>();

    static OaFormComponent getComponent(JSONObject formItem) {
        if (OA_FORM_COMPONENT_MAP.isEmpty()) {
            OA_FORM_COMPONENT_LIST.forEach(e -> OA_FORM_COMPONENT_MAP.put(e.getName(), e));
        }
        return OA_FORM_COMPONENT_MAP.get(formItem.getString("widget"));
    }

    static void processForm(JSONArray submitForms, JSONObject formSetting, Object... params) {
        if (null == formSetting) {
            return;
        }
        OaFormComponent oaFormComponent = getComponent(formSetting);
        if (null == oaFormComponent) {
            return;
        }
        oaFormComponent.process(submitForms, formSetting, params);
    }

    static Object parseForm(JSONObject formSetting) {
        OaFormComponent oaFormComponent = getComponent(formSetting);
        if (null == oaFormComponent) {
            return null;
        }
        return oaFormComponent.parse(formSetting);
    }

    /**
     * @return 组件名称
     */
    default String getName() {
        return "";
    }

    /**
     * 处理
     *
     * @param submitForms 提交表单
     * @param formSetting 表单配置
     * @param params      参数
     */
    default void process(JSONArray submitForms, JSONObject formSetting, Object... params) {
    }

    /**
     * 解析表单值
     *
     * @param submitForm 提交表单值
     */
    default Object parse(JSONObject submitForm) {
        return null;
    }

}
