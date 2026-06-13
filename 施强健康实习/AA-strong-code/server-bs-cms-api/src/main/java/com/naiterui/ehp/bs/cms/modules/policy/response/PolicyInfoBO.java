package com.naiterui.ehp.bs.cms.modules.policy.response;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.drstrong.health.finance.model.enums.policy.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
public class PolicyInfoBO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 0 - 非合作协定方  1-合作协定方：产权人销售政策  2- 合作协定方：非产权人销售政策  3- 合作协定方：产权人产权政策
     */
    private Integer cooperationType = -1;

    /**
     * 政策依据: policyPlatformType  policyDimension  policyType
     */
    @ApiModelProperty("政策依据")
    private String policySourceTypeValue;

    /**
     * 主键
     */
    private String policyInfoOwnerId;

    /**
     * 政策编码
     */
    private String policyCode;

    /**
     * 名称
     */
    private String policyName;

    /**
     * 政策描述
     */
    private String policyDesc;

    /**
     * 政策类型：1-医生政策  2-科室政策  3-医院政策 4-医生团队政策
     * @see PolicyTypeEnum
     */
    private Integer policyType;

    /**
     * 政策提成类型：1-销售政策  2-产权政策
     * @see PolicyCommissionTypeEnum
     */
    private Integer policyCommissionType;

    /**
     * 平台：1-平台类型 2-非平台
     * @see PolicyPlatformTypeEnum
     */
    private Integer policyPlatformType;

    /**
     * 启用状态 0-停用  1-启用
     * @see PolicyEnableStatusEnum
     */
    private Integer policyEnabledStatus;

    /**
     * 政策维度： 1-skuType类型维度 2-skuCode药品维度
     * @see PolicyDimensionEnum
     */
    private Integer policyDimension;

    /**
     * 店铺ID  当前只有桐庐和海南  2 和 1
     */
    private Long storeId;

    /**
     * 药品类型
     * @see PolicySkuTypeEnum
     */
    private Integer skuType;

    /**
     * 类型展示值
     */
    private String skuTypeValue;

    /**
     * 药品skuCode
     */
    private String skuCode;

    /**
     * 原政策表ID pms_sku_incentive_policy
     */
    private Long originalPolicyId;

    /**
     * 归属人类型
     * @see PolicyOwnerTypeEnum
     */
    private Integer ownerType;

    /**
     * 归属人唯一ID
     */
    private String ownerId;

    /**
     * 归属人名称
     */
    private String ownerName;

    /**
     * 来源： 0-数据同步 1-普通添加 2-医生自建 3-科室导入 4-医院导入
     * @see PolicySourceEnum
     */
    private Integer policySource;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 模式：1-固定金额  2-固定比例 3-无收益 4-总提成模式 5-医生汇总提成模式
     * @see com.drstrong.health.product.model.enums.EarningPolicyTypeEnum
     */
    private Integer policyMode;

    /**
     * 政策值 示例：[{value: 20, minSales: 0, maxSales: 1000, policyMode: 2}]
     */
    private String policyValue;

    /**
     * 政策值 示例：[{value: 20, minSales: 0, maxSales: 1000, policyMode: 2}]
     */
    // private List<PolicyInfoOwner.PolicyValueInfo> policyValueJson;

    /**
     * jsos字符串
     */
    private String simplePolicyValue;

    /**
     * jsos字符串
     */
    private String showPolicyValue;

    /**
     * 生效状态：-1 已失效  0 待生效  1 生效
     */
    private Integer effectiveStatus;
    /**
     * 生效时间
     */
    private Date effectiveTime;

    /**
     * 失效时间
     */
    private Date expiryTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * remarks
     */
    private String policyRemarks;

    /**
     * remarks
     */
    private String relationRemarks;

    /**
     * remarks
     */
    private String ownerRemarks;

    /**
     * 更新时间
     */
    private Date policyUpdateTime;

    /**
     * 计算指标：com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum
     */
    @ApiModelProperty("计算维度")
    private String calculationDimensions;

    /**
     * 重写 ownerType的set方法
     */
    public PolicyInfoBO setOwnerType(Integer ownerTypeCode) {
        this.ownerType = ownerTypeCode;
        initCooperationType();
        return this;
    }

    /**
     * 重写 policyCommissionType的set方法
     */
    public PolicyInfoBO setPolicyCommissionType(Integer policyCommissionTypeCode) {
        this.policyCommissionType = policyCommissionTypeCode;
        initCooperationType();
        return this;
    }

    /**
     * 重写 policyPlatformType 的set方法
     */
    public PolicyInfoBO setPolicyPlatformType(Integer policyPlatformTypeCode) {
        this.policyPlatformType = policyPlatformTypeCode;
        initPolicySourceTypeValue();
        return this;
    }

    /**
     * 重写 policyType 的set方法
     */
    public PolicyInfoBO setPolicyType(Integer policyTypeCode) {
        this.policyType = policyTypeCode;
        initPolicySourceTypeValue();
        return this;
    }

    /**
     * 重写 policyDimension 的set 方法
     */
    public PolicyInfoBO setPolicyDimension(Integer policyDimensionCode) {
        this.policyDimension = policyDimensionCode;
        initPolicySourceTypeValue();
        return this;
    }


    /**
     * 重写 skuType 的set方法
     */
    public PolicyInfoBO setSkuType(Integer skuTypeCode) {
        this.skuType = skuTypeCode;
        if (StrUtil.isEmpty(skuTypeValue)) {
            PolicySkuTypeEnum skuTypeEnum = PolicySkuTypeEnum.getByCode(skuTypeCode);
            if (skuTypeEnum != null) {
                this.skuTypeValue = skuTypeEnum.getValue();
            }
        }
        return this;
    }

    public void initCooperationType() {
        // 赋值完全后再设置合作类型的值
        if (this.ownerType != null && this.policyCommissionType != null) {
            if (PolicyCommissionTypeEnum.OWNER.getCode().equals(this.policyCommissionType)) {
                this.cooperationType = 3;
                return;
            }
            if (PolicyOwnerTypeEnum.COOPERATION_NOT_OWNER.getCode().equals(this.ownerType)) {
                this.cooperationType = 2;
                return;
            }
            if (PolicyOwnerTypeEnum.COOPERATION_OWNER.getCode().equals(this.ownerType)) {
                this.cooperationType = 1;
                return;
            }
            this.cooperationType = 0;
        }
    }

    public void initPolicySourceTypeValue() {
        // 赋值完全后再设置政策来源的值
        if (this.policyDimension != null && this.policyPlatformType != null && this.policyType != null) {
            StringBuilder sb = new StringBuilder();
            if (this.policyPlatformType.equals(PolicyPlatformTypeEnum.PLATFORM.getCode())) {
                sb.append("平台");
            } else if (PolicyTypeEnum.DOCTOR.getCode().equals(this.policyType)) {
                sb.append("医生");
            } else if (PolicyTypeEnum.DEPT.getCode().equals(this.policyType)) {
                sb.append("科室");
            } else if (PolicyTypeEnum.HOSPITAL.getCode().equals(this.policyType)) {
                sb.append("医院");
            }

            if (PolicyDimensionEnum.SKU_CODE.getCode().equals(this.policyDimension)) {
                sb.append("药品/商品");
            } else if (PolicyDimensionEnum.SKU_TYPE.getCode().equals(this.policyDimension)) {
                sb.append("类型");
            }
            sb.append("政策");
            this.policySourceTypeValue = sb.toString();
        }
    }

    /**
     * 根据 policyValue 的值 设置simplePolicyValue的值
     * policyValue的值是json字符串 格式大概是这种： [{value: 20, minSales: 0, maxSales: 1000, policyMode: 2}]  simplePolicyValue的值取其中第一个value的值
     */
    public void setPolicyValue(String policyValue) {
        this.policyValue = policyValue;

        try {
            if (StrUtil.isEmpty(simplePolicyValue)) {
                // 将 JSON 字符串解析为 JSONArray
                JSONObject firstObject = new JSONArray(policyValue).getJSONObject(0);
                this.simplePolicyValue = firstObject.getStr("value");
            }
        } catch (Exception e) {
            this.simplePolicyValue = StrUtil.EMPTY;
        }
    }

    public static void main(String[] args) {
        // 示例 policyValue JSON 字符串
        String policyValue = "[{\"value\": \"20\", \"minSales\": 0, \"maxSales\": 1000, \"policyMode\": 2}]";

        // 调用方法处理并获取 simplePolicyValue
        String simplePolicyValue = processPolicyValue(policyValue);

        // 输出结果
        System.out.println("simplePolicyValue: " + simplePolicyValue);
    }

    /**
     * 根据 policyValue 的值设置 simplePolicyValue 的值。
     * @param policyValue JSON 字符串，格式为：[{"value": "20", "minSales": 0, "maxSales": 1000, "policyMode": 2}]
     * @return simplePolicyValue 的值，取 policyValue 中第一个对象的 value 值
     */
    public static String processPolicyValue(String policyValue) {
        try {
            // 将 JSON 字符串解析为 JSONArray
            JSONArray jsonArray = new JSONArray(policyValue);

            // 获取第一个 JSONObject
            JSONObject firstObject = jsonArray.getJSONObject(0);

            // 获取 value 值
            String value = firstObject.getStr("value");

            return value;
        } catch (Exception e) {
            // 处理解析异常
            System.err.println("解析 policyValue 时发生错误: " + e.getMessage());
            return StrUtil.EMPTY; // 返回默认值或抛出异常，根据实际需求处理
        }
    }

}
