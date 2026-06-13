/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 商品列表附加参数
 * @author guoyongxiang
 * @since 2.8.0
 */
public class GoodsListExtParamVO {

    @JsonProperty(value = "huirui_doctor")
    private String pfizer;

    public String getPfizer() {
        return this.pfizer;
    }

    public void setPfizer(String pfizer) {
        this.pfizer = pfizer;
    }

    /**
     * 获取VO中属性映射key的键值对map
     * GoodsListExtParamVO.getParamMap()
     * @Author guoyongxiang
     * @Date 2017年6月16日
     * @since 1.0.0
     * @return
     */

    public Map<String, String> getParamMap() {
        Field[] fields = getClassFieldsAndSuperClassFields(GoodsListExtParamVO.class);
        Map<String, String> params = new HashMap<>();
        JsonProperty prop;
        for (Field field : fields) {
            prop = field.getAnnotation(JsonProperty.class);
            if (prop == null) {
                continue;
            }
            try {
                params.put(prop.value(), field.get(this) + "");
            } catch (IllegalArgumentException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return params;
    }


    public static Field[] getClassFieldsAndSuperClassFields(Class<?> clazz) {

        ArrayList<Field> fieldList = new ArrayList<>();
        Field[] dFields = clazz.getDeclaredFields();
        if (null != dFields && dFields.length > 0) {
            fieldList.addAll(Arrays.asList(dFields));
        }

        Class<?> superClass = clazz.getSuperclass();
        if (superClass != Object.class) {
            Field[] superFields = getClassFieldsAndSuperClassFields(superClass);
            if (null != superFields && superFields.length > 0) {
                for (Field field : superFields) {
                    if (!isContain(fieldList, field)) {
                        fieldList.add(field);
                    }
                }
            }
        }
        Field[] result = new Field[fieldList.size()];
        fieldList.toArray(result);
        return result;
    }

    public static boolean isContain(ArrayList<Field> fieldList, Field field) {
        for (Field temp : fieldList) {
            if (temp.getName().equals(field.getName())) {
                return true;
            }
        }
        return false;
    }

}
