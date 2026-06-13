//package cn.strong.letao.work.task.facade;
//
//import cn.strong.leke.framework.exceptions.ValidateException;
//import cn.strong.leke.framework.web.JsonResult;
//import com.dtflys.forest.Forest;
//import com.dtflys.forest.backend.okhttp3.OkHttp3Backend;
//import com.dtflys.forest.utils.TypeReference;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
//import java.util.*;
//
///**
// *
// * @author Mars
// * @date 2025/8/18 14:38
// */
//@Slf4j
//@Component
//public class LekeBeikeFacade {
//
//    /**
//     * 乐桃APP服务-根据用户ID恢复用户接口URL
//     */
//    private static final String BEIKE_FIND_PKG_BY_COURSE_SINGLE_ID = "https://beike.leke.cn/api/n/findPkgByCourseSingleId.htm";
//
//    public List<Object> getResourceListByCourseSingleId(Long courseSingleId) {
//        JsonResult jsonResult = Forest.post(BEIKE_FIND_PKG_BY_COURSE_SINGLE_ID)
//                .backend(OkHttp3Backend.NAME)
//                .connectTimeout(5000)
//                .readTimeout(5000)
//                .maxRetryCount(2)
//                .addQuery("courseSingleId", courseSingleId)
//                .execute(new TypeReference<JsonResult>() {});
//        if (!jsonResult.isSuccess()) {
//            log.error("根据课程ID获取备课包失败, courseSingleId={}, jsonResult={}", courseSingleId, jsonResult);
//            throw new ValidateException("获取备课包失败");
//        }
//        Map<String, Object> dataMap = jsonResult.getDatas();
//        Object pkgs = dataMap.get("pkgs");
//        if (Objects.isNull(pkgs)) {
//            return Collections.emptyList();
//        }
//
//        // 提取所有 beikeUnitCommit.resources 内容
//        return extractResources(pkgs);
//    }
//
//    /**
//     * 从pkgs数据中提取resources资源列表
//     *
//     * @param pkgs 包含备课包信息的数据
//     * @return 资源列表
//     */
//    @SuppressWarnings("unchecked")
//    private List<Object> extractResources(Object pkgs) {
//        List<Object> allResources = new ArrayList<>();
//        if (!(pkgs instanceof List)) {
//            return allResources;
//        }
//
//        List<Map<String, Object>> pkgList = (List<Map<String, Object>>) pkgs;
//        for (Map<String, Object> pkg : pkgList) {
//            if (pkg == null) {
//                continue;
//            }
//
//            Map<String, Object> beikeUnitCommit = (Map<String, Object>) pkg.get("beikeUnitCommit");
//            if (beikeUnitCommit == null) {
//                continue;
//            }
//
//            Object resources = beikeUnitCommit.get("resources");
//            if (resources instanceof List) {
//                allResources.addAll((List<?>) resources);
//            }
//        }
//        return allResources;
//    }
//}