package com.accenture.franchise.domain.repository;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;


public interface FranchiseRepository {
    Mono<Franchise> save(Franchise franchise);
    Mono<Franchise> findById(String id);
    Mono<Void> deleteById(String id);
    Flux<Franchise> findAll();
    Mono<Boolean> incrementProductStock(String franchiseId, String branchId, String productId, int delta);
    Mono<Boolean> assignProductStock(String franchiseId, String branchId, String productId, int value);
    Mono<Boolean> removeProduct(String franchiseId, String branchId, String productId);
    Mono<Product> addProduct(String franchiseId, String branchId, Product product);
    Mono<Branch> addBranch(String franchiseId, Branch branch);
    Mono<Boolean> updateName(String franchiseId, String branchId, String productId, String newName, String target);
}
