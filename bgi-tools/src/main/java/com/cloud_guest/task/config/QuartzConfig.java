package com.cloud_guest.task.config;


import cn.hutool.extra.spring.SpringUtil;
import com.cloud_guest.entitys.pojo.SysJob;
import com.cloud_guest.mp.utils.PageUtils;
import com.cloud_guest.service.SysJobService;
import com.cloud_guest.task.domain.TaskDef;
import com.cloud_guest.task.domain.TaskInfo;
import com.cloud_guest.task.enums.CronTemplate;
import com.cloud_guest.task.enums.QuartzGroup;
import com.cloud_guest.task.enums.QuartzName;
import com.cloud_guest.task.job.*;
import com.cloud_guest.task.util.QuartzUtil;
import com.cloud_guest.utils.bean.CustomBeanUtils;
import com.cloud_guest.utils.task.ScheduleUtils;
import com.google.common.collect.Maps;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.*;

/**
 * @author Yao
 * @date 2024/5/28 17:52
 */
@Configuration
@Slf4j
public class QuartzConfig {
    @Resource
    private SysJobService sysJobService;
    public static final String TASK_LOG_KEY = "[定时任务]";

    // 系统级内置任务列表
    public static final List<TaskInfo> TASKS = new ArrayList<>();

    public void initTasks() {
        List<TaskInfo> tasks = List.of(
                new TaskDef(QuartzName.SECONDS_1, QuartzGroup.DEFAULT, Seconds1Job.class, CronTemplate.SECONDS).buildToTaskInfo(),
                new TaskDef(QuartzName.SECONDS_3, QuartzGroup.DEFAULT, Seconds3Job.class, CronTemplate.SECONDS).buildToTaskInfo(),
                new TaskDef(QuartzName.SECONDS_10, QuartzGroup.DEFAULT, Seconds10Job.class, CronTemplate.SECONDS).buildToTaskInfo(),
                new TaskDef(QuartzName.SECONDS_30, QuartzGroup.DEFAULT, Seconds30Job.class, CronTemplate.SECONDS).buildToTaskInfo(),
                new TaskDef(QuartzName.MINUTE_1, QuartzGroup.DEFAULT, Minute1Job.class, CronTemplate.MINUTE).buildToTaskInfo(),
                new TaskDef(QuartzName.CLOCK_0, QuartzGroup.DEFAULT, Clock0Job.class, CronTemplate.CLOCK).buildToTaskInfo()
        );
        // 先清空再添加，避免重复调用时任务定义叠加
        TASKS.clear();
        TASKS.addAll(tasks);
    }

    @PostConstruct
    public void init() throws SchedulerException {
        initTasks();
        Scheduler scheduler = SpringUtil.getBean(Scheduler.class);
        scheduler.clear();
        registerSystemTasks();
        registerDbJobs(scheduler);
        // 调度器未启动则兜底启动
        if (!scheduler.isStarted()) {
            scheduler.start();
        }
        log.info("所有 Quartz 任务动态注册完成");
    }

    /**
     * 注册系统级内置任务
     */
    private void registerSystemTasks() {
        log.info("{}-{}开始动态注册 Quartz 定时任务... 共 {} 个", TASK_LOG_KEY, "[系统级]", TASKS.size());
        for (TaskInfo taskInfo : TASKS) {
            try {
                QuartzUtil.registerTask(taskInfo);
                log.info("{}任务注册成功：{} → {}", TASK_LOG_KEY, taskInfo.getName(), taskInfo.getCronExpression());
            } catch (Exception e) {
                log.error("{}任务注册失败：{}，原因：{}", TASK_LOG_KEY, taskInfo.getName(), e.getMessage(), e);
            }
        }
    }

    /**
     * 注册数据库配置的用户任务
     */
    private void registerDbJobs(Scheduler scheduler) {
        long count = sysJobService.count();
        if (count <= 0) return;
        log.info("{}-{}开始动态注册 Quartz 定时任务... 共 {} 个", TASK_LOG_KEY, "[数据级]", count);
        long pageNumber = 1;
        long pageSize = 100;
        long pageCount = count / pageSize + (count % pageSize > 0 ? 1 : 0);
        for (long i = 0; i < pageCount; i++) {
            try {
                PageUtils.startPage(pageNumber, pageSize);
                List<SysJob> jobList = sysJobService.list();

                for (SysJob job : jobList) {
                    Map<String, Object> jobMap = Maps.newLinkedHashMap();
                    CustomBeanUtils.copyPropertiesIgnoreNull(job, jobMap);
                    ScheduleUtils.createScheduleJob(scheduler, jobMap);
                }
                pageNumber++;
            } catch (Exception e) {
                log.error("{}[数据级]任务初始化失败", TASK_LOG_KEY, e);
            }
        }
    }

}
