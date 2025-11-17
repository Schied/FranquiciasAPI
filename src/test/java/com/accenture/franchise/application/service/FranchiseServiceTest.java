package com.accenture.franchise.application.service;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.FranchiseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FranchiseServiceTest {

    private FranchiseRepository repository;
    private FranchiseService service;

    @BeforeEach
    void setup() {
        repository = Mockito.mock(FranchiseRepository.class);
        service = new FranchiseService(repository);
    }

    @Test
    void createFranchise_success() {
        when(repository.save(any()))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.createFranchise("My Franchise"))
                .expectNextMatches(f -> f.getName().equals("My Franchise"))
                .verifyComplete();

        verify(repository).save(any());
    }

    @Test
    void createFranchise_emptyName_shouldError() {
        StepVerifier.create(service.createFranchise(" "))
                .expectError(IllegalArgumentException.class)
                .verify();
    }


    @Test
    void addBranch_success() {
        Branch b = new Branch("b1", "Branch One", new ArrayList<>());

        when(repository.addBranch(eq("f1"), any()))
                .thenReturn(Mono.just(b));

        StepVerifier.create(service.addBranch("f1", "Branch One"))
                .expectNext(b)
                .verifyComplete();
    }

    @Test
    void addBranch_emptyName_shouldError() {
        StepVerifier.create(service.addBranch("f1", ""))
                .expectError(IllegalArgumentException.class)
                .verify();
    }


    @Test
    void addProduct_success() {
        Product p = new Product("p1", "Soda", 10);

        when(repository.addProduct(eq("f1"), eq("b1"), any()))
                .thenReturn(Mono.just(p));

        StepVerifier.create(service.addProduct("f1", "b1", "Soda", 10))
                .expectNext(p)
                .verifyComplete();
    }

    @Test
    void addProduct_invalidName_shouldError() {
        StepVerifier.create(service.addProduct("f1", "b1", "", 10))
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    void addProduct_negativeStock_shouldError() {
        StepVerifier.create(service.addProduct("f1", "b1", "Soda", -1))
                .expectError(IllegalArgumentException.class)
                .verify();
    }


    @Test
    void removeProduct_success() {
        when(repository.removeProduct("f1", "b1", "p1"))
                .thenReturn(Mono.just(true));

        StepVerifier.create(service.removeProduct("f1", "b1", "p1"))
                .expectNext(true)
                .verifyComplete();
    }


    @Test
    void changeStock_increment_success() {
        when(repository.incrementProductStock("f1", "b1", "p1", 5))
                .thenReturn(Mono.just(true));

        StepVerifier.create(service.changeStock("f1", "b1", "p1", "increment", 5))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void changeStock_decrement_success() {
        when(repository.incrementProductStock("f1", "b1", "p1", -3))
                .thenReturn(Mono.just(true));

        StepVerifier.create(service.changeStock("f1", "b1", "p1", "decrement", 3))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void changeStock_assign_success() {
        when(repository.assignProductStock("f1", "b1", "p1", 20))
                .thenReturn(Mono.just(true));

        StepVerifier.create(service.changeStock("f1", "b1", "p1", "assign", 20))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void changeStock_invalidOperation_shouldError() {
        StepVerifier.create(service.changeStock("f1", "b1", "p1", "unknown", 5))
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    void changeStock_negativeValueIncrement_shouldError() {
        StepVerifier.create(service.changeStock("f1", "b1", "p1", "increment", -1))
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    void topProductsByBranch_success() {

        Product p1 = new Product("p1", "A", 5);
        Product p2 = new Product("p2", "B", 5);
        Product p3 = new Product("p3", "C", 2);

        Branch b1 = new Branch("b1", "Branch1", List.of(p1, p2, p3));
        Branch b2 = new Branch("b2", "Branch2", List.of());

        Franchise f = new Franchise("f1", "Fran", List.of(b1, b2));

        when(repository.findById("f1"))
                .thenReturn(Mono.just(f));

        StepVerifier.create(service.topProductsByBranch("f1"))
                .expectNextMatches(map ->
                        map.get("b1").size() == 2 &&
                                map.get("b2").isEmpty()
                )
                .verifyComplete();
    }

    @Test
    void updateName_success() {
        when(repository.updateName("f1", "b1", "p1", "Pepsi", "product"))
                .thenReturn(Mono.just(true));

        StepVerifier.create(service.updateName("f1", "b1", "p1", "Pepsi", "product"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void updateName_invalidName_shouldError() {
        StepVerifier.create(service.updateName("f1", "b1", "p1", "   ", "product"))
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    void getFranchise_success() {
        Franchise f = new Franchise("f1", "Fran", new ArrayList<>());

        when(repository.findById("f1"))
                .thenReturn(Mono.just(f));

        StepVerifier.create(service.getFranchise("f1"))
                .expectNext(f)
                .verifyComplete();
    }
}
