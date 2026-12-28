package com.iescelia.tienda_online.controller.web;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.model.AppUser;
import com.iescelia.tienda_online.model.Order;
import com.iescelia.tienda_online.model.OrderStatus;
import com.iescelia.tienda_online.service.OrderService;
import com.iescelia.tienda_online.service.ProductService;
import com.iescelia.tienda_online.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pedidos")
public class OrderController {
    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;

    // todos los pedidos
    @GetMapping
    public String list(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "orders/list";
    }

    // catálogo con un campo de cantidad por producto
    @GetMapping("/nuevo")
    public String newOrderForm(Model model) {
        model.addAttribute("products", productService.findAll());
        return "orders/new";
    }

    // pedidos del usuario autenticado
    @GetMapping("/mis")
    public String myOrders(Authentication authentication, Model model) {
        AppUser user = userService.findByUsername(authentication.getName());
        model.addAttribute("orders", orderService.findByUserId(user.getId()));
        return "orders/mine";
    }

    // detalle de un pedido (líneas y total)
    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("total", orderService.calculateTotal(order));
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/detail";
    }

    // crear el pedido del usuario autenticado
    @PostMapping("/guardar")
    public String save(
            @RequestParam Map<String, String> params,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        Map<Long, Integer> productQuantities = new HashMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey().startsWith("qty_") && !entry.getValue().isBlank()) {
                Long productId = Long.valueOf(entry.getKey().substring(4));
                int quantity = Integer.parseInt(entry.getValue());
                if (quantity > 0) {
                    productQuantities.put(productId, quantity);
                }
            }
        }

        AppUser user = userService.findByUsername(authentication.getName());
        try {
            Order order = orderService.createOrder(user.getId(), productQuantities);
            redirectAttributes.addFlashAttribute("success", "Pedido #" + order.getId() + " creado correctamente");
            return "redirect:/pedidos/" + order.getId();
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/pedidos/nuevo";
        }
    }

    // cambiar el estado de un pedido
    @PostMapping("/{id}/estado")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus orderStatus,
            RedirectAttributes redirectAttributes) {
        try {
            orderService.updateStatus(id, orderStatus);
            redirectAttributes.addFlashAttribute("success", "Estado actualizado a " + orderStatus);
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    // cancelar un pedido propio en estado PENDING
    @PostMapping("/{id}/cancelar")
    public String cancel(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        Order order = orderService.findById(id);
        if (!order.getUser().getUsername().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", "No tienes permiso para cancelar este pedido");
            return "redirect:/pedidos/mis";
        }
        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("success", "Pedido cancelado correctamente");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }
}
