package com.example.integrator;

import com.example.sqlite.entity.Product;
import com.example.sqlite.repository.ProductRepository;
import com.example.mongo.document.ProductDocument;
import com.example.mongo.repository.ProductMongoRepository;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class IngestRoute extends RouteBuilder {
    private final ProductRepository productRepository;
    private final ProductMongoRepository mongoRepository;

    public IngestRoute(ProductRepository pr, ProductMongoRepository mr) {
        this.productRepository = pr;
        this.mongoRepository = mr;
    }

    @Override
    public void configure() {
        from("timer://poll?period=60000")
            .process(e -> {
                List<Product> products = productRepository.findAll();
                e.getIn().setBody(products);
            })
            .split(body())
            .to("activemq:topic:productTopic");

        from("activemq:topic:productTopic")
            .process(e -> {
                Product p = e.getIn().getBody(Product.class);
                ProductDocument doc = new ProductDocument(p.getName(), p.getPrice());
                mongoRepository.save(doc);
            });
    }
}