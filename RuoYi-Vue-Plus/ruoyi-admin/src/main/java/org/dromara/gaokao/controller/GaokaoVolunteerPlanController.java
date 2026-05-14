package org.dromara.gaokao.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.gaokao.domain.bo.GaokaoVolunteerPlanBo;
import org.dromara.gaokao.domain.vo.GaokaoVolunteerPlanVo;
import org.dromara.gaokao.service.GaokaoVolunteerPlanService;
import org.dromara.system.domain.bo.SysUserBo;
import org.dromara.system.domain.vo.SysUserVo;
import org.dromara.system.service.ISysUserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/plan")
public class GaokaoVolunteerPlanController extends BaseController {

    private final GaokaoVolunteerPlanService gaokaoVolunteerPlanService;
    private final ISysUserService userService;

    @SaCheckPermission("gaokao:plan:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoVolunteerPlanVo> list(@Validated(QueryGroup.class) GaokaoVolunteerPlanBo bo, PageQuery pageQuery) {
        return gaokaoVolunteerPlanService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:plan:export")
    @Log(title = "志愿方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoVolunteerPlanBo bo, HttpServletResponse response) {
        List<GaokaoVolunteerPlanVo> list = gaokaoVolunteerPlanService.queryList(bo);
        ExcelUtil.exportExcel(list, "志愿方案", GaokaoVolunteerPlanVo.class, response);
    }

    @SaCheckPermission("gaokao:plan:query")
    @GetMapping("/{id}")
    public R<GaokaoVolunteerPlanVo> getInfo(@NotNull(message = "主键不能为空")
                                                @PathVariable("id") Long id) {
        return R.ok(gaokaoVolunteerPlanService.queryById(id));
    }

    @SaCheckPermission("gaokao:plan:add")
    @Log(title = "志愿方案", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoVolunteerPlanBo bo) {
        return toAjax(gaokaoVolunteerPlanService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:plan:edit")
    @Log(title = "志愿方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoVolunteerPlanBo bo) {
        return toAjax(gaokaoVolunteerPlanService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:plan:remove")
    @Log(title = "志愿方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoVolunteerPlanService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    @SaCheckPermission("gaokao:plan:list")
    @GetMapping("/user/list")
    public TableDataInfo<SysUserVo> userList(SysUserBo user, PageQuery pageQuery) {
        return userService.selectPageUserList(user, pageQuery);
    }
}
