package com.Main.Application.Service;

import java.util.List;

import com.Main.Application.model.Product;
import com.Main.Application.repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Autowired
    private ProductRepository repository;

    @CacheEvict(value = "products", allEntries = true)
    public List<Product> saveAllProducts(List<Product> products) {
        return repository.saveAll(products);
    }

    @CachePut(value = "products", key = "#result.id")
    public Product saveProduct(Product product) {
        return repository.save(product);
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    @Cacheable(value = "products", key = "#id")
    public Product getProductById(Long id) {
        System.out.println("Fetching from Database...");
        return repository.findById(id).orElse(null);
    }

    @CachePut(value = "products", key = "#id")
    public Product updateProduct(Long id, Product product) {

        Product existingProduct = repository.findById(id).orElse(null);

        if (existingProduct != null) {
            existingProduct.setName(product.getName());
            existingProduct.setPrice(product.getPrice());
            existingProduct.setQuantity(product.getQuantity());

            return repository.save(existingProduct);
        }

        return null;
    }

    @CacheEvict(value = "products", key = "#id")
    public String deleteProduct(Long id) {
        repository.deleteById(id);
        return "Product Deleted Successfully";
    }
}