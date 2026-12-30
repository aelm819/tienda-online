package com.iescelia.tienda_online.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iescelia.tienda_online.model.Brand;
import com.iescelia.tienda_online.service.BrandService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandApiController {

    private final BrandService brandService;

    @GetMapping
    public List<Brand> list() {
        return brandService.findAll();
    }
}
