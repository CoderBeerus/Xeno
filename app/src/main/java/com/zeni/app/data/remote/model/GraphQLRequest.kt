package com.zeni.app.data.remote.model

data class GraphQLRequest(
    val query: String,
    val variables: Map<String, Any?> = emptyMap()
)
