package com.lenskart.clone.catalog.controller;

import com.lenskart.clone.catalog.dto.LensPackageDto;
import com.lenskart.clone.catalog.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lens-packages")
public class LensPackageController {

    private final CatalogService catalogService;

    public LensPackageController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public ResponseEntity<List<LensPackageDto>> listLensPackages(
            @RequestParam(required = false) String frameType,
            @RequestParam(required = false) String powerType
    ) {
        return ResponseEntity.ok(catalogService.listLensPackages(frameType, powerType));
    }
}
