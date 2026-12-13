package com.github.computer114514.common.mysql;

import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.utils.MysqlRouterThreadLocalUtil;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 自定义路由数据源
 */
public class CustomizedRoutingDatasource extends AbstractRoutingDataSource {
    /**
     * 这个方法用于决定本地要获取哪个数据库实例
     */
    @Override
    protected @Nullable Object determineCurrentLookupKey() {
        //简单，返回key即可，如果threadlocal有对应的read返回read
        String s = MysqlRouterThreadLocalUtil.get();
        if(StrUtil.isBlank(s)||!StrUtil.equals(s,"read")){
            return "write";
        }
        return "read";
    }
}
