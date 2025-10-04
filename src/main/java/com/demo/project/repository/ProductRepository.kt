package com.demo.project.repository

import com.demo.project.model.Product
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

interface ProductRepositoryOps {
    fun findAll(): List<Product>
    fun save(p: Product): Int
    fun delete(id: Long): Int
    fun findById(id: Long): Product?
    fun searchByTitle(q: String): List<Product>
}

@Repository
open class ProductRepository(private val client: JdbcClient) : ProductRepositoryOps {

    override fun findAll(): List<Product> =
        client.sql("SELECT id, external_id, title, vendor, price, variants FROM products ORDER BY id")
            .query { rs, _ ->
                Product(
                    id = rs.getLong("id"),
                    externalId = rs.getString("external_id"),
                    title = rs.getString("title"),
                    vendor = rs.getString("vendor"),
                    price = rs.getBigDecimal("price"),
                    variantsJson = rs.getString("variants")
                )
            }
            .list()

    override fun save(p: Product): Int =
        client.sql("""
            INSERT INTO products (external_id, title, vendor, price, variants)
            VALUES (:externalId, :title, :vendor, :price, cast(:variants as jsonb))
        """.trimIndent())
            .param("externalId", p.externalId)
            .param("title", p.title)
            .param("vendor", p.vendor)
            .param("price", p.price)
            .param("variants", p.variantsJson ?: "[]")
            .update()

    override fun delete(id: Long): Int =
        client.sql("DELETE FROM products WHERE id = :id").param("id", id).update()

    override fun findById(id: Long): Product? =
        client.sql("SELECT id, external_id, title, vendor, price, variants FROM products WHERE id = :id")
            .param("id", id)
            .query { rs, _ ->
                Product(
                    id = rs.getLong("id"),
                    externalId = rs.getString("external_id"),
                    title = rs.getString("title"),
                    vendor = rs.getString("vendor"),
                    price = rs.getBigDecimal("price"),
                    variantsJson = rs.getString("variants")
                )
            }
            .list()
            .firstOrNull()

    override fun searchByTitle(q: String): List<Product> {
        val pattern = "%${q.trim().lowercase()}%"
        return client.sql("SELECT id, external_id, title, vendor, price, variants FROM products WHERE lower(title) LIKE :p ORDER BY id")
            .param("p", pattern)
            .query { rs, _ ->
                Product(
                    id = rs.getLong("id"),
                    externalId = rs.getString("external_id"),
                    title = rs.getString("title"),
                    vendor = rs.getString("vendor"),
                    price = rs.getBigDecimal("price"),
                    variantsJson = rs.getString("variants")
                )
            }.list()
    }
}