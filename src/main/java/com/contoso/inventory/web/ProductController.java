package com.contoso.inventory.web;

import com.contoso.inventory.audit.AuditLogger;
import com.contoso.inventory.model.Product;
import com.contoso.inventory.repo.ProductRepository;
import com.contoso.inventory.service.ReorderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductRepository products;
    private final ReorderService reorders;
    private final AuditLogger audit;

    public ProductController(ProductRepository products, ReorderService reorders, AuditLogger audit) {
        this.products = products;
        this.reorders = reorders;
        this.audit = audit;
    }

    @GetMapping({"/products", "/products/"})
    public List<Product> all() {
        return products.findAll();
    }

    @GetMapping("/products/{sku}")
    public Product one(@PathVariable String sku) {
        return products.findBySkuIgnoreCase(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No product " + sku));
    }

    @GetMapping("/reorders")
    public List<String> reorders() {
        return reorders.reorderMessages();
    }

    @PostMapping("/admin/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody Product product) {
        Product saved = products.save(product);
        audit.productCreated(saved.getSku());
        return saved;
    }

    @PutMapping("/admin/products/{sku}/stock")
    public Product setStock(@PathVariable String sku, @RequestParam int stock) {
        Product product = one(sku);
        int before = product.getStock();
        product.setStock(stock);
        audit.stockChanged(sku, before, stock);
        return products.save(product);
    }
}
