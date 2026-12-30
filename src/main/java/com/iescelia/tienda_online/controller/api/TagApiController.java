package com.iescelia.tienda_online.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iescelia.tienda_online.model.Tag;
import com.iescelia.tienda_online.service.TagService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagApiController {

    private final TagService tagService;

    @GetMapping
    public List<Tag> list() {
        return tagService.findAll();
    }
}
