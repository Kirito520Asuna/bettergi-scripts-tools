package com.cloud_guest.runner;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cloud_guest.entitys.ClassConvert;
import com.cloud_guest.entitys.pojo.AutoPlanConfig;
import com.cloud_guest.entitys.pojo.AutoPlanUidGlobalConfig;
import com.cloud_guest.entitys.pojo.UidInfoConfig;
import com.cloud_guest.entitys.vo.AutoPlanVo;
import com.cloud_guest.service.AutoPlanService;
import com.google.common.collect.Maps;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.quartz.QuartzProperties;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 数据库初始化器：在 @PostConstruct 阶段执行建表脚本，并在脚本完成后手动启动 Quartz 调度器。
 * 通过 @DependsOn("dataSource") 确保数据源已就绪。
 * 改造：执行ADD COLUMN前先判断表&字段是否存在，消除依赖异常判断逻辑
 */
@Slf4j
@Component
@AllArgsConstructor
@DependsOn("dataSource")       // 保证 DataSource 已初始化
@ConditionalOnProperty(prefix = "spring.datasource.init", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DatabaseInitRunner {

    private final DataSource dataSource;
    private final ResourceLoader resourceLoader;
    private final Scheduler scheduler;
    private final JdbcTemplate jdbcTemplate;

    private static final List<DbScript> DB_SCRIPT_LIST = new ArrayList<>();

    /**
     * 数据库脚本
     *
     * @param dbType           数据库类型
     * @param format           列脚本格式
     * @param formatSize       列脚本格式个数
     * @param remarkFormat     列注释格式
     * @param remarkFormatSize 列注释格式个数
     */
    record SqlFormat(String dbType, String format, int formatSize, String remarkFormat, int remarkFormatSize) {
    }

    /**
     * 数据库脚本
     *
     * @param dbType         数据库类型
     * @param scriptFileName 脚本文件名
     * @param scriptSqlList  脚本
     */
    record DbScript(String dbType, String scriptFileName, List<ColumnSql> scriptSqlList) {
    }

    /**
     * 数据库脚本
     *
     * @param table  表名
     * @param column 列名
     * @param remark 列注释
     * @param sql    列脚本
     */
    record ColumnSql(String table, String column, String remark, String sql) {
    }

    /**
     * 数据库表脚本
     *
     * @param table   表名
     * @param columns 列
     */
    record SqlTable(String table, List<SqlColumn> columns) {
    }

    /**
     * 数据库表脚本
     *
     * @param column 列名
     * @param remark 列注释
     * @param types  数据库列类型
     */
    record SqlColumn(String column, String remark, List<DbSqlType> types) {
    }

    /**
     * 数据库列类型
     *
     * @param db            数据库类型
     * @param type          列类型
     * @param columnDefault 列默认值
     */
    record DbSqlType(String db, String type, String columnDefault) {
    }

    static final String SQLite = "SQLite", MySQL = "MySQL", PostgreSQL = "PostgreSQL";
    static final SqlFormat SQLiteFormat = new SqlFormat(SQLite, "ALTER TABLE %s ADD COLUMN %s %s DEFAULT %s", 4, StrUtil.EMPTY, 0),
            MySQLFormat = new SqlFormat(MySQL, "ALTER TABLE %s ADD COLUMN %s %s DEFAULT %s COMMENT '%s' AFTER `remark`", 5, StrUtil.EMPTY, 0),
            PostgreSQLFormat = new SqlFormat(PostgreSQL, "ALTER TABLE %s ADD COLUMN %s %s DEFAULT %s", 4, "COMMENT ON COLUMN %s.%s IS '%s'", 3);

    static {
        Map<String, SqlFormat> SqlFormatMap = Maps.newLinkedHashMap();

        SqlFormatMap.put(SQLite, SQLiteFormat);
        SqlFormatMap.put(MySQL, MySQLFormat);
        SqlFormatMap.put(PostgreSQL, PostgreSQLFormat);
        //=================================================================================================================
        List<SqlTable> sqlTableList = CollUtil.newArrayList();
        //uid
        SqlTable uidSQL = new SqlTable(UidInfoConfig.TABLE_NAME,
                List.of(
                        new SqlColumn(
                                UidInfoConfig.COL_USERNAME, UidInfoConfig.REMARK_COL_USERNAME,
                                List.of(
                                        new DbSqlType(SQLite, "TEXT", "NULL"),
                                        new DbSqlType(MySQL, "VARCHAR(255)", "NULL"),
                                        new DbSqlType(PostgreSQL, "VARCHAR(255)", "NULL")
                                )
                        ),
                        new SqlColumn(
                                UidInfoConfig.COL_PASSWORD, UidInfoConfig.REMARK_COL_PASSWORD,
                                List.of(
                                        new DbSqlType(SQLite, "TEXT", "NULL"),
                                        new DbSqlType(MySQL, "VARCHAR(255)", "NULL"),
                                        new DbSqlType(PostgreSQL, "VARCHAR(255)", "NULL")
                                )
                        ),
                        new SqlColumn(
                                UidInfoConfig.COL_SALT, UidInfoConfig.REMARK_COL_SALT,
                                List.of(
                                        new DbSqlType(SQLite, "TEXT", "NULL"),
                                        new DbSqlType(MySQL, "VARCHAR(255)", "NULL"),
                                        new DbSqlType(PostgreSQL, "VARCHAR(255)", "NULL")
                                )
                        )
                )
        );
        sqlTableList.add(uidSQL);
        SqlTable autoPlanSQL = new SqlTable(AutoPlanConfig.TABLE_NAME,
                List.of(
                        new SqlColumn(
                                AutoPlanConfig.COL_JSON, AutoPlanConfig.REMARK_COL_JSON,
                                List.of(
                                        new DbSqlType(SQLite, "TEXT", "NULL"),
                                        new DbSqlType(MySQL, "TEXT", "NULL"),
                                        new DbSqlType(PostgreSQL, "TEXT", "NULL")
                                )
                        ),
                        new SqlColumn(
                                AutoPlanConfig.COL_AUTO_BOSS, AutoPlanConfig.REMARK_COL_AUTO_BOSS,
                                List.of(
                                        new DbSqlType(SQLite, "TEXT", "NULL"),
                                        new DbSqlType(MySQL, "TEXT", "NULL"),
                                        new DbSqlType(PostgreSQL, "TEXT", "NULL")
                                )
                        ),
                        new SqlColumn(
                                AutoPlanConfig.COL_RECORD, AutoPlanConfig.REMARK_COL_RECORD,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "0"),
                                        new DbSqlType(MySQL, "TINYINT(1)", "1"),
                                        new DbSqlType(PostgreSQL, "BOOLEAN", "false")
                                )
                        ),
                        new SqlColumn(
                                AutoPlanConfig.COL_CULTIVATE, AutoPlanConfig.REMARK_COL_CULTIVATE,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "0"),
                                        new DbSqlType(MySQL, "TINYINT(1)", "0"),
                                        new DbSqlType(PostgreSQL, "BOOLEAN", "false")
                                )
                        )
                )
        );
        sqlTableList.add(autoPlanSQL);
        SqlTable autoPlanUidGlobalConfig = new SqlTable(AutoPlanUidGlobalConfig.TABLE_NAME,
                List.of(
                        new SqlColumn(AutoPlanUidGlobalConfig.COL_STYGIAN_ONSLAUGHT, AutoPlanUidGlobalConfig.REMARK_STYGIAN_ONSLAUGHT,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "0"),
                                        new DbSqlType(MySQL, "TINYINT(1)", "0"),
                                        new DbSqlType(PostgreSQL, "BOOLEAN", "false")
                                )
                        ),
                        new SqlColumn(AutoPlanUidGlobalConfig.COL_HOLY_RELIC, AutoPlanUidGlobalConfig.REMARK_HOLY_RELIC,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "0"),
                                        new DbSqlType(MySQL, "TINYINT(1)", "0"),
                                        new DbSqlType(PostgreSQL, "BOOLEAN", "false")
                                )
                        ),

                        new SqlColumn(AutoPlanUidGlobalConfig.COL_HOLY_RELIC_JSON, AutoPlanUidGlobalConfig.REMARK_HOLY_RELIC_JSON,
                                List.of(
                                        new DbSqlType(SQLite, "TEXT", "NULL"),
                                        new DbSqlType(MySQL, "TEXT", "NULL"),
                                        new DbSqlType(PostgreSQL, "TEXT", "NULL")
                                )

                        ),
                        new SqlColumn(AutoPlanUidGlobalConfig.COL_RETRY_COUNT, AutoPlanUidGlobalConfig.REMARK_RETRY_COUNT,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "3"),
                                        new DbSqlType(MySQL, "INT", "3"),
                                        new DbSqlType(PostgreSQL, "INT", "3")
                                )

                        ),

                        new SqlColumn(AutoPlanUidGlobalConfig.COL_CYCLE_PLAN, AutoPlanUidGlobalConfig.REMARK_CYCLE_PLAN,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "0"),
                                        new DbSqlType(MySQL, "TINYINT(1)", "0"),
                                        new DbSqlType(PostgreSQL, "BOOLEAN", "false")
                                )
                        ),

                        new SqlColumn(AutoPlanUidGlobalConfig.COL_EXCLUDE_RUN_EXCEPTION, AutoPlanUidGlobalConfig.REMARK_EXCLUDE_RUN_EXCEPTION,
                                List.of(
                                        new DbSqlType(SQLite, "INTEGER", "0"),
                                        new DbSqlType(MySQL, "TINYINT(1)", "0"),
                                        new DbSqlType(PostgreSQL, "BOOLEAN", "false")
                                )
                        )

                )
        );
        sqlTableList.add(autoPlanUidGlobalConfig);
        //=================================================================================================================
        Map<String, List<ColumnSql>> SqlScriptMap = Maps.newLinkedHashMap();
        List<ColumnSql> SQLiteScripts = CollUtil.newArrayList(),
                MySQLScripts = CollUtil.newArrayList(),
                PostgreSQLScripts = CollUtil.newArrayList();
        SqlScriptMap.put(SQLite, SQLiteScripts);
        SqlScriptMap.put(MySQL, MySQLScripts);
        SqlScriptMap.put(PostgreSQL, PostgreSQLScripts);
        //=================================================================================================================
        sqlTableList.forEach(sqlTable -> {
            String table = sqlTable.table();
            sqlTable.columns().forEach(sqlColumn -> {
                String column = sqlColumn.column();
                String remark = sqlColumn.remark();
                sqlColumn.types().forEach(type -> {
                    SqlFormat sqlFormat = SqlFormatMap.get(type.db());
                    // 参数顺序：表名, 列名, 类型, DEFAULT值[, COMMENT值]
                    List<String> args = CollUtil.newArrayList(table, column, type.type(), type.columnDefault());
                    if (sqlFormat.formatSize() == 5) {
                        // MySQL 格式多一个 COMMENT 参数
                        args.add(remark);
                    }
                    List<ColumnSql> scripts = SqlScriptMap.get(type.db());
                    String sql = String.format(sqlFormat.format(), (Object[]) args.toArray(new String[sqlFormat.formatSize()]));
                    scripts.add(new ColumnSql(table, column, remark, sql));
                    // 支持 COMMENT ON 语句的数据库（如 PostgreSQL）补充列注释脚本
                    if (sqlFormat.remarkFormatSize() > 0 && !StrUtil.isBlankIfStr(sqlFormat.remarkFormat())) {
                        String remarkSql = String.format(sqlFormat.remarkFormat(), table, column, remark);
                        scripts.add(new ColumnSql(table, column, remark, remarkSql));
                    }
                });
            });
        });
        //=================================================================================================================
        DB_SCRIPT_LIST.add(
                new DbScript(SQLite, "classpath:sql/sqlite.sql", SQLiteScripts)
        );

        DB_SCRIPT_LIST.add(
                new DbScript(PostgreSQL, "classpath:sql/pgsql.sql", PostgreSQLScripts)
        );

        DB_SCRIPT_LIST.add(
                new DbScript(MySQL, "classpath:sql/mysql.sql", MySQLScripts)
        );
    }

    /**
     * 检查异常消息中是否包含指定的关键字，以判断是否为列已存在的错误（保留，用于兜底异常捕获）
     *
     * @param e    捕获的异常对象
     * @param keys 需要检查的关键字集合
     * @return 如果异常消息中包含任意一个关键字，则返回true，表示列已存在；否则返回false
     */
    private static boolean isColumnAlreadyExistsError(Throwable e, Collection<String> keys) {
        // 遍历异常链，不区分大小写匹配关键字
        while (e != null) {
            String msg = e.getMessage();
            if (msg != null) {
                for (String key : keys) {
                    if (msg.toLowerCase().contains(key.toLowerCase())) {
                        return true;
                    }
                }
            }
            e = e.getCause();
        }
        return false;
    }

    // ===================== 新增：元数据判断方法 =====================

    /**
     * 判断表是否存在
     */
    private boolean isTableExist(String dbType, String tableName) {
        String sql = switch (dbType) {
            case SQLite -> "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?";
            case PostgreSQL ->
                    "SELECT 1 FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = current_schema() AND TABLE_NAME = ? LIMIT 1";
            default ->
                    "SELECT 1 FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? LIMIT 1";
        };

        try {
            // 查空列表判断存在性，避免用 EmptyResultDataAccessException 做流程控制
            return !jdbcTemplate.queryForList(sql, tableName).isEmpty();
        } catch (Exception ex) {
            log.warn("检查表{}存在性异常:{}", tableName, ex.getMessage());
            return false;
        }
    }

    /**
     * 判断字段是否存在
     */
    private boolean isColumnExist(String dbType, String tableName, String columnName) {
        try {
            if (SQLite.equals(dbType)) {
                // sqlite pragma 无法预编译参数
                List<Map<String, Object>> list = jdbcTemplate.queryForList("PRAGMA table_info(" + escapeIdentifier(tableName) + ")");
                return list.stream().anyMatch(row -> columnName.equalsIgnoreCase(String.valueOf(row.get("name"))));
            }
            String schemaCondition = PostgreSQL.equals(dbType) ? "current_schema()" : "DATABASE()";
            String sql = "SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS " +
                    "WHERE TABLE_SCHEMA = " + schemaCondition + " AND TABLE_NAME = ? AND COLUMN_NAME = ? LIMIT 1";
            // 查空列表判断存在性，避免用 EmptyResultDataAccessException 做流程控制
            return !jdbcTemplate.queryForList(sql, tableName, columnName).isEmpty();
        } catch (Exception e) {
            log.warn("检查字段{}.{}存在性异常:{}", tableName, columnName, e.getMessage());
            return false;
        }
    }

    /**
     * SQLite标识符转义，改用双引号（SQL标准）
     */
    private String escapeIdentifier(String name) {
        // SQLite 标准使用双引号，不再使用反引号
        return "\"" + name.replace("\"", "\"\"") + "\"";
    }

    // ==============================================================

    @PostConstruct
    public void init() {
        log.info("====================================");
        // 1. 检测数据库类型并执行脚本
        executeDbScript();
        log.info("====================================");
        // 2. 手动启动 Quartz 调度器
        startQuartzScheduler();
        // 3. 执行数据库字段兼容性处理
        migrateAutoPlanData();
    }

    /**
     * 执行建表脚本与字段迁移（先判断表/字段存在再执行DDL）
     */
    private void executeDbScript() {
        String dbType = detectDatabaseType();
        if (dbType == null) {
            log.warn("无法识别数据库类型，跳过脚本执行");
            return;
        }
        DbScript dbScript = DB_SCRIPT_LIST.stream()
                .filter(script -> script.dbType().equals(dbType))
                .findFirst()
                .orElse(null);
        if (dbScript == null) {
            log.info("数据库类型 {} 未配置对应脚本，跳过", dbType);
            return;
        }

        String location = dbScript.scriptFileName();
        Resource resource = resourceLoader.getResource(location);
        if (resource.exists()) {
            log.info("开始执行数据库脚本：{}", location);
            try (Connection connection = dataSource.getConnection()) {
                ScriptUtils.executeSqlScript(connection, resource);
                log.info("脚本执行完成：{}", location);
            } catch (Exception e) {
                log.error("执行数据库脚本失败：{}", location, e);
            }
        } else {
            log.info("脚本文件 {} 不存在，跳过执行", location);
        }

        List<ColumnSql> sqlList = dbScript.scriptSqlList();
        log.info("准备处理字段迁移，待处理SQL数量：{}", sqlList.size());
        List<ColumnSql> skipList = CollUtil.newArrayList();
        List<ColumnSql> successList = CollUtil.newArrayList();
        // 同表存在性缓存，避免每条DDL重复查询
        Map<String, Boolean> tableExistCache = Maps.newHashMap();
        for (ColumnSql columnSql : sqlList) {
            String table = columnSql.table();
            String column = columnSql.column();
            String sqlText = columnSql.sql();
            if (StrUtil.isBlank(sqlText)) {
                continue;
            }
            if (!tableExistCache.computeIfAbsent(table, t -> isTableExist(dbType, t))) {
                log.warn("[跳过] 表 `{}` 不存在，不执行SQL:{}", table, sqlText);
                skipList.add(columnSql);
                continue;
            }
            // COMMENT ON COLUMN语句不需要判断字段，直接执行
            boolean isCommentSql = sqlText.startsWith("COMMENT ON COLUMN");
            if (!isCommentSql && isColumnExist(dbType, table, column)) {
                skipList.add(columnSql);
                continue;
            }
            try {
                log.info("[执行DDL] `{}.{}`,备注:{},sql:{}", table, column, columnSql.remark(), sqlText);
                jdbcTemplate.execute(sqlText);
                successList.add(columnSql);
            } catch (Exception e) {
                // 兜底捕获，防止极端情况
                if (isColumnAlreadyExistsError(e, List.of("duplicate column", "already exists"))) {
                    skipList.add(columnSql);
                } else {
                    log.warn("执行迁移脚本失败: {}", sqlText, e);
                }
            }
        }
        successList.forEach(sql -> log.info("[字段执行成功] `{}.{}`,备注:{}", sql.table(), sql.column(), sql.remark()));
        skipList.forEach(sql -> log.warn("[已跳过] `{}.{}`", sql.table(), sql.column()));
    }

    /**
     * 按配置延迟手动启动 Quartz 调度器
     */
    private void startQuartzScheduler() {
        try {
            Duration startupDelay = SpringUtil.getBean(QuartzProperties.class).getStartupDelay();
            long delaySeconds = startupDelay.toSeconds();
            log.info("Quartz 调度器延迟[{}s]", delaySeconds);
            TimeUnit.SECONDS.sleep(delaySeconds);
            scheduler.start();
            log.info("Quartz 调度器已手动启动");
        } catch (SchedulerException e) {
            log.error("启动 Quartz 调度器失败", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    /**
     * 数据库字段兼容性处理：将旧字段配置迁移为 json 字段
     */
    private void migrateAutoPlanData() {
        AutoPlanService planService = SpringUtil.getBean(AutoPlanService.class);
        // 先一次性取出待迁移记录ID：边更新边翻页会因 isNull 条件结果集变化而漏处理
        List<Long> ids = planService.lambdaQuery()
                .select(AutoPlanConfig::getId)
                .isNull(AutoPlanConfig::getJson)
                .list().stream().map(AutoPlanConfig::getId).toList();
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        int pageSize = 500;
        long totalUpdated = 0;
        long start = System.currentTimeMillis();
        for (List<Long> batchIds : CollUtil.split(ids, pageSize)) {
            List<AutoPlanConfig> updated = planService.listByIds(batchIds).stream()
                    .map(info -> {
                        AutoPlanVo convert = ClassConvert.convert(AutoPlanConfig.class, AutoPlanVo.class, info);
                        return ClassConvert.convert(AutoPlanVo.class, AutoPlanConfig.class, convert);
                    }).toList();
            if (CollUtil.isNotEmpty(updated)) {
                planService.saveOrUpdateBatch(updated, pageSize);
                totalUpdated += updated.size();
            }
        }
        if (totalUpdated > 0)
            log.info("数据兼容性迁移耗时: {} ms，更新记录数: {}", System.currentTimeMillis() - start, totalUpdated);
    }

    /**
     * 检测数据库类型的方法
     * 通过获取数据库连接的元数据信息，提取数据库名称，并与预定义的数据库类型列表进行匹配
     *
     * @return String 返回匹配到的数据库类型，如果无法确定则返回null
     */
    private String detectDatabaseType() {
        try (Connection connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName();
            log.debug("检测到数据库产品名：{}", productName);
            if (productName != null) {
                // 不区分大小写匹配预定义的数据库类型
                String lower = productName.toLowerCase();
                for (DbScript dbScript : DB_SCRIPT_LIST) {
                    if (lower.contains(dbScript.dbType().toLowerCase())) {
                        return dbScript.dbType();
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取数据库连接失败", e);
        }
        return null;
    }
}
