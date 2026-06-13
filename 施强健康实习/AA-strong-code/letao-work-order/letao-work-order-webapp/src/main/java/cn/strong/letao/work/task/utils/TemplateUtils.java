package cn.strong.letao.work.task.utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 模板工具
 *
 * @author Mars
 * @date 2023/8/10 11:45
 */
public final class TemplateUtils {

    /**
     * 内容变量 pattern, ${variable}
     */
    private static final Pattern CONTENT_VARIABLE_REGEX = Pattern.compile("\\$\\{([^}]*)}");

    private TemplateUtils() {
    }

    /**
     * 获取模板内容变量列表
     *
     * @param templateContent 短信模板. 如: 变更通知: 原头衔${companyA}-${userName}, 现头衔${companyB}-${userName}, ${now}
     * @return 参数列表, [companyA, userName, companyB, userName, now]
     */
    public static List<String> getTemplateContentVariables(String templateContent) {
        if (StringUtils.isBlank(templateContent)) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        Matcher matcher = CONTENT_VARIABLE_REGEX.matcher(templateContent);
        while (matcher.find()) {
            result.add(matcher.group(1));
        }
        return result;
    }

    /**
     * 解析模板内容
     *
     * @param templateContent 短信模板. 如: 变更通知: 原头衔${companyA}-${userName}, 现头衔${companyB}-${userName}, ${now}
     * @param templateVariables 短信模板变量
     * @return 内容. 如: 变更通知: 原头衔公司A-李明, 现头衔公司B-李明, 2023-01-01
     */
    public static String parseTemplateContent(String templateContent, Map<String/*变量名*/, String/*值*/> templateVariables) {
        return new StringSubstitutor(templateVariables).replace(templateContent);
    }

}
