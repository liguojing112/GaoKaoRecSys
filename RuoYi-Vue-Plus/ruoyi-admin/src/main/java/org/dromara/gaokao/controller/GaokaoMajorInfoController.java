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
import org.dromara.gaokao.domain.bo.GaokaoMajorInfoBo;
import org.dromara.gaokao.domain.vo.GaokaoMajorInfoVo;
import org.dromara.gaokao.service.GaokaoMajorInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/major")
public class GaokaoMajorInfoController extends BaseController {

    private final GaokaoMajorInfoService gaokaoMajorInfoService;

    @SaCheckPermission("gaokao:major:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoMajorInfoVo> list(@Validated(QueryGroup.class) GaokaoMajorInfoBo bo, PageQuery pageQuery) {
        return gaokaoMajorInfoService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("gaokao:major:export")
    @Log(title = "专业信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoMajorInfoBo bo, HttpServletResponse response) {
        List<GaokaoMajorInfoVo> list = gaokaoMajorInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "专业信息", GaokaoMajorInfoVo.class, response);
    }

    @SaCheckPermission("gaokao:major:query")
    @GetMapping("/{id}")
    public R<GaokaoMajorInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                          @PathVariable("id") Long id) {
        return R.ok(gaokaoMajorInfoService.queryById(id));
    }

    @SaCheckPermission("gaokao:major:add")
    @Log(title = "专业信息", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoMajorInfoBo bo) {
        return toAjax(gaokaoMajorInfoService.insertByBo(bo));
    }

    @SaCheckPermission("gaokao:major:edit")
    @Log(title = "专业信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoMajorInfoBo bo) {
        return toAjax(gaokaoMajorInfoService.updateByBo(bo));
    }

    @SaCheckPermission("gaokao:major:remove")
    @Log(title = "专业信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoMajorInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
