package com.demo.project.service

import com.demo.project.repository.ProductRepositoryOps
import com.demo.project.model.Product
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import java.math.BigDecimal

@Service
class ProductSyncService(private val repo: ProductRepositoryOps) {

    private val log = LoggerFactory.getLogger(javaClass)

    // Increase in-memory buffer to handle large JSON payloads from famme.no
    private val exchangeStrategies: ExchangeStrategies = ExchangeStrategies.builder()
        .codecs { c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024) } // 10MB
        .build()

    private val client: WebClient = WebClient.builder()
        .baseUrl("https://famme.no")
        .exchangeStrategies(exchangeStrategies)
        .build()

    private val mapper = jacksonObjectMapper()

    // run immediately at startup, then every 6 hours
    @Scheduled(initialDelayString = "0", fixedDelayString = "PT6H")
    fun syncFromFamme() {
        log.info("ProductSyncService: fetching remote products...")

        val jsonResult: String? = runCatching {
            client.get()
                .uri("/products.json")
                .retrieve()
                .bodyToMono(String::class.java)
                .block()
        }.onFailure { ex ->
            log.error("ProductSyncService: HTTP request failed", ex)
        }.getOrNull()

        if (jsonResult.isNullOrBlank()) {
            log.warn("ProductSyncService: no response body from famme.no")
            return
        }

        val tree: JsonNode = try {
            mapper.readTree(jsonResult)
        } catch (ex: Exception) {
            log.error("ProductSyncService: failed to parse JSON", ex)
            return
        }

        val productsNode = tree.get("products")
        if (productsNode == null || !productsNode.isArray) {
            log.warn("ProductSyncService: 'products' field missing or not an array")
            return
        }

        var saved = 0
        for (node in productsNode) {
            if (saved >= 50) break

            val externalId = node.get("id")?.asText()
            val title = node.get("title")?.asText()?.takeIf { it.isNotBlank() } ?: continue
            val vendor = node.get("vendor")?.asText()
            val priceStr = node.get("variants")?.get(0)?.get("price")?.asText() ?: "0.00"
            val price = try { BigDecimal(priceStr) } catch (e: Exception) { BigDecimal.ZERO }
            val variants = node.get("variants")?.toString() ?: "[]"

            try {
                repo.save(Product(null, externalId, title, vendor, price, variants))
                saved++
            } catch (ex: Exception) {
                log.error("ProductSyncService: failed to save product '$title' (externalId=$externalId)", ex)
            }
        }

        log.info("ProductSyncService: saved $saved products")
    }
}

