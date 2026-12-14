package com.cloud_guest.controller;

import com.cloud_guest.aop.log.SysLog;
import com.cloud_guest.aop.security.Login;
import com.cloud_guest.entitys.ClassConvert;
import com.cloud_guest.entitys.pojo.DbKV;
import com.cloud_guest.result.Result;
import com.cloud_guest.service.DbKVService;
import com.cloud_guest.utils.StrUtils;
import com.cloud_guest.utils.object.ObjectUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @Author yan
 * @Date 2026/11/18 13:58:49
 * @Description
 */
@Slf4j
@Tag(name = "字典服务")
@RestController
@RequestMapping(value = {"/api/db/"})
public class DbController {
    @Resource
    private DbKVService dbKVService;

    public record DbJson(@Schema String id,@Schema(description = "字典键") String key,@Schema(description = "类型") String type, @Schema(description = "字典值") String json) {
    }

    static {
        ClassConvert.register(DbJson.class, DbKV.class
                , (dbJson) -> {
                    DbKV dbKV = new DbKV();
                    if (StrUtils.isNotBlank(dbJson.id)) dbKV.setId(Long.parseLong(dbJson.id));
                    dbKV.setKeyName(dbJson.key);
                    dbKV.setType(StrUtils.isNotBlank(dbJson.type) ? dbJson.type : dbJson.key);
                    dbKV.setValue(dbJson.json);
                    return dbKV;
                },
                (dbKV) -> {
                    if (ObjectUtils.isEmpty(dbKV)) return null;
                    DbJson dbJson = new DbJson(String.valueOf(dbKV.getId()),dbKV.getKeyName(), dbKV.getType(), dbKV.getValue());
                    return dbJson;
                }
        );
    }
    @Login
    @Operation(summary = "字典编辑")
    @SysLog
    @PutMapping(value = {"edit"})
    public Result<?> edit(@RequestBody DbJson dbJson) {
        DbKV entity = ClassConvert.convert(DbJson.class, DbKV.class, dbJson);
        if (ObjectUtils.isEmpty(entity.getId())){
            dbKVService.save(entity);
        }else {
            dbKVService.updateById(entity);
        }
        return Result.ok(ClassConvert.convert(DbKV.class, DbJson.class, entity));
    }
    @Login
    @Operation(summary = "字典获取")
    @GetMapping(value = {"info"})
    public Result<DbJson> get(@RequestParam String key, @RequestParam(required = false) String type) {
        DbKV kv = dbKVService.getOne(dbKVService.lambdaQueryWrapper().eq(DbKV::getKeyName, key).eq(DbKV::getType, StrUtils.isNotBlank(type)?type:key));
        return Result.ok(ClassConvert.convert(DbKV.class, DbJson.class, kv));
    }

}
