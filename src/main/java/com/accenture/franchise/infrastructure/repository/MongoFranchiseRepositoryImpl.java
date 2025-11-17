package com.accenture.franchise.infrastructure.repository;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import com.mongodb.client.model.UpdateOptions;
import lombok.RequiredArgsConstructor;

import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Repository
@RequiredArgsConstructor
public class MongoFranchiseRepositoryImpl implements FranchiseRepository {

    private final ReactiveMongoTemplate template;
    private final String COLLECTION = "franchises";

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return template.save(franchise, COLLECTION);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        Query q = Query.query(Criteria.where("id").is(id));
        return template.findOne(q, Franchise.class, COLLECTION);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        Query q = Query.query(Criteria.where("id").is(id));
        return template.remove(q, Franchise.class, COLLECTION).then();
    }

    @Override
    public Flux<Franchise> findAll() {
        return template.findAll(Franchise.class, COLLECTION);
    }

    @Override
    public Mono<Boolean> incrementProductStock(String franchiseId, String branchId, String productId, int delta) {

        return template.findById(franchiseId, Franchise.class, COLLECTION)
                .flatMap(franchise -> {

                    Branch branch = franchise.getBranches().stream()
                            .filter(b -> b.getId().equals(branchId))
                            .findFirst()
                            .orElse(null);

                    if (branch == null) return Mono.just(false);

                    Product product = branch.getProducts().stream()
                            .filter(p -> p.getId().equals(productId))
                            .findFirst()
                            .orElse(null);

                    if (product == null) return Mono.just(false);

                    int newStock = product.getStock() + delta;

                    if (newStock < 0) return Mono.just(false);

                    product.setStock(newStock);

                    return template.save(franchise, COLLECTION)
                            .thenReturn(true);
                })
                .defaultIfEmpty(false);
    }


    @Override
    public Mono<Boolean> assignProductStock(String franchiseId, String branchId, String productId, int value) {

        if (value < 0) return Mono.just(false);

        return template.findById(franchiseId, Franchise.class, COLLECTION)
                .flatMap(franchise -> {

                    Branch branch = franchise.getBranches().stream()
                            .filter(b -> b.getId().equals(branchId))
                            .findFirst()
                            .orElse(null);

                    if (branch == null) return Mono.just(false);

                    Product product = branch.getProducts().stream()
                            .filter(p -> p.getId().equals(productId))
                            .findFirst()
                            .orElse(null);

                    if (product == null) return Mono.just(false);

                    product.setStock(value);

                    return template.save(franchise, COLLECTION)
                            .thenReturn(true);
                })
                .defaultIfEmpty(false);
    }


    @Override
    public Mono<Boolean> removeProduct(String franchiseId, String branchId, String productId) {

        return template.findById(franchiseId, Franchise.class, COLLECTION)
                .flatMap(franchise -> {

                    Branch branch = franchise.getBranches().stream()
                            .filter(b -> b.getId().equals(branchId))
                            .findFirst()
                            .orElse(null);

                    if (branch == null) {
                        return Mono.just(false);
                    }

                    if (branch.getProducts() == null) {
                        return Mono.just(false);
                    }

                    boolean removed = branch.getProducts()
                            .removeIf(p -> p.getId().equals(productId));

                    if (!removed) {
                        return Mono.just(false);
                    }

                    return template.save(franchise, COLLECTION)
                            .thenReturn(true);
                })
                .defaultIfEmpty(false);
    }


    @Override
    public Mono<Product> addProduct(String franchiseId, String branchId, Product product) {
        product.setId(product.getId() == null ? UUID.randomUUID().toString() : product.getId());

        return template.findById(franchiseId, Franchise.class, COLLECTION)
                .flatMap(franchise -> {
                    Branch branch = franchise.getBranches().stream()
                            .filter(b -> b.getId().equals(branchId))
                            .findFirst()
                            .orElse(null);

                    if (branch == null) {
                        return Mono.empty();
                    }

                    if (branch.getProducts() == null) {
                        branch.setProducts(new ArrayList<>());
                    }

                    branch.getProducts().add(product);

                    return template.save(franchise, COLLECTION).thenReturn(product);
                });
    }


    @Override
    public Mono<Branch> addBranch(String franchiseId, Branch branch) {
        branch.setId(branch.getId() == null ? UUID.randomUUID().toString() : branch.getId());

        Query q = Query.query(Criteria.where("id").is(franchiseId));
        Update u = new Update().push("branches", branch);

        FindAndModifyOptions options = FindAndModifyOptions.options()
                .returnNew(true);

        return template.findAndModify(q, u, options, Franchise.class, COLLECTION)
                .flatMap(updatedFranchise -> {
                    if (updatedFranchise == null) return Mono.empty();

                    List<Branch> branches = updatedFranchise.getBranches();
                    if (branches == null || branches.isEmpty()) return Mono.empty();

                    return Mono.just(branches.get(branches.size() - 1));
                });
    }

    @Override
    public Mono<Boolean> updateName(String franchiseId, String branchId, String productId, String newName, String target) {
        if (newName == null || newName.trim().isEmpty()) {
            return Mono.just(false);
        }

        return template.findById(franchiseId, Franchise.class, COLLECTION)
                .flatMap(franchise -> {
                    if (franchise == null) return Mono.just(false);

                    switch (target) {
                        case "franchise":
                            franchise.setName(newName);
                            break;

                        case "branch": {
                            Branch branch = franchise.getBranches() == null ? null :
                                    franchise.getBranches().stream()
                                            .filter(b -> b.getId().equals(branchId))
                                            .findFirst()
                                            .orElse(null);
                            if (branch == null) return Mono.just(false);
                            branch.setName(newName);
                            break;
                        }

                        case "product": {
                            Branch branch = franchise.getBranches() == null ? null :
                                    franchise.getBranches().stream()
                                            .filter(b -> b.getId().equals(branchId))
                                            .findFirst()
                                            .orElse(null);
                            if (branch == null) return Mono.just(false);

                            Product product = branch.getProducts() == null ? null :
                                    branch.getProducts().stream()
                                            .filter(p -> p.getId().equals(productId))
                                            .findFirst()
                                            .orElse(null);
                            if (product == null) return Mono.just(false);

                            product.setName(newName);
                            break;
                        }

                        default:
                            return Mono.just(false);
                    }

                    return template.save(franchise, COLLECTION)
                            .map(saved -> true)
                            .defaultIfEmpty(false);
                })
                .defaultIfEmpty(false);
    }

}