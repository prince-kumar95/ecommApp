package com.prince.ecommApp.controller;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.prince.ecommApp.model.Product;
import com.prince.ecommApp.model.ProductPage;
import com.prince.ecommApp.service.ProductService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class ProductController {

    @Autowired
    ProductService productService;
    
    @GetMapping("")
    public String greet(){
        return "Welcome to E-Comm app!";
    }

    @PostMapping(value = "/product", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addProduct(
            @Parameter(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
            @RequestPart("product") Product product,
            @RequestPart("imageFile") MultipartFile imageFile) {
        try {
            Product savedProduct = productService.addProduct(product, imageFile);
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
        } catch (IOException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PutMapping(value = "/product/{prodId}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProduct(@RequestPart("product") Product product,
            @RequestPart("imageFile") MultipartFile imageFile,@PathVariable UUID prodId){
        try {
            Product savedProduct = productService.updateProduct(prodId,product, imageFile);
            return new ResponseEntity<>(savedProduct, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/product/{prodId}")
    public ResponseEntity<Product>  geProduct(@PathVariable UUID prodId){
        return new ResponseEntity<>(productService.geProduct(prodId),HttpStatus.OK);
    }

    @GetMapping("/products")
    public ResponseEntity<ProductPage> geProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        if (limit < 1 || offset < 0) {
            throw new IllegalArgumentException("limit must be at least 1 and offset cannot be negative");
        }
        return new ResponseEntity<>(
                productService.geProductx(name, brand, category, available, limit, offset),
                HttpStatus.OK);
    }

    @DeleteMapping("/product/{prodId}")
    public void deleteProduct(@PathVariable UUID prodId){
        productService.deleteProduct(prodId);
    }

    @GetMapping("/product/{prodId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable UUID prodId){
        Product prod = productService.geProduct(prodId);
        byte[] imageFile = prod.getImageData();
        return ResponseEntity.ok().contentType(MediaType.valueOf(prod.getImageType())).body(imageFile);
    }
    
}
