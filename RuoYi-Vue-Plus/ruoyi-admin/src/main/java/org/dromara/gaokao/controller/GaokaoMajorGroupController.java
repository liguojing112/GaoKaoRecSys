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
import org.dromara.gaokao.domain.bo.GaokaoMajorGroupBo;
import org.dromara.gaokao.domain.vo.GaokaoMajorGroupVo;
import org.dromara.gaokao.service.GaokaoMajorGroupService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/majorGroup")
public class GaokaoMajorGroupController extends BaseController {

    private final GaokaoMajorGroupService gaokaoMajorGroupService;

    @SaCheckPermission("gaokao:majorGroup:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoMajorGroupVo> list(@Validated(QueryGroup.class) GaokaoMajorGroupBo bo, PageQuery pageQuery) {
        return gaokaoMajorGroupService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:majorGroup:export")
    @Log(title = "专业组-专业关联", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoMajorGroupBo bo, HttpServletResponse response) {
        List<GaokaoMajorGroupVo> list = gaokaoMajorGroupService.queryList(bo);
        ExcelUtil.exportExcel(list, "专业组-专业关联", GaokaoMajorGroupVo.class, response);
    }

    @SaCheckPermission("gaokao:majorGroup:query")
    @GetMapping("/{id}")
    public R<GaokaoMajorGroupVo> getInfo(@NotNull(message = "主键不能为空")
                                               @PathVariable("id") Long id) {
        return R.ok(gaokaoMajorGroupService.queryById(id));
    }

    @SaCheckPermission("gaokao:majorGroup:add")
    @Log(title = "专业组-专业关联", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoMajorGroupBo bo) {
        return toAjax(gaokaoMajorGroupService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:majorGroup:edit")
    @Log(title = "专业组-专业关联", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoMajorGroupBo bo) {
        return toAjax(gaokaoMajorGroupService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:majorGroup:remove")
    @Log(title = "专业组-专业关联", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoMajorGroupService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
