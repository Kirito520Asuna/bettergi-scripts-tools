package com.cloud_guest.entitys.pojo;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cloud_guest.entitys.records.UidGlobalInfo;
import com.cloud_guest.exception.exceptions.GlobalException;
import com.cloud_guest.mp.pojo.BaseEntity;
import com.cloud_guest.utils.object.ObjectUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * @Author yan
 * @Date 2026/6/29 9:11:44
 * @Description
 */
@NoArgsConstructor
@Data @Builder
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@TableName(AutoPlanUidGlobalConfig.TABLE_NAME)
@Schema(description = "全局UID自动计划配置")
public class AutoPlanUidGlobalConfig extends BaseEntity {
    @TableId(value = COL_UID)
    @Schema(description = "UID")
    private String uid;
    @TableField(value = COL_CULTIVATE)
    @Schema(description = "启用培养计划")
    private Boolean cultivate;
    @TableField(value = COL_STYGIAN_ONSLAUGHT)
    @Schema(description = REMARK_STYGIAN_ONSLAUGHT)
    private Boolean checkStygianOnslaught;
    @TableField(value = COL_HOLY_RELIC)
    @Schema(description = REMARK_HOLY_RELIC)
    private Boolean checkHolyRelic;
    @TableField(value = COL_HOLY_RELIC_JSON)
    @Schema(description = REMARK_HOLY_RELIC_JSON)
    @Builder.Default
    private String holyRelicJson="{\"threshold_count\":10}";
    @TableField(value = COL_CYCLE_PLAN)
    @Schema(description = REMARK_CYCLE_PLAN)
    private Boolean cyclePlan;
    @TableField(value = COL_RETRY_COUNT)
    @Schema(description = REMARK_RETRY_COUNT)
    @Builder.Default
    private Integer retryCount=3;
    @TableField(value = COL_EXCLUDE_RUN_EXCEPTION)
    @Schema(description = REMARK_EXCLUDE_RUN_EXCEPTION)
    private Boolean excludeRunException;
    //加一个字段全局设置排序规则 存储前端方法 给前端调用,
    public static final String TABLE_NAME = "auto_plan_uid_global_config";
    public static final String COL_UID = "uid";
    public static final String COL_CULTIVATE = "cultivate";
    public static final String COL_STYGIAN_ONSLAUGHT = "check_stygian_onslaught";
    public static final String COL_HOLY_RELIC = "check_holy_relic";
    public static final String COL_HOLY_RELIC_JSON = "holy_relic_json";
    public static final String COL_CYCLE_PLAN = "cycle_plan";
    public static final String COL_RETRY_COUNT = "retry_count";
    public static final String COL_EXCLUDE_RUN_EXCEPTION = "exclude_run_exception";

    public static final String REMARK_EXCLUDE_RUN_EXCEPTION = "排除运行异常";
    public static final String REMARK_STYGIAN_ONSLAUGHT = "启用幽境检查";
    public static final String REMARK_HOLY_RELIC = "启用圣遗物检查";
    public static final String REMARK_RETRY_COUNT = "重试次数";
    public static final String REMARK_CYCLE_PLAN = "启用循环计划";
    public static final String REMARK_HOLY_RELIC_JSON = "圣遗物检查配置";
}
