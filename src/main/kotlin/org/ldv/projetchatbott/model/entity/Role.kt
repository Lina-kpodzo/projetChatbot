package org.ldv.projetchatbott.model.entity

import jakarta.persistence.*

@Entity
class Role(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    var id: Long? = null,

    // Nom affiché dans les templates
    var nom: String = "",

    // Nom utilisé par Spring Security (ex: ROLE_USER, ROLE_ADMIN)
    var nomLogique: String = ""
)