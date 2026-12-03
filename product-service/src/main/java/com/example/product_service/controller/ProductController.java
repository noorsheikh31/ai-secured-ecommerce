package com.example.product_service.controller;

import com.example.product_service.dto.ProductRequest;
import com.example.product_service.model.Product;
import com.example.product_service.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequestMapping("/products")
@RestController
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService=productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request){
        return productService.create(request);
    }

    @GetMapping
    public List<Product> getAll(){
        return productService.getAll();
    }

    @GetMapping("/{id}")
    public Product getBtId(@PathVariable String id){
        return productService.getById(id);
    }
    @GetMapping("/search")
    public List<Product> search(@RequestParam(required = false) String name){
        return productService.search(name);
    }
    @PutMapping("/{id}")
    public Product update(@PathVariable String id,@Valid @RequestBody ProductRequest request){
        return productService.update(id,request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id){
        productService.delete(id);
    }

}
