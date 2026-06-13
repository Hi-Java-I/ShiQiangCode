package cn.strong.letao.work.order.config;

import cn.strong.common.time.DateHelper;
import com.yomahub.tlog.id.TLogIdGenerator;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/8/3 20:30.
 */
public class CustomTLogIdGenerator extends TLogIdGenerator {
    private static final Random RANDOM = new Random();

    @Override
    public String generateTraceId() {
        return DateHelper.format(LocalDateTime.now(), "yyyyMMddHHmmssS") + (RANDOM.nextInt(89999) + 10000);
    }
}
