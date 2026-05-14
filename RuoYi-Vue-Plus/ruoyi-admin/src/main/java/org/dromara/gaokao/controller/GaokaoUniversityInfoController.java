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
import org.dromara.gaokao.domain.bo.GaokaoUniversityInfoBo;
import org.dromara.gaokao.domain.vo.GaokaoUniversityInfoVo;
import org.dromara.gaokao.service.GaokaoUniversityInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 高校信息Controller
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/university")
public class GaokaoUniversityInfoController extends BaseController {

    private final GaokaoUniversityInfoService gaokaoUniversityInfoService;

    @SaCheckPermission("gaokao:university:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoUniversityInfoVo> list(@Validated(QueryGroup.class) GaokaoUniversityInfoBo bo, PageQuery pageQuery) {
        return gaokaoUniversityInfoService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:university:export")
    @Log(title = "高校信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoUniversityInfoBo bo, HttpServletResponse response) {
        List<GaokaoUniversityInfoVo> list = gaokaoUniversityInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "高校信息", GaokaoUniversityInfoVo.class, response);
    }

    @SaCheckPermission("gaokao:university:query")
    @GetMapping("/{id}")
    public R<GaokaoUniversityInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                              @PathVariable("id") Long id) {
        return R.ok(gaokaoUniversityInfoService.queryById(id));
    }

    @SaCheckPermission("gaokao:university:add")
    @Log(title = "高校信息", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoUniversityInfoBo bo) {
        return toAjax(gaokaoUniversityInfoService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:university:edit")
    @Log(title = "高校信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoUniversityInfoBo bo) {
        return toAjax(gaokaoUniversityInfoService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:university:remove")
    @Log(title = "高校信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoUniversityInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
