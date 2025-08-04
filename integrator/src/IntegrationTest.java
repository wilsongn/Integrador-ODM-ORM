package com.example.integrator;

import com.example.sqlite.entity.Product;
import com.example.sqlite.repository.ProductRepository;
import com.example.mongo.document.ProductDocument;
import com.example.mongo.repository.ProductMongoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class IntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMongoRepository mongoRepository;

    @Test
    public void testIntegration() throws InterruptedException {
        // Limpa o Mongo antes do teste
        mongoRepository.deleteAll();

        // Cria e salva um produto no SQLite
        Product p = new Product();
        p.setName("Produto Teste");
        p.setPrice(123.45);
        productRepository.save(p);

        // Aguarda o Camel rodar (timer do IngestRoute)
        Thread.sleep(65000); // 65 segundos (timer está em 60s)

        // Verifica se o produto foi migrado para o MongoDB
        List<ProductDocument> docs = mongoRepository.findAll();
        assertFalse(docs.isEmpty(), "Produto não foi migrado para o MongoDB");
        assertEquals("Produto Teste", docs.get(0).getName());
        assertEquals(123.45, docs.get(0).getPrice());
    }
}