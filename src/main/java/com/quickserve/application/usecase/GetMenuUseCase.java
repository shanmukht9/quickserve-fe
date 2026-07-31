package com.quickserve.application.usecase;

import com.quickserve.application.dto.MenuResponse;

public interface GetMenuUseCase {
    MenuResponse execute(String subCategoryId);
}