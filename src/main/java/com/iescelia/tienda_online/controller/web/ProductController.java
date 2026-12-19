package com.iescelia.tienda_online.controller.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.model.Product;
import com.iescelia.tienda_online.service.BrandService;
import com.iescelia.tienda_online.service.CategoryService;
import com.iescelia.tienda_online.service.ProductService;
import com.iescelia.tienda_online.service.TagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final TagService tagService;

    // Listar productos (con filtros opcionales ?categoryId= y ?q=)
    @GetMapping
    public String list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String q,
            Model model) {
        List<Product> products;
        String query = (q != null && !q.isBlank()) ? q.trim() : null;

        if (query != null) {
            products = productService.searchByName(query);
            if (categoryId != null) {
                products = products.stream()
                        .filter(p -> p.getCategory().getId().equals(categoryId))
                        .toList();
            }
        } else if (categoryId != null) {
            products = productService.findByCategoryId(categoryId);
        } else {
            products = productService.findAll();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("q", query);
        return "products/list";
    }

    // Formulario crear
    @GetMapping("/nuevo")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        addFormOptions(model);
        return "products/form";
    }

    // Formulario editar
    @GetMapping("/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        addFormOptions(model);
        return "products/form";
    }

    // Guardar (Crear / Editar)
    @PostMapping("/guardar")
    public String save(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormOptions(model);
            return "products/form";
        }
        productService.save(product);
        redirectAttributes.addFlashAttribute("success", "Producto guardado correctamente");
        return "redirect:/products";
    }

    // Eliminar
    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Producto eliminado correctamente");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/products";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("tags", tagService.findAll());
    }

}
