---
trigger: always_on
alwaysApply: true
---

## Maven 编译规范
- 执行 Maven 编译时，**禁止**默认添加 `clean`，除非我明确要求清理缓存。
- 必须始终添加并行编译参数 `-T 1C`。
- 必须添加 `-Dmaven.test.skip=true` 跳过测试。
- 推荐命令模板：`mvn compile -pl <modules> -am -q -T 1C -Dmaven.test.skip=true`

rest of the rule content