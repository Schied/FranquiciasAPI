package com.accenture.franchise.application.service;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FranchiseService {

    private final FranchiseRepository repository;

    public Mono<Franchise> createFranchise(String name) {
        if (name == null || name.trim().isEmpty()) return Mono.error(new IllegalArgumentException("Name cannot be empty"));
        Franchise f = new Franchise(UUID.randomUUID().toString(), name.trim(), new ArrayList<>());
        return repository.save(f);
    }

    public Mono<Branch> addBranch(String franchiseId, String branchName) {
        if (branchName == null || branchName.trim().isEmpty()) return Mono.error(new IllegalArgumentException("Branch name cannot be empty"));
        Branch b = new Branch(UUID.randomUUID().toString(), branchName.trim(), new ArrayList<>());
        return repository.addBranch(franchiseId, b);
    }

    public Mono<Product> addProduct(String franchiseId, String branchId, String productName, int stock) {
        if (productName == null || productName.trim().isEmpty()) return Mono.error(new IllegalArgumentException("Product name cannot be empty"));
        if (stock < 0) return Mono.error(new IllegalArgumentException("Stock cannot be negative"));
        Product p = new Product(UUID.randomUUID().toString(), productName.trim(), stock);
        return repository.addProduct(franchiseId, branchId, p);
    }

    public Mono<Boolean> removeProduct(String franchiseId, String branchId, String productId) {
        return repository.removeProduct(franchiseId, branchId, productId);
    }

    public Mono<Boolean> changeStock(String franchiseId, String branchId, String productId, String operation, int value) {
        if (operation == null) return Mono.error(new IllegalArgumentException("Operation is required"));
        switch (operation.toLowerCase()) {
            case "increment":
                if (value < 0) return Mono.error(new IllegalArgumentException("Value must be positive for increment"));
                return repository.incrementProductStock(franchiseId, branchId, productId, value);
            case "decrement":
                if (value < 0) return Mono.error(new IllegalArgumentException("Value must be positive for decrement"));
                return repository.incrementProductStock(franchiseId, branchId, productId, -value);
            case "assign":
                if (value < 0) return Mono.error(new IllegalArgumentException("Stock cannot be negative"));
                return repository.assignProductStock(franchiseId, branchId, productId, value);
            default:
                return Mono.error(new IllegalArgumentException("Unsupported operation"));
        }
    }

    public Mono<Map<String, List<Product>>> topProductsByBranch(String franchiseId) {
        return repository.findById(franchiseId)
                .flatMapMany(f -> Flux.fromIterable(f.getBranches()))
                .collectList()
                .flatMap(branches -> {
                    Map<String, List<Product>> map = new HashMap<>();
                    for (Branch b : branches) {
                        List<Product> products = Optional.ofNullable(b.getProducts()).orElse(Collections.emptyList());
                        int max = products.stream().mapToInt(Product::getStock).max().orElse(-1);
                        if (max >= 0) {
                            List<Product> tops = products.stream()
                                    .filter(p -> p.getStock() == max)
                                    .collect(Collectors.toList());
                            map.put(b.getId(), tops);
                        } else {
                            map.put(b.getId(), Collections.emptyList());
                        }
                    }
                    return Mono.just(map);
                });
    }

    public Mono<Boolean> updateName(String franchiseId, String branchId, String productId, String newName, String target) {
        if (newName == null || newName.trim().isEmpty()) return Mono.error(new IllegalArgumentException("Name cannot be empty"));
        return repository.updateName(franchiseId, branchId, productId, newName.trim(), target);
    }

    public Mono<Franchise> getFranchise(String id) {
        return repository.findById(id);
    }
}