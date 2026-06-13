package com.naiterui.ehp.bs.cms.modules.combination.constants;

import java.util.Arrays;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/14 17:23
 * @ClassName: BaseCombinationConstant
 * @Description : 组合方基本枚举
 */
public class BaseCombinationConstant {

    public static final List<String> combinationExportText = Arrays.asList(
            "ID", "排序值", "西医诊断", "中医证型", "推荐方名称", "单疗程天数", "推荐疗程数", "互联网医院",
            "产品1（sku编码）", "产品1（产品名称）", "产品1数量",
            "产品2（sku编码）", "产品2（产品名称）", "产品2数量",
            "产品3（sku编码）", "产品3（产品名称）", "产品3数量",
            "产品4（sku编码）", "产品4（产品名称）", "产品4数量",
            "产品5（sku编码）", "产品5（产品名称）", "产品5数量",
            "产品6（sku编码）", "产品6（产品名称）", "产品6数量", "");

    public static final Integer DIAGNOSIS_MAX_SIZE = 1000;
    public static final Integer CHINESE_DIAGNOSIS_MAX_SIZE = 10;
    public static final Integer NAME_MAX_SIZE = 20;
    public static final Integer SORT_MIN_SIZE = 1;
    public static final Integer SORT_MAX_SIZE = 100000000;
    public static final Integer SINGLE_TREATMENT_DAYS_MIN_SIZE = 1;
    public static final Integer RECOMMENDED_TREATMENT_DAYS_MIN_SIZE = 1;
    public static final Integer SINGLE_TREATMENT_DAYS_MAX_SIZE = 1000;
    public static final Integer RECOMMENDED_TREATMENT_DAYS_MAX_SIZE = 100;
    public static final Integer MEDICATION_MAX_SIZE = 6;
    public static final Integer IMPORT_MAX_SIZE = 500;
    public static final Integer CHECK_TYPE_FAIL_SKU_COUNT_MAX = 999;

    public static final Integer DIAGNOSIS = 1;
    public static final Integer CHINESE_DIAGNOSIS = 2;

    /**
     * 校验结果标识 0-失败，1-成功
     */
    public static final Integer CHECK_TYPE_FAIL = 0;
    public static final Integer CHECK_TYPE_SUCCESS = 1;

    /**
     * 校验审核结果文本Str
     */
    public static final String CHECK_TYPE_SUCCESS_INSERT = "审核通过，新增";
    public static final String CHECK_TYPE_SUCCESS_UPDATE = "审核通过，修改";

    public static final String CHECK_TYPE_FAIL_ID_NOT_EXIST = "ID不存在";
    public static final String CHECK_TYPE_FAIL_ID_REPEAT = "ID重复";

    public static final String CHECK_TYPE_FAIL_DIAGNOSIS_IS_NULL = "西医诊断不能为空";
    public static final String CHECK_TYPE_FAIL_DIAGNOSIS_SQL_IS_NULL = "西医诊断库为空";
    public static final String CHECK_TYPE_FAIL_DIAGNOSIS_REPEAT = "%s诊断重复";
    public static final String CHECK_TYPE_FAIL_DIAGNOSIS_NOT_EXIST = "%s诊断不在诊断库中";
    public static final String CHECK_TYPE_FAIL_DIAGNOSIS_GREATER_MAX = "诊断数量超过%s个";

    public static final String CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_IS_NULL = "中西证型不能为空";
    public static final String CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_SQL_IS_NULL = "中医证型库为空";
    public static final String CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_NOT_EXIST = "%s证型不在证型库中";
    public static final String CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_GREATER_MAX = "证型数量超过%s个";
    public static final String CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_REPEAT = "%s证型重复";

    public static final String CHECK_TYPE_FAIL_COMBINATION_NAME_IS_NOT_EMPTY = "推荐方名称不能为空";
    public static final String CHECK_TYPE_FAIL_COMBINATION_NAME_GREATER_MAX = "推荐方名称不能超过20个字符";
    public static final String CHECK_TYPE_FAIL_COMBINATION_NAME_REPEAT = "推荐方名称重复";

    public static final String CHECK_TYPE_FAIL_SORT_IS_NOT_NULL = "排序值不能为空";
    public static final String CHECK_TYPE_FAIL_SORT_IN_SECTION = "排序值限1~100000000";

    public static final String CHECK_TYPE_FAIL_SINGLE_TREATMENT_DAYS_IS_NOT_NULL = "单疗程天数不能为空";
    public static final String CHECK_TYPE_FAIL_SINGLE_TREATMENT_DAYS_IN_SECTION = "单疗程天数限1~1000";
    public static final String CHECK_TYPE_FAIL_SINGLE_TREATMENT_DAYS_ERROR = "单疗程天数解析错误";

    public static final String CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_ERROR = "格式出错，用“～”";
    public static final String CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_IN_SECTION = "推荐疗程数限1~100";
    public static final String CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_END_BIG_START = "推荐周期结束疗程应大于开始疗程";
    public static final String CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_START_IS_NOT_NULL = "结束疗程若填，开始疗程不能为空";

    public static final String CHECK_TYPE_FAIL_AGENCY_NAME_IS_NOT_NULL = "互联网医院名称不能为空";
    public static final String CHECK_TYPE_FAIL_AGENCY_NAME_ERROR = "互联网医院不正确";

    public static final String CHECK_TYPE_FAIL_SKU_IS_NOT_NULL = "%sSKU不能为空";
    public static final String CHECK_TYPE_FAIL_SKU_IS_NOT_EXIST = "%sSKU不存在";
    public static final String CHECK_TYPE_FAIL_SKU_IS_OFF = "%sSKU已下架";
    public static final String CHECK_TYPE_FAIL_SKU_IS_NOT_WARE = "%sSKU无库存";
    public static final String CHECK_TYPE_FAIL_SKU_IS_NOT_ENOUGH = "%sSKU库存不足";
    public static final String CHECK_TYPE_FAIL_SKU_HAVE_MAX = "限添加6个产品";
    public static final String CHECK_TYPE_FAIL_SKU_COUNT_IS_NULL = "%sSKU数量不能为空";
    public static final String CHECK_TYPE_FAIL_SKU_NOT_EXIST_AGENCY = "%sSKU不存在于该互联网医院";
    public static final String CHECK_TYPE_FAIL_SKU_DUPLICATE = "%sSKU在该条记录中存在相同重复的药品";

    public static final String CHECK_TYPE_FAIL_USE_STATE_IS_NOT_USED = "推荐方非 “不使用” 状态";

    public static final String CHECK_TYPE_FAIL_PRESCRIPTION_STATUS = "%s协定方失效/协定方未使用/协定方审核未通过";
    public static final String CHECK_TYPE_FAIL_USAGE_DOSAGE_IS_NOT_EXIST = "%s未配置用法用量";
    public static final String CHECK_TYPE_FAIL_SKU_CODE_AND_NAME_IS_NOT_MATCH = "%s产品名称与sku编码不符";
    public static final String CHECK_TYPE_FAIL_SKU_COUNT_MAX_STR = "%s数量超过999";

    /**
     * 导入结果 0-失败，1-成功，2-未导入
     */
    public static final Integer IMPORT_TYPE_FAIL = 0;
    public static final Integer IMPORT_TYPE_SUCCESS = 1;
    public static final Integer IMPORT_TYPE_DEFAULT = 2;

    public static final String IMPORT_SUCCESS_STR = "导入成功";
    public static final String IMPORT_FAIL_STR = "导入失败";
    public static final String IMPORT_DEFAULT_STR = "未导入";
}
