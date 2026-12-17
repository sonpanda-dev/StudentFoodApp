package com.pandafood.controller;

import com.pandafood.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Location & Weather (Định vị & Gợi ý món ăn theo thời tiết)")
public class LocationController {

    private final LocationService locationService;
}
