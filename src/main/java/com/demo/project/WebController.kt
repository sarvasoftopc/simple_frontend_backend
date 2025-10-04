package com.demo.project

import com.demo.project.model.Product
import com.demo.project.repository.ProductRepositoryOps
import com.demo.project.service.ProductSyncService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import java.math.BigDecimal

@Controller
class WebController(
    private val repo: ProductRepositoryOps,
    private val syncService: ProductSyncService
) {

    @GetMapping("/")
    fun index(model: Model): String {
        return "index"
    }

    @GetMapping("/products")
    fun productsFragment(model: Model): String {
        model.addAttribute("products", repo.findAll())
        return "fragments/products :: table"
    }

    @PostMapping("/products")
    fun createProduct(
        @RequestParam title: String,
        @RequestParam(required = false) vendor: String?,
        @RequestParam(required = false, defaultValue = "0.00") price: String,
        model: Model
    ): String {
        val bd = runCatching { BigDecimal(price) }.getOrDefault(BigDecimal.ZERO)
        val p = Product(
            externalId = null,
            title = title,
            vendor = vendor,
            price = bd,
            variantsJson = "[]"
        )
        repo.save(p)
        model.addAttribute("products", repo.findAll())
        return "fragments/products :: table"
    }

    @PostMapping("/sync")
    fun sync(model: Model): String {
        // Fetch from remote and save
        syncService.syncFromFamme()
        model.addAttribute("products", repo.findAll())
        return "fragments/products :: table"
    }
}
