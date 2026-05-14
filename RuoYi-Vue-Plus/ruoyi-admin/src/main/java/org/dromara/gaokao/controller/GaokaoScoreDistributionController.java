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
import org.dromara.gaokao.domain.bo.GaokaoScoreDistributionBo;
import org.dromara.gaokao.domain.vo.GaokaoScoreDistributionVo;
import org.dromara.gaokao.service.GaokaoScoreDistributionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/score")
public class GaokaoScoreDistributionController extends BaseController {

    private final GaokaoScoreDistributionService gaokaoScoreDistributionService;

    @SaCheckPermission("gaokao:score:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoScoreDistributionVo> list(@Validated(QueryGroup.class) GaokaoScoreDistributionBo bo, PageQuery pageQuery) {
        return gaokaoScoreDistributionService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:score:export")
    @Log(title = "一分一段表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoScoreDistributionBo bo, HttpServletResponse response) {
        List<GaokaoScoreDistributionVo> list = gaokaoScoreDistributionService.queryList(bo);
        ExcelUtil.exportExcel(list, "一分一段表", GaokaoScoreDistributionVo.class, response);
    }

    @SaCheckPermission("gaokao:score:query")
    @GetMapping("/{id}")
    public R<GaokaoScoreDistributionVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("id") Long id) {
        return R.ok(gaokaoScoreDistributionService.queryById(id));
    }

    @SaCheckPermission("gaokao:score:add")
    @Log(title = "一分一段表", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoScoreDistributionBo bo) {
        return toAjax(gaokaoScoreDistributionService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:score:edit")
    @Log(title = "一分一段表", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoScoreDistributionBo bo) {
        return toAjax(gaokaoScoreDistributionService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:score:remove")
    @Log(title = "一分一段表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoScoreDistributionService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
