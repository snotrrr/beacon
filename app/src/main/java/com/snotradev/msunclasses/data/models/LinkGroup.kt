package com.snotradev.msunclasses.data.models

data class LinkGroup(
    val categoryTitle: String,
    val links: List<Link>
)

data class Link(
    val name: String,
    val value: String
)