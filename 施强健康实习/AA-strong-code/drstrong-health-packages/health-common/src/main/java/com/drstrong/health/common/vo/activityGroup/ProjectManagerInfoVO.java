package com.drstrong.health.common.vo.activityGroup;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Accessors(chain = true)
@Data
public class ProjectManagerInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "配置值示例：[\n" +
            "        {\n" +
            "            \"role\": 2,\n" +
            "            \"ucUserId\": 6023861\n" +
            "        },\n" +
            "        {\n" +
            "            \"role\": 3,\n" +
            "            \"ucUserId\": 6023861\n" +
            "        }\n" +
            "    ]")
    private String projectManagerConfigValue;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "role = 2 时 的ucUserId 集合")
    private List<Long> ucDoctorIds;

    @ApiModelProperty(value = "role = 3 时 的ucUserId 集合")
    private List<Long> ucAssistantIds;

    public void setProjectManagerConfigValue(String configValue) {
        this.projectManagerConfigValue = configValue;

        if (configValue == null || configValue.trim().isEmpty()) {
            this.ucDoctorIds = Collections.emptyList();
            this.ucAssistantIds = Collections.emptyList();
            return;
        }

        try {
            JSONArray jsonArray = JSON.parseArray(configValue);
            List<Long> doctorIds = new ArrayList<>();
            List<Long> assistantIds = new ArrayList<>();

            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Integer role = obj.getInteger("role");
                Long ucUserId = obj.getLong("ucUserId");

                if (role != null && ucUserId != null) {
                    if (role == 2) {
                        doctorIds.add(ucUserId);
                    } else if (role == 3) {
                        assistantIds.add(ucUserId);
                    }
                }
            }

            this.ucDoctorIds = doctorIds;
            this.ucAssistantIds = assistantIds;

        } catch (Exception e) {
            // 解析失败，初始化为空
            this.ucDoctorIds = Collections.emptyList();
            this.ucAssistantIds = Collections.emptyList();
        }
    }

    // 测试用的 main 方法
    public static void main(String[] args) {
        String json = "[\n" +
                "  {\"role\": 2, \"ucUserId\": 1001},\n" +
                "  {\"role\": 3, \"ucUserId\": 2002},\n" +
                "  {\"role\": 2, \"ucUserId\": 1003},\n" +
                "  {\"role\": 3, \"ucUserId\": 2004}\n" +
                "]";

        ProjectManagerInfoVO vo = new ProjectManagerInfoVO();
        vo.setProjectManagerConfigValue(json);

        System.out.println("Doctor UcUserIds (role=2): " + vo.getUcDoctorIds());
        System.out.println("Assistant UcUserIds (role=3): " + vo.getUcAssistantIds());
    }

}
