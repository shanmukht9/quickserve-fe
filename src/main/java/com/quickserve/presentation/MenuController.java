package com.quickserve.presentation;

import com.quickserve.application.dto.MenuResponse;
import com.quickserve.application.usecase.GetMenuUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Menu API — returns all offerings for a subcategory.
 * Cache: subcat:{id}:offerings (30min TTL)
 *
 * GET /api/v1/menu?subcategoryId=76631601aa5a47df9be240fab4b17cb2
 */
@RestController
@RequestMapping("/api/v1")
public class MenuController {

    private final GetMenuUseCase getMenuUseCase;

    public MenuController(GetMenuUseCase getMenuUseCase) {
        this.getMenuUseCase = getMenuUseCase;
    }

    @GetMapping("/menu")
    public ResponseEntity<ApiResponse<MenuResponse>> getMenu(
            @RequestParam("subcategoryId") String subcategoryId) {

        MenuResponse response =
                getMenuUseCase.execute(subcategoryId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Menu fetched successfully",
                        response
                )
        );
    }
}