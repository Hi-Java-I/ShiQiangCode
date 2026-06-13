package cn.strong.letao.work.task.utils;

import java.util.Collection;
import java.util.Objects;

/**
 * 集合工具类
 * @author Mars
 * @date 2023/8/7 20:35
 */
public class CollectionUtil {
    private CollectionUtil() {}

    public static boolean isNotNullAndEmpty(Collection<?> collection) {
        return collection != null && collection.isEmpty();
    }

    public static boolean isAnyNotNullAndEmpty(Collection<?>... collections) {
        if (Objects.isNull(collections)) {
            return false;
        }
        for (Collection<?> collection : collections) {
            if (isNotNullAndEmpty(collection)) {
                return true;
            }
        }
        return false;
    }
}
