package com.quickserve.presentation;

import com.quickserve.application.dto.HomepageResponse;
import com.quickserve.application.usecase.GetHomepageUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Thin controller. Does exactly three things:
 *   1. Extract request parameters
 *   2. Call use case
 *   3. Return response
 */
@RestController
@RequestMapping("/api/v1")
public class HomepageController {

    private final GetHomepageUseCase getHomepageUseCase;

    public HomepageController(GetHomepageUseCase getHomepageUseCase) {
        this.getHomepageUseCase = getHomepageUseCase;
    }

    @GetMapping("/homepage")
    public ResponseEntity<ApiResponse<HomepageResponse>> getHomepage(
            @RequestParam(name = "city", defaultValue = "Bangalore") String city,
            @RequestParam(name = "pincode") String pincode) {

        HomepageResponse response =
                getHomepageUseCase.execute(city, pincode);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Homepage fetched successfully",
                        response
                )
        );
    }
}