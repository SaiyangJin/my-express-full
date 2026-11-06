package com.github.computer114514.common.utils;

/**
 * 为了实现读写分离，请求需要转发到正确的数据库
 * 正是依据这个ThreadLocal做标记判断的
 * 这个类就是操作ThreadLocal，向里面存入标记的工具类
 */
public class MysqlRouterThreadLocalUtil {
    private static final ThreadLocal<String> threadLocal = new ThreadLocal<>();

    /**
     * 本方法负责保存，无参数，向threadlocal中保存一个标记，一个值为"read"的字符串即可
     */
    public static void saveRead() {
        threadLocal.set("read");
    }

    /**
     *  本方法负责读，无参数，读不到就返回null
     */
    public static String get() {
        return threadLocal.get();
    }

    /**
     * 本方法负责删除，无参数，从threadlocal中删除标记
     */
    public static void remove() {
        threadLocal.remove();
    }
}
