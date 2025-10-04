package com.demo.project.model

import java.math.BigDecimal

data class Product(
    val id: Long? = null,
    val externalId: String? = null,
    val title: String,
    val vendor: String? = null,
    val price: BigDecimal? = null,
    val variantsJson: String? = "[]"
)