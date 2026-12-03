package com.example.product_service.service;


import com.example.product_service.dto.ProductRequest;
import com.example.product_service.model.Product;
import com.example.product_service.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository=productRepository;
    }

    public Product create(ProductRequest request){
        Instant now=Instant.now();
        Product product=new Product(request.name().trim(),
                request.description().trim(),
                request.category().trim(),
                request.price(),
                request.imageUrl());
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        return productRepository.save(product);
    }
    public List<Product> getAll(){
        return productRepository.findByActiveTrue();
    }
    public Product getById(String id){
        Product product=productRepository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"product not found"));
        if(!product.isActive()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"product not found");
        }
        return product;
    }
    public List<Product> search(String name){
        if(name==null || name.isBlank()){
            return getAll();
        }
        return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(name.trim());
    }
    public Product update(String id,ProductRequest request){
        Product product=getById(id);
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setCategory(request.category().trim());
        product.setPrice(request.price());
        product.setImageUrl(request.imageUrl());
        product.setUpdatedAt(Instant.now());
        return productRepository.save(product);
    }
    public void delete(String id){
        Product product=getById(id);
        product.setActive(false);
        product.setUpdatedAt(Instant.now());
        productRepository.save(product);
    }

}
