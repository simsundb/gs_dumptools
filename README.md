# GaussDB 数据库备份工具

一个基于 Swing 的桌面工具，提供 SSH 远程备份和数据源管理功能。

## 构建与运行

需要 JDK 17 和 Maven：1

```powershell
mvn clean package
java -jar target/gkzx-dbbackup.jar
```

首次运行时，程序会在 JAR 同级目录创建 `CONF`，并释放两份安全的默认配置：

- `CONF/DATASOURCE.JSON`：数据源列表
- `CONF/ssh/ssh_profiles.json`：SSH 备份配置

若外部文件已经存在，程序始终优先读取它，绝不会用 JAR 内默认值覆盖用户修改。开发或运维需要指定其他位置时，可使用 `-Dgkzx.app.home=<目录>`。

`CONF`、旧版 `conf`、构建产物和 IDE 文件均已被 Git 忽略。默认资源不含任何真实主机、账号或密码；请仅在本机生成的 `CONF` 中维护实际凭据。

> 注意：当前密码字段使用 Base64 编码以兼容既有配置，并不提供加密保护。生产环境应限制 `CONF` 目录访问权限，并避免将其复制或提交到版本库。
# gs_dumptools
