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
import org.dromara.gaokao.domain.bo.GaokaoUserPreferenceBo;
import org.dromara.gaokao.domain.vo.GaokaoUserPreferenceVo;
import org.dromara.gaokao.service.GaokaoUserPreferenceService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/preference")
public class GaokaoUserPreferenceController extends BaseController {

    private final GaokaoUserPreferenceService gaokaoUserPreferenceService;

    @SaCheckPermission("gaokao:preference:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoUserPreferenceVo> list(@Validated(QueryGroup.class) GaokaoUserPreferenceBo bo, PageQuery pageQuery) {
        return gaokaoUserPreferenceService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:preference:export")
    @Log(title = "用户偏好", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoUserPreferenceBo bo, HttpServletResponse response) {
        List<GaokaoUserPreferenceVo> list = gaokaoUserPreferenceService.queryList(bo);
        ExcelUtil.exportExcel(list, "用户偏好", GaokaoUserPreferenceVo.class, response);
    }

    @SaCheckPermission("gaokao:preference:query")
    @GetMapping("/{id}")
    public R<GaokaoUserPreferenceVo> getInfo(@NotNull(message = "主键不能为空")
                                                @PathVariable("id") Long id) {
        return R.ok(gaokaoUserPreferenceService.queryById(id));
    }

    @SaCheckPermission("gaokao:preference:add")
    @Log(title = "用户偏好", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoUserPreferenceBo bo) {
        return toAjax(gaokaoUserPreferenceService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:preference:edit")
    @Log(title = "用户偏好", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoUserPreferenceBo bo) {
        return toAjax(gaokaoUserPreferenceService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:preference:remove")
    @Log(title = "用户偏好", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoUserPreferenceService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
