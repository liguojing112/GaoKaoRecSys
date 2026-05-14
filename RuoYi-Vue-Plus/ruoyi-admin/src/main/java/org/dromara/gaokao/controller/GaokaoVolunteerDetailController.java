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
import org.dromara.gaokao.domain.bo.GaokaoVolunteerDetailBo;
import org.dromara.gaokao.domain.vo.GaokaoVolunteerDetailVo;
import org.dromara.gaokao.service.GaokaoVolunteerDetailService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/detail")
public class GaokaoVolunteerDetailController extends BaseController {

    private final GaokaoVolunteerDetailService gaokaoVolunteerDetailService;

    @SaCheckPermission("gaokao:detail:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoVolunteerDetailVo> list(@Validated(QueryGroup.class) GaokaoVolunteerDetailBo bo, PageQuery pageQuery) {
        return gaokaoVolunteerDetailService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:detail:export")
    @Log(title = "志愿详情", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoVolunteerDetailBo bo, HttpServletResponse response) {
        List<GaokaoVolunteerDetailVo> list = gaokaoVolunteerDetailService.queryList(bo);
        ExcelUtil.exportExcel(list, "志愿详情", GaokaoVolunteerDetailVo.class, response);
    }

    @SaCheckPermission("gaokao:detail:query")
    @GetMapping("/{id}")
    public R<GaokaoVolunteerDetailVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("id") Long id) {
        return R.ok(gaokaoVolunteerDetailService.queryById(id));
    }

    @SaCheckPermission("gaokao:detail:add")
    @Log(title = "志愿详情", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoVolunteerDetailBo bo) {
        return toAjax(gaokaoVolunteerDetailService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:detail:edit")
    @Log(title = "志愿详情", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoVolunteerDetailBo bo) {
        return toAjax(gaokaoVolunteerDetailService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:detail:remove")
    @Log(title = "志愿详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoVolunteerDetailService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
