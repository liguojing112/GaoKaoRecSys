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
import org.dromara.gaokao.domain.bo.GaokaoFeaturedMajorBo;
import org.dromara.gaokao.domain.vo.GaokaoFeaturedMajorVo;
import org.dromara.gaokao.service.GaokaoFeaturedMajorService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/featured")
public class GaokaoFeaturedMajorController extends BaseController {

    private final GaokaoFeaturedMajorService gaokaoFeaturedMajorService;

    @SaCheckPermission("gaokao:featured:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoFeaturedMajorVo> list(@Validated(QueryGroup.class) GaokaoFeaturedMajorBo bo, PageQuery pageQuery) {
        return gaokaoFeaturedMajorService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:featured:export")
    @Log(title = "特色专业", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoFeaturedMajorBo bo, HttpServletResponse response) {
        List<GaokaoFeaturedMajorVo> list = gaokaoFeaturedMajorService.queryList(bo);
        ExcelUtil.exportExcel(list, "特色专业", GaokaoFeaturedMajorVo.class, response);
    }

    @SaCheckPermission("gaokao:featured:query")
    @GetMapping("/{id}")
    public R<GaokaoFeaturedMajorVo> getInfo(@NotNull(message = "主键不能为空")
                                               @PathVariable("id") Long id) {
        return R.ok(gaokaoFeaturedMajorService.queryById(id));
    }

    @SaCheckPermission("gaokao:featured:add")
    @Log(title = "特色专业", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoFeaturedMajorBo bo) {
        return toAjax(gaokaoFeaturedMajorService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:featured:edit")
    @Log(title = "特色专业", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoFeaturedMajorBo bo) {
        return toAjax(gaokaoFeaturedMajorService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:featured:remove")
    @Log(title = "特色专业", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoFeaturedMajorService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
