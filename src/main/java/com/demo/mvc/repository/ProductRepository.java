package com.demo.mvc.repository;

import com.demo.mvc.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query(value = """
        SELECT 
            p.product_id,
            pt.product_name,
            pct.category_name,
            p.price,
            p.weight
        FROM products p
        LEFT JOIN product_translation pt
            ON p.product_id = pt.product_id AND pt.language_id = :lang
        LEFT JOIN product_category pc
            ON p.product_category_id = pc.product_category_id
        LEFT JOIN product_category_translation pct
            ON pc.product_category_id = pct.product_category_id AND pct.language_id = :lang
        """, nativeQuery = true)
    List<Object[]> findProductsByLanguage(@Param("lang") String lang);

    // Mới: tìm theo ngôn ngữ + từ khoá (tìm trên product_name hoặc category_name)
    @Query(value = """
        SELECT 
            p.product_id,
            pt.product_name,
            pct.category_name,
            p.price,
            p.weight
        FROM products p
        LEFT JOIN product_translation pt
            ON p.product_id = pt.product_id AND pt.language_id = :lang
        LEFT JOIN product_category pc
            ON p.product_category_id = pc.product_category_id
        LEFT JOIN product_category_translation pct
            ON pc.product_category_id = pct.product_category_id AND pct.language_id = :lang
        WHERE (:q IS NULL OR :q = '' 
               OR LOWER(pt.product_name) LIKE CONCAT('%', LOWER(:q), '%') 
               OR LOWER(pct.category_name) LIKE CONCAT('%', LOWER(:q), '%'))
        """, nativeQuery = true)
    List<Object[]> findProductsByLanguageAndSearch(@Param("lang") String lang, @Param("q") String q);
}
