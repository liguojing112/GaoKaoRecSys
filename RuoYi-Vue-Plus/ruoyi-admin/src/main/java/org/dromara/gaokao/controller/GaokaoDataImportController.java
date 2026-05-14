package org.dromara.gaokao.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.gaokao.service.GaokaoDataImportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/import")
public class GaokaoDataImportController {

    private final GaokaoDataImportService importService;

    @PostMapping("/majorGroup")
    public R<Map<String, Object>> importMajorGroup() {
        int count = importService.importMajorGroupFromCsv();
        return R.ok(Map.of("imported", count));
    }
}
